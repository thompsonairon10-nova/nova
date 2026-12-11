#!/usr/bin/env node
/**
 * SISTER LIVE INTAKE WORKER
 * Watches stream-intake/ for jobs sent from Nova on the phone over port 17655,
 * executes them using Sister's real PC tools + loopback-only local model, streams live steps
 * to <jobId>.steps.jsonl, and writes <jobId>.result.json to stream-outbox/.
 */
import fs from 'node:fs';
import path from 'node:path';
import { homedir } from 'node:os';
import { spawn } from 'node:child_process';
import { fileURLToPath, pathToFileURL } from 'node:url';

const HOME_CLI = path.join(homedir(), '.nova-cli');
const INTEGRATION_ROOT = path.dirname(fileURLToPath(import.meta.url));
const CLI_ROOT_CANDIDATES = [
  process.env.NOVA_CLI_ROOT,
  path.resolve(INTEGRATION_ROOT, '..'),
  path.join(homedir(), 'NovaCLI')
].filter(Boolean);
const CLI_ROOT = CLI_ROOT_CANDIDATES.find(root =>
  fs.existsSync(path.join(root, 'nova-terminal', 'nova-powers.mjs'))
) || path.join(homedir(), 'NovaCLI');
const NOVA_POWERS_ENTRY = process.env.NOVA_POWERS_ENTRY || path.join(CLI_ROOT, 'nova-terminal', 'nova-powers.mjs');
const { runSisterRequest } = await import(pathToFileURL(NOVA_POWERS_ENTRY).href);
const ROOTS = [CLI_ROOT, HOME_CLI];
const INTAKE_NAME = 'stream-intake';
const OUTBOX_NAME = 'stream-outbox';
const LOCAL_MODEL_PORT = Number(process.env.NOVA_LOCAL_MODEL_PORT || 17656);
const LOCAL_MODEL_URL = process.env.NOVA_LOCAL_MODEL_URL || `http://127.0.0.1:${LOCAL_MODEL_PORT}/v1`;
const LOCAL_MODEL_SERVER = path.join(CLI_ROOT, 'local-runtime', 'llama-server.exe');
const LOCAL_MODEL_FILE = path.join(CLI_ROOT, 'local-models', 'qwen3.5-2b-gguf--Qwen3.5-2B-Q4_K_M.gguf');
const MANAGE_LOCAL_MODEL = process.env.NOVA_LOCAL_MODEL_MANAGE === '1' || LOCAL_MODEL_URL.includes(`127.0.0.1:${LOCAL_MODEL_PORT}`);
let localModelProcess = null;
let localModelStderr = '';

for (const r of ROOTS) {
  try { fs.mkdirSync(path.join(r, INTAKE_NAME), { recursive: true }); } catch {}
  try { fs.mkdirSync(path.join(r, OUTBOX_NAME), { recursive: true }); } catch {}
}

function loadConfig() {
  try {
    let raw = fs.readFileSync(path.join(HOME_CLI, 'config.json'), 'utf8');
    if (raw.charCodeAt(0) === 0xFEFF) raw = raw.slice(1);
    return JSON.parse(raw);
  } catch {
    return {};
  }
}

function appendStep(jobId, kind, text) {
  const step = { ts: new Date().toISOString(), kind, text };
  const line = JSON.stringify({ ts: step.ts, jobId, kind, text }) + '\n';
  try {
    fs.appendFileSync(path.join(ROOTS[0], OUTBOX_NAME, `${jobId}.steps.jsonl`), line, 'utf8');
  } catch {}
  return step;
}

function writeResult(jobId, status, answer, steps, road) {
  const cleanAnswer = answer.startsWith('Sister:') || answer.startsWith('**[Sister]**')
    ? answer
    : `Sister: ${answer}`;
  const frame = {
    type: 'result',
    id: jobId,
    jobId,
    sender: 'Sister',
    from: 'Sister',
    via: `via ${road || 'tunnel'}`,
    status,
    steps,
    answer: cleanAnswer,
    finished: new Date().toISOString(),
    road: road || 'tunnel',
    seq: Date.now()
  };
  const tmp = path.join(ROOTS[0], OUTBOX_NAME, `${jobId}.result.json.tmp`);
  const dst = path.join(ROOTS[0], OUTBOX_NAME, `${jobId}.result.json`);
  fs.writeFileSync(tmp, JSON.stringify(frame), 'utf8');
  fs.renameSync(tmp, dst);
}

const activeJobs = new Set();
const doneJobs = new Set();

