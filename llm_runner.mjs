#!/usr/bin/env node
/**
 * Custom-LLM runner for the ElevenLabs voice agent: reads an OpenAI-style
 * chat request {messages, tools, max_tokens} on stdin and answers through
 * Sister's own callLLM (Nova-Powers-CLI) with her configured model
 * (Muse Ember). Tools are forwarded so ElevenLabs tool orchestration
 * (client + webhook tools) keeps working on the Muse brain.
 * Output: one JSON line {text, toolCalls, model}.
 */
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { homedir } from 'node:os';
import { pathToFileURL } from 'node:url';

const raw = readFileSync(0, 'utf8');
let req;
try { req = JSON.parse(raw || '{}'); } catch { console.log(JSON.stringify({ error: 'invalid JSON' })); process.exit(0); }

const messages = Array.isArray(req.messages) ? req.messages : [];
const maxTokens = Math.max(64, Math.min(2000, Number(req.max_tokens || req.maxTokens || 700) || 700));

// Sanitize ElevenLabs tool definitions into strict OpenAI shape for
// OpenRouter: some tools (webhooks) arrive with null parameters or
// ElevenLabs-only keys (is_omitted, dynamic_variable, ...) inside
// properties — OpenRouter 400s on those, which used to fail every
// custom-LLM turn ("agent not available" 3000 at connect).
function sanitizeParams(p) {
  if (!p || typeof p !== 'object' || Array.isArray(p)) return { type: 'object', properties: {} };
  const props = {};
  const srcProps = (p.properties && typeof p.properties === 'object') ? p.properties : {};
  for (const [k, v] of Object.entries(srcProps)) {
    if (!v || typeof v !== 'object') { props[k] = { type: 'string' }; continue; }
    const clean = {};
    for (const key of ['type', 'description', 'enum', 'items', 'properties', 'required', 'additionalProperties', 'format']) {
      if (v[key] !== undefined) clean[key] = v[key];
    }
    if (!clean.type) clean.type = 'string';
    if (clean.type === 'object' && !clean.properties) clean.properties = {};
    props[k] = clean;
  }
  return { type: 'object', properties: props, ...(Array.isArray(p.required) ? { required: p.required.filter(r => r in props) } : {}) };
}
function sanitizeTools(list) {
  if (!Array.isArray(list) || !list.length) return undefined;
  const out = [];
  for (const t of list) {
    const fn = t?.function || t;
    if (!fn?.name) continue;
    out.push({ type: 'function', function: { name: String(fn.name), description: String(fn.description || ''), parameters: sanitizeParams(fn.parameters) } });
  }
  return out.length ? out : undefined;
}
const tools = sanitizeTools(req.tools);

const entry = join(homedir(), 'Nova-Powers-CLI', 'nova-powers.mjs');
const { callLLM, providerStatus } = await import(pathToFileURL(entry).href);
const model = (() => { try { return providerStatus?.().model || ''; } catch { return ''; } })();

let streamBuf = '';
function emitSent(t) { const x = String(t || '').trim(); if (x) console.log(JSON.stringify({ type: 'sent', text: x })); }
function onToken(tok) {
  streamBuf += String(tok || '');
  let m;
  // Clause-first flush (low latency): don't wait for a full sentence.
  while ((m = streamBuf.match(/^[\s\S]*?[.!?]["')\]]?(?=\s|$)/))) {
    emitSent(m[0]); streamBuf = streamBuf.slice(m[0].length);
  }
  while (streamBuf.length >= 24 && (m = streamBuf.match(/^[\s\S]*?[,;:—]["')\]]?(?=\s)/))) {
    if (m[0].trim().length < 18) break;
    emitSent(m[0]); streamBuf = streamBuf.slice(m[0].length);
  }
  if (streamBuf.length > 90) {
    const cut = streamBuf.lastIndexOf(' ', 90);
    if (cut > 40) { emitSent(streamBuf.slice(0, cut)); streamBuf = streamBuf.slice(cut); }
  }
}
async function attempt(useTools, streaming) {
  const out = await callLLM(messages, maxTokens, { tools: useTools, ...(streaming ? { onToken } : {}) });
  if (typeof out === 'string') return { text: out, toolCalls: [] };
  return { text: String(out?.text || ''), toolCalls: out?.toolCalls || [] };
}

// Cloud blocked (402 no-credits / 403 model gate) → answer from the local
// Ollama brain so voice turns never die on account balance.
async function localFallback() {
  const body = JSON.stringify({ model: 'qwen3:4b', messages, max_tokens: maxTokens });
  const r = await fetch('http://127.0.0.1:11434/v1/chat/completions', {
    method: 'POST', headers: { 'content-type': 'application/json' }, body,
  });
  const j = await r.json();
  const text = String(j?.choices?.[0]?.message?.content || '').trim();
  if (!text) throw new Error(`local fallback empty (HTTP ${r.status})`);
  return { text, toolCalls: [], localFallback: true };
}

try {
  let res;
  try {
    const streaming = !!req.stream;
    res = await attempt(tools, streaming);
  } catch (e) {
    const msg = String(e?.message || e);
    if (/402|insufficient_credits|403|model_not_granted/.test(msg)) {
      console.error(`[llm_runner] cloud unavailable (${msg.slice(0, 120)}) — local fallback`);
      res = await localFallback();
    } else if (!tools) {
      throw e;
    } else {
      // Last-resort: if the provider still rejects the tool payload, answer
      // without tools rather than failing the whole voice turn.
      console.error(`[llm_runner] tools attempt failed (${msg.slice(0, 160)}) — retrying without tools`);
      streamBuf = '';
      res = await attempt(undefined, false);
      res.degradedNoTools = true;
    }
  }
  if (req.stream) emitSent(streamBuf);
  console.log(JSON.stringify({ ...res, model }));
} catch (e) {
  console.log(JSON.stringify({ error: String(e?.message || e).slice(0, 500), model }));
}
