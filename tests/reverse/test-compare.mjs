#!/usr/bin/env node
/**
 * NOVA-REVERSE-ENGINE · Binary Comparison Tests
 *
 * Tests binary/APK comparison, difference detection, and comparison
 * report generation. Verifies unavailable backends are reported
 * accurately.
 */
import assert from 'node:assert';
import { mkdtempSync, writeFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  compareBinaries,
  reaCompare,
  compareApkVersions,
  generateComparisonReport,
} from '../../apps/powers-pc/cli/nova-reverse-adapters.mjs';

let passed = 0;
let failed = 0;

function test(name, fn) {
  try {
    fn();
    passed++;
    console.log(`  PASS: ${name}`);
  } catch (err) {
    failed++;
    console.log(`  FAIL: ${name} — ${err.message}`);
  }
}

function report() {
  console.log(`\nBinary comparison tests: ${passed} passed, ${failed} failed`);
  process.exit(failed > 0 ? 1 : 0);
}

// ---- Test suite ----

test('compareBinaries falls back to internal comparison when rea not available', () => {
  // REA binary is not installed on this system; compareBinaries must
  // still produce a genuine internal comparison (fingerprints +
  // strings/symbols diff) and say so in its limitations, while the
  // direct reaCompare adapter below stays honestly UNSUPPORTED.
  const dir = mkdtempSync(join(tmpdir(), 'nova-compare-test-'));
  try {
    const a = join(dir, 'a.bin'), b = join(dir, 'b.bin');
    writeFileSync(a, Buffer.from('same-prefix\x00shared-string\x00only-in-a\x00'));
    writeFileSync(b, Buffer.from('same-prefix\x00shared-string\x00only-in-b\x00'));
    const result = compareBinaries(a, b);
    assert.strictEqual(result.ok, true);
    assert.strictEqual(result.state, 'PASS');
    assert.strictEqual(result.backend, 'rea-internal');
    assert.strictEqual(result.findings.identical, false);
    assert.ok(result.findings.added.strings.some(x => x.includes('only-in-b')));
    assert.ok(result.findings.removed.strings.some(x => x.includes('only-in-a')));
    assert.ok(result.limitations.some(l => /REA binary unavailable/.test(l)));

    const same = compareBinaries(a, a);
    assert.strictEqual(same.ok, true);
    assert.strictEqual(same.findings.identical, true);
  } finally { rmSync(dir, { recursive: true, force: true }); }
});

test('reaCompare returns UNSUPPORTED when not installed', () => {
  const result = reaCompare('/path/to/old.bin', '/path/to/new.bin');
  assert.strictEqual(result.ok, false);
  assert.strictEqual(result.state, 'UNSUPPORTED');
  assert.ok(result.error.includes('not installed'));
});

test('compareApkVersions returns FAIL when APKs cannot be analyzed', () => {
  const result = compareApkVersions('/path/to/old.apk', '/path/to/new.apk');
  assert.strictEqual(result.ok, false);
  assert.strictEqual(result.state, 'FAIL');
});

test('generateComparisonReport produces structured report', () => {
  const results = [
    { ok: true, state: 'PASS', backend: 'rea' },
    { ok: false, state: 'FAIL', backend: null },
    { ok: false, state: 'UNSUPPORTED', backend: null },
  ];
  const report = generateComparisonReport(results);
  assert.ok(report.reportId);
  assert.ok(report.generatedAt);
  assert.strictEqual(report.summary.totalCompared, 3);
  assert.strictEqual(report.summary.passed, 1);
  assert.strictEqual(report.summary.failed, 2);
  assert.strictEqual(report.summary.unsupported, 1);
});

test('binary comparison never reports unavailable backend as operational', () => {
  const result = reaCompare('/path/to/a', '/path/to/b');
  assert.strictEqual(result.state, 'UNSUPPORTED');
  assert.strictEqual(result.ok, false);
});

test('compareBinaries on nonexistent files handles gracefully', () => {
  // Internal fallback touches the files: missing input is a graceful
  // structured FAIL (never a throw, never a false PASS).
  const result = compareBinaries('/nonexistent/a', '/nonexistent/b');
  assert.strictEqual(result.ok, false);
  assert.strictEqual(result.state, 'FAIL');
});

report();