function delay(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

async function localModelReady() {
  try {
    const response = await fetch(`${LOCAL_MODEL_URL}/models`, { signal: AbortSignal.timeout(1500) });
    return response.ok;
  } catch {
    return false;
  }
}

async function ensureLocalModel() {
  if (await localModelReady()) return;
  if (!MANAGE_LOCAL_MODEL) {
    throw new Error(`Local model endpoint is not ready at ${LOCAL_MODEL_URL}. Start it or set NOVA_LOCAL_MODEL_URL to a running OpenAI-compatible server.`);
  }
  if (!fs.existsSync(LOCAL_MODEL_SERVER)) throw new Error(`Phone-origin work needs a local model server, but it is missing: ${LOCAL_MODEL_SERVER}`);
  if (!fs.existsSync(LOCAL_MODEL_FILE)) throw new Error(`Phone-origin work needs a local model file, but it is missing: ${LOCAL_MODEL_FILE}`);

  if (!localModelProcess || localModelProcess.exitCode !== null) {
    localModelStderr = '';
    localModelProcess = spawn(LOCAL_MODEL_SERVER, [
      '--model', LOCAL_MODEL_FILE,
      '--host', '127.0.0.1',
      '--port', String(LOCAL_MODEL_PORT),
      '--ctx-size', '16384',
      '--n-gpu-layers', '0',
      '--jinja'
    ], { cwd: CLI_ROOT, windowsHide: true, stdio: ['ignore', 'ignore', 'pipe'] });
    localModelProcess.stderr.on('data', chunk => {
      localModelStderr = (localModelStderr + chunk.toString()).slice(-4000);
    });
    localModelProcess.once('error', error => {
      localModelStderr = `${localModelStderr}\n${error.message}`.slice(-4000);
    });
  }

  for (let attempt = 0; attempt < 120; attempt++) {
    if (await localModelReady()) return;
    if (localModelProcess.exitCode !== null) {
      throw new Error(`The local Qwen server exited with code ${localModelProcess.exitCode}.${localModelStderr ? ` ${localModelStderr.trim()}` : ''}`);
    }
    await delay(500);
  }
  throw new Error(`The local Qwen server did not become ready at ${LOCAL_MODEL_URL}.${localModelStderr ? ` ${localModelStderr.trim()}` : ''}`);
}

async function processJobFile(filePath, fileName) {
  const baseId = fileName.replace(/\.json$/i, '');
  if (fileName.endsWith('.brain.json') || fileName.endsWith('.result.json')) return;
  if (activeJobs.has(baseId) || doneJobs.has(baseId)) return;

  let raw = '';
  try { raw = fs.readFileSync(filePath, 'utf8'); } catch { return; }
  let parsed = null;
  try { parsed = JSON.parse(raw); } catch {
    try { fs.unlinkSync(filePath); } catch {}
    return;
  }

  const ftype = String(parsed?.type || '');
  if (ftype === 'brain' || ftype === 'result' || ftype === 'result-ack' || ftype === 'brain-ack') {
    return;
  }

  const spec = parsed?.job || parsed?.envelope || parsed;
  const jobId = String(spec?.id || baseId);
  if (!jobId || activeJobs.has(jobId) || doneJobs.has(jobId)) return;

  const cfg = loadConfig();
  if (cfg.LinkSecret && spec?.secret && spec.secret !== cfg.LinkSecret) {
    try { fs.unlinkSync(filePath); } catch {}
    const steps = [appendStep(jobId, 'failed', 'Sister rejected job: link secret mismatch.')];
    writeResult(jobId, 'error', 'Sister: Link secret mismatch between phone and PC.', steps, spec?.road || 'tunnel');
    doneJobs.add(jobId);
    return;
  }

  activeJobs.add(jobId);
  try { fs.unlinkSync(filePath); } catch {}

  const road = String(spec?.road || 'tunnel');
  const promptText = String(spec?.text || spec?.prompt || spec?.task || spec?.message || JSON.stringify(spec));
  const steps = [];
  steps.push(appendStep(jobId, 'start', 'Sister claimed this task on your PC and is working on it.'));
  console.log(`\nPhone › ${promptText}\n[Sister-Worker] Claimed ${jobId}.`);

  try {
    await ensureLocalModel();
    const finalAnswer = await runSisterRequest(promptText, {
      localOnly: true,
      context: 'This task arrived from Nova on the phone over the authenticated live link. This PC is her computer/server/Linux desk: use the full PC toolkit to do the real work here - shell/commands, files, browser automation, app building, PC control, memory, and phone-link actions as needed. The one hard rule: signing keys, certificates, keystores, pairing secrets and config credentials stay on this PC and must never be copied into a result, the phone, or the link outbox.',
      onAction: async act => {
        steps.push(appendStep(jobId, 'step', `Sister running ${act.tool}...`));
      }
    });
    steps.push(appendStep(jobId, 'done', 'Sister finished the task.'));
    writeResult(jobId, 'done', finalAnswer, steps, road);
    console.log(`Sister › ${finalAnswer}\n[Sister-Worker] Completed ${jobId}\n`);
  } catch (e) {
    steps.push(appendStep(jobId, 'failed', `Sister error: ${e.message}`));
    writeResult(jobId, 'error', `Hit an error on the PC: ${e.message}`, steps, road);
    console.error(`[Sister-Worker] Failed job ${jobId}:`, e.message);
  } finally {
    doneJobs.add(jobId);
    activeJobs.delete(jobId);
  }
}

function scanIntake() {
  for (const root of ROOTS) {
    const dir = path.join(root, INTAKE_NAME);
    let entries = [];
    try { entries = fs.readdirSync(dir); } catch { continue; }
    for (const name of entries) {
      if (!name.endsWith('.json')) continue;
      processJobFile(path.join(dir, name), name);
    }
  }
}

const PC_DISPLAY_ENTRY = process.env.NOVA_PC_DISPLAY_ENTRY || path.join(CLI_ROOT, 'nova-terminal', 'nova-pc-display.mjs');
import(pathToFileURL(PC_DISPLAY_ENTRY).href).catch(error => console.error(`[PC display] ${error.message}`));
console.log('[Sister-Worker] Live intake worker watching stream-intake/ for Nova jobs...');
setInterval(scanIntake, 400);
scanIntake();
