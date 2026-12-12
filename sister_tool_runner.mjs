#!/usr/bin/env node
/**
 * Runner for the live-voice tool bridge: reads {"tool": "...", "args": {...}}
 * on stdin, executes it through Sister's real executeAction (Nova-Powers-CLI),
 * and prints the JSON result (capped). Approval holds in executeAction are
 * preserved. The secret vault is never reachable from voice.
 */
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { homedir } from 'node:os';
import { pathToFileURL } from 'node:url';

const raw = readFileSync(0, 'utf8');
let req;
try { req = JSON.parse(raw || '{}'); } catch { console.log(JSON.stringify({ ok: false, error: 'invalid JSON request' })); process.exit(0); }

const tool = String(req.tool || '').trim();
const args = (req.args && typeof req.args === 'object' && !Array.isArray(req.args)) ? req.args : {};
if (!tool) { console.log(JSON.stringify({ ok: false, error: 'tool is required' })); process.exit(0); }
if (tool === 'vault') {
  console.log(JSON.stringify({ ok: false, error: 'The secret vault is never accessible from live voice.' }));
  process.exit(0);
}

const entry = join(homedir(), 'Nova-Powers-CLI', 'nova-powers.mjs');
const { executeAction } = await import(pathToFileURL(entry).href);
const act = { ...args, tool };
const result = await executeAction(act, async () => { throw new Error('no LLM callback in voice tool bridge'); }, false, undefined, 0);
let text = typeof result === 'string' ? result : JSON.stringify(result);
if (text.length > 6000) text = text.slice(0, 6000) + '\n…[truncated]';
console.log(text);
