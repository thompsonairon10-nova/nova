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
const tools = Array.isArray(req.tools) && req.tools.length ? req.tools : undefined;
const maxTokens = Math.max(64, Math.min(2000, Number(req.max_tokens || req.maxTokens || 700) || 700));

const entry = join(homedir(), 'Nova-Powers-CLI', 'nova-powers.mjs');
const { callLLM, providerStatus } = await import(pathToFileURL(entry).href);
const model = (() => { try { return providerStatus?.().model || ''; } catch { return ''; } })();

try {
  const out = await callLLM(messages, maxTokens, { tools });
  if (typeof out === 'string') {
    console.log(JSON.stringify({ text: out, toolCalls: [], model }));
  } else {
    console.log(JSON.stringify({ text: String(out?.text || ''), toolCalls: out?.toolCalls || [], model }));
  }
} catch (e) {
  console.log(JSON.stringify({ error: String(e?.message || e).slice(0, 500), model }));
}
