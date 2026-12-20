/**
 * Zero-dependency Node.js concurrency smoke test (fallback when k6 is not installed).
 * Usage:
 *   node load-tests/smoke-load-test.mjs http://localhost:8080 50
 */
const baseUrl = process.argv[2] || 'http://localhost:8080';
const concurrency = Number(process.argv[3] || 50);
const runId = String(Date.now()).slice(-6);

const ANSWER_KEY = {
  1: 'B', 2: 'C', 3: 'A', 4: 'A', 5: 'C',
  6: 'B', 7: 'B', 8: 'A', 9: 'C', 10: 'B',
  11: 'C', 12: 'C', 13: 'B', 14: 'C', 15: 'C',
  16: 'A', 17: 'B', 18: 'C', 19: 'B', 20: 'C',
  21: 'B', 22: 'B', 23: 'B', 24: 'C', 25: 'A',
};

function percentile(arr, p) {
  if (!arr.length) return 0;
  const sorted = [...arr].sort((a, b) => a - b);
  return sorted[Math.min(sorted.length - 1, Math.floor((p / 100) * sorted.length))];
}

async function runStudent(i) {
  const regNo = `SMK${runId}U${i}`;
  const timings = {};

  let t = performance.now();
  const regRes = await fetch(`${baseUrl}/api/quiz/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      fullName: `Smoke Student ${i}`,
      registerNumber: regNo,
      yearOfStudy: 'II Year',
      department: 'CSE',
    }),
  });
  timings.register = performance.now() - t;
  if (!regRes.ok) throw new Error(`Register failed (${regRes.status}) for ${regNo}`);
  const session = await regRes.json();

  const headers = {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${session.attemptToken}`,
  };

  t = performance.now();
  for (const q of session.questions.slice(0, 21)) {
    const res = await fetch(`${baseUrl}/api/quiz/answer`, {
      method: 'POST',
      headers,
      body: JSON.stringify({ questionId: q.id, selectedOptionKey: ANSWER_KEY[q.questionNumber] }),
    });
    if (!res.ok) throw new Error(`Save answer failed (${res.status})`);
  }
  timings.save21 = performance.now() - t;

  t = performance.now();
  const subRes = await fetch(`${baseUrl}/api/quiz/submit`, {
    method: 'POST',
    headers,
    body: JSON.stringify({ reason: 'MANUAL' }),
  });
  timings.submit = performance.now() - t;
  if (!subRes.ok) throw new Error(`Submit failed (${subRes.status})`);
  const result = await subRes.json();

  t = performance.now();
  const certRes = await fetch(`${baseUrl}/api/certificates/my-certificate`, { headers });
  timings.cert = performance.now() - t;
  if (!certRes.ok) throw new Error(`Cert failed (${certRes.status}) score=${result.score}`);
  return timings;
}

(async () => {
  console.log(`Running ${concurrency} concurrent students against ${baseUrl}...`);
  const results = await Promise.allSettled(Array.from({ length: concurrency }, (_, i) => runStudent(i + 1)));
  const ok = results.filter((r) => r.status === 'fulfilled').map((r) => r.value);
  const failed = results.filter((r) => r.status === 'rejected');

  console.log(`Succeeded: ${ok.length}/${concurrency} | Failed: ${failed.length}`);
  if (failed.length) console.log('Sample error:', failed[0].reason?.message);
  if (ok.length) {
    for (const metric of ['register', 'save21', 'submit', 'cert']) {
      const vals = ok.map((x) => x[metric]);
      const avg = vals.reduce((a, b) => a + b, 0) / vals.length;
      console.log(`${metric.padEnd(10)} avg=${avg.toFixed(1)}ms | p95=${percentile(vals, 95).toFixed(1)}ms`);
    }
  }
})();
