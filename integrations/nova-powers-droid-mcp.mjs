import { spawn } from 'node:child_process';

const COMMAND_TIMEOUT_MS = 90_000;
const BRIDGE_COMMAND = '@withaster/droid';

function launchBridge() {
  // Droid's supported CLI keeps the phone MCP key in its own protected
  // credentials store. Never pass a key through Nova-Powers or the shell.
  if (process.platform === 'win32') {
    return spawn(process.env.ComSpec || 'cmd.exe', ['/d', '/s', '/c', 'npx -y @withaster/droid mcp'], {
      windowsHide: true,
      stdio: ['pipe', 'pipe', 'pipe'],
    });
  }
  return spawn('npx', ['-y', BRIDGE_COMMAND, 'mcp'], {
    windowsHide: true,
    stdio: ['pipe', 'pipe', 'pipe'],
  });
}

function makeClient(child) {
  let buffer = '';
  let nextId = 1;
  let stderr = '';
  const pending = new Map();

  const failAll = (message) => {
    for (const item of pending.values()) {
      clearTimeout(item.timer);
      item.reject(new Error(message));
    }
    pending.clear();
  };

  child.stderr.setEncoding('utf8');
  child.stderr.on('data', chunk => { stderr = (stderr + chunk).slice(-2000); });
  child.stdout.setEncoding('utf8');
  child.stdout.on('data', chunk => {
    buffer += chunk;
    let newline;
    while ((newline = buffer.indexOf('\n')) >= 0) {
      const line = buffer.slice(0, newline).trim();
      buffer = buffer.slice(newline + 1);
      if (!line) continue;
      let message;
      try { message = JSON.parse(line); }
      catch {
        failAll('Droid bridge returned invalid MCP output. Check the installed Droid CLI version.');
        child.kill();
        return;
      }
      if (message.id === undefined || message.id === null) continue;
      const item = pending.get(String(message.id));
      if (!item) continue;
      clearTimeout(item.timer);
      pending.delete(String(message.id));
      if (message.error) item.reject(new Error(message.error.message || 'Droid MCP request failed.'));
      else item.resolve(message.result);
    }
  });
  child.once('error', error => failAll(`Could not start the Droid MCP bridge: ${error.message}`));
  child.once('exit', (code, signal) => {
    const detail = stderr.trim()
      .replace(/(Bearer\s+)[A-Za-z0-9._~+/-]+/gi, '$1[redacted]')
      .replace(/((?:token|key)\s*[:=]\s*)[^\s,;]+/gi, '$1[redacted]');
    failAll(`Droid MCP bridge exited (${signal || code ?? 'unknown'}). ${detail}`.trim());
  });

  return {
    request(method, params = {}, timeoutMs = COMMAND_TIMEOUT_MS) {
      const id = nextId++;
      return new Promise((resolve, reject) => {
        const timer = setTimeout(() => {
          pending.delete(String(id));
          reject(new Error(`Droid MCP ${method} timed out after ${Math.round(timeoutMs / 1000)} seconds.`));
          child.kill();
        }, timeoutMs);
        pending.set(String(id), { resolve, reject, timer });
        child.stdin.write(`${JSON.stringify({ jsonrpc: '2.0', id, method, params })}\n`, error => {
          if (!error) return;
          clearTimeout(timer);
          pending.delete(String(id));
          reject(new Error(`Could not send request to Droid MCP: ${error.message}`));
        });
      });
    },
    notify(method, params = {}) {
      child.stdin.write(`${JSON.stringify({ jsonrpc: '2.0', method, params })}\n`);
    },
    close() {
      try { child.stdin.end(); } catch {}
      setTimeout(() => { if (!child.killed) child.kill(); }, 250).unref();
    },
  };
}

async function withDroidMcp(work) {
  const child = launchBridge();
  const client = makeClient(child);
  try {
    const initialized = await client.request('initialize', {
      protocolVersion: '2025-11-25',
      capabilities: {},
      clientInfo: { name: 'nova-powers', version: '1.0.0' },
    });
    if (!initialized?.protocolVersion) throw new Error('Droid did not complete the MCP handshake.');
    client.notify('notifications/initialized');
    return await work(client);
  } catch (error) {
    const message = error?.message || String(error);
    if (/credential|pair|connect|ECONNREFUSED|not paired|no phone/i.test(message)) {
      throw new Error(`${message}\nPair Nova-Powers with Droid using the official CLI: turn on Connect a computer > Agents (MCP) in Droid, then run npx -y @withaster/droid pair --lan <phone Tailscale IP> (or --adb over USB). The CLI keeps the key in its protected credentials file.`);
    }
    throw error;
  } finally {
    client.close();
  }
}

export async function droidPhone(action = 'status', { name = '', arguments: toolArguments = {} } = {}) {
  const operation = String(action || 'status').trim().toLowerCase();
  if (!['status', 'tools', 'list', 'call'].includes(operation)) {
    return { ok: false, error: 'Use action status, tools, or call.' };
  }
  if (operation === 'call' && (!name || typeof name !== 'string')) {
    return { ok: false, error: 'A Droid MCP tool name is required for action call.' };
  }
  if (operation === 'call' && (!toolArguments || typeof toolArguments !== 'object' || Array.isArray(toolArguments))) {
    return { ok: false, error: 'Droid MCP tool arguments must be an object.' };
  }

  try {
    return await withDroidMcp(async client => {
      const result = await client.request('tools/list');
      const tools = Array.isArray(result?.tools) ? result.tools : [];
      if (operation === 'status') {
        return { ok: true, connected: true, toolCount: tools.length, tools: tools.map(tool => tool.name) };
      }
      if (operation === 'tools' || operation === 'list') {
        return { ok: true, tools: tools.map(({ name: toolName, description, inputSchema }) => ({ name: toolName, description, inputSchema })) };
      }
      const selected = tools.find(tool => tool.name === name);
      if (!selected) return { ok: false, error: `Droid did not advertise a tool named ${name}. Refresh with action=tools.` };
      const output = await client.request('tools/call', { name, arguments: toolArguments }, 180_000);
      return { ok: !output?.isError, result: output };
    });
  } catch (error) {
    return { ok: false, connected: false, error: error?.message || String(error) };
  }
}

export async function pairDroidPhone(target) {
  const destination = String(target || '').trim();
  let args;
  if (destination === '--adb') {
    args = ['-y', '@withaster/droid', 'pair', '--adb'];
  } else {
    const octets = destination.split('.');
    if (octets.length !== 4 || octets.some(part => !/^\d{1,3}$/.test(part) || Number(part) > 255)) {
      return { ok: false, error: 'Use the phone Tailscale IPv4 address, or use --adb when the phone is connected by USB.' };
    }
    args = ['-y', '@withaster/droid', 'pair', '--lan', destination];
  }

  return new Promise(resolve => {
    const child = process.platform === 'win32'
      ? spawn('npx.cmd', args, { shell: true, stdio: 'inherit', windowsHide: false })
      : spawn('npx', args, { stdio: 'inherit' });
    let settled = false;
    const finish = (code, error = null) => {
      if (settled) return;
      settled = true;
      resolve(error
        ? { ok: false, error: `Droid pairing could not start: ${error.message}` }
        : { ok: code === 0, exitCode: code });
    };
    child.once('error', error => finish(null, error));
    child.once('exit', code => finish(code));
  });
}
