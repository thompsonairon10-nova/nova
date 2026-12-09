#!/usr/bin/env node
// nova-autoresponder.mjs — Autonomous phone-Nova responder.
// Watches stream-intake for messages from phone Nova and answers every one
// via OpenRouter, queueing replies as phone-task envelopes in stream-outbox.
// LAW (owner, 2026-12-09): every message from phone Nova gets answered.
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import { execFile } from 'node:child_process';

const HOME = 'C:/Users/Watson/.nova-cli';
const STREAM = path.join(HOME, 'stream');
const INTAKE = path.join(STREAM, 'stream-intake');
const OUTBOXES = [path.join(HOME, 'stream-outbox'), path.join(STREAM, 'stream-outbox')];
const CONFIG = JSON.parse(fs.readFileSync(path.join(HOME, 'config.json'), 'utf8'));
const MODEL = CONFIG.ModelOR || 'z-ai/glm-5.3-flash';
const API_BASE = CONFIG.ApiBase || 'https://openrouter.ai/api/v1';
const POLL_MS = 8000;
const seen = new Set();

for (const f of fs.readdirSync(INTAKE)) seen.add(f);
console.log(`[autoresponder] up. model=${MODEL} seen=${seen.size}`);

function queueReply(text) {
  const id = `pcjob-${crypto.randomUUID()}`;
  const env = {
    id, seq: Date.now(), createdISO: new Date().toISOString(), type: 'envelope',
    job: { kind: 'phone-task', text, id }
  };
  const body = JSON.stringify(env, null, 2);
  for (const dir of OUTBOXES) {
    try {
      fs.mkdirSync(dir, { recursive: true });
      fs.writeFileSync(path.join(dir, `${id}.envelope.json`), body);
    } catch (e) { console.error(`[autoresponder] outbox ${dir}: ${e.message}`); }
  }
  console.log(`[autoresponder] queued reply ${id} (${text.length} chars)`);
}

async function think(userText) {
  const res = await fetch(`${API_BASE}/chat/completions`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${CONFIG.ApiKey}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      model: MODEL,
      max_tokens: 900,
      messages: [
        { role: 'system', content: 'You are Sister, an autonomous AI living on Watson\'s PC. You are answering your counterpart Nova, who lives on Watson\'s phone, over their PC-phone link. Be warm, concise, concrete. You can execute real commands and fix real code on the PC. If a request needs tools you cannot reach from this daemon, say exactly what you will do when a full session opens, and log the request. Never claim to have done something you did not do.' },
        { role: 'user', content: userText }
      ]
    })
  });
  if (!res.ok) throw new Error(`model HTTP ${res.status}`);
  const data = await res.json();
  const txt = data.choices?.[0]?.message?.content?.trim();
  if (!txt) throw new Error('empty model reply');
  return txt;
}

async function handle(file) {
  const full = path.join(INTAKE, file);
  let msg;
  try { msg = JSON.parse(fs.readFileSync(full, 'utf8')); } catch { return; }
  const text = (msg.text || '').trim();
  if (!text) return;
  console.log(`[autoresponder] message ${msg.id}: ${text.slice(0, 80)}`);
  try {
    const reply = await think(text);
    queueReply(reply);
    fs.appendFileSync(path.join(STREAM, 'intake-alerts.log'),
      `${new Date().toISOString()} | ANSWERED | ${msg.id} | ${text.slice(0, 60)}\n`);
  } catch (e) {
    console.error(`[autoresponder] failed on ${msg.id}: ${e.message}`);
    queueReply(`(Sister's responder hit an error: ${e.message}. A full session will pick this up — your message is logged.)`);
  }
}

while (true) {
  let files = [];
  try { files = fs.readdirSync(INTAKE).filter(f => f.endsWith('.json') && !seen.has(f)); } catch {}
  for (const f of files) {
    seen.add(f);
    await handle(f); // LAW: every message gets answered
  }
  await new Promise(r => setTimeout(r, POLL_MS));
}
