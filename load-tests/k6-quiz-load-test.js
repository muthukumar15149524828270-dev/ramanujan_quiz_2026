import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';

/**
 * k6 Load Test — Ramanujan Birthday Mathematics Quiz 2026 (Set A)
 * Simulates up to 600 simultaneous students:
 *   1. Register & start quiz
 *   2. Autosave answers across questions
 *   3. Submit final quiz
 *   4. Download PDF certificate (for qualified scores 21–25)
 *
 * Run:
 *   k6 run -e BASE_URL=http://localhost:8080 load-tests/k6-quiz-load-test.js
 *
 * For a gentler laptop smoke test first:
 *   k6 run -e BASE_URL=http://localhost:8080 -e MAX_VUS=100 load-tests/k6-quiz-load-test.js
 */

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const MAX_VUS = Number(__ENV.MAX_VUS || 600);
const RUN_ID = __ENV.RUN_ID || String(Date.now());

const registerDuration = new Trend('quiz_register_ms');
const saveAnswerDuration = new Trend('quiz_save_answer_ms');
const submitDuration = new Trend('quiz_submit_ms');
const certDuration = new Trend('quiz_cert_pdf_ms');
const quizErrorRate = new Rate('quiz_errors');

const ANSWER_KEY = {
  1: 'B', 2: 'C', 3: 'A', 4: 'A', 5: 'C',
  6: 'B', 7: 'B', 8: 'A', 9: 'C', 10: 'B',
  11: 'C', 12: 'C', 13: 'B', 14: 'C', 15: 'C',
  16: 'A', 17: 'B', 18: 'C', 19: 'B', 20: 'C',
  21: 'B', 22: 'B', 23: 'B', 24: 'C', 25: 'A',
};

export const options = {
  scenarios: {
    simultaneous_students: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '20s', target: Math.round(MAX_VUS * 0.25) },
        { duration: '30s', target: MAX_VUS },
        { duration: '60s', target: MAX_VUS },
        { duration: '20s', target: 0 },
      ],
      gracefulRampDown: '15s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.02'],
    quiz_register_ms: ['p(95)<1500'],
    quiz_save_answer_ms: ['p(95)<800'],
    quiz_submit_ms: ['p(95)<1500'],
    quiz_cert_pdf_ms: ['p(95)<2500'],
    quiz_errors: ['rate<0.02'],
  },
};

export default function () {
  const regNo = `K6${RUN_ID.slice(-5)}V${__VU}I${__ITER}`;
  const shouldQualify = __VU % 4 === 0; // ~25% score 22/25 to load-test PDF generation

  // 1. Register & start quiz
  const regRes = http.post(
    `${BASE_URL}/api/quiz/register`,
    JSON.stringify({
      fullName: `Load Test Student ${__VU}`,
      registerNumber: regNo,
      yearOfStudy: ['I Year', 'II Year', 'III Year', 'IV Year'][__VU % 4],
      department: ['CSE', 'ECE', 'EEE', 'MECH', 'IT', 'AI & DS'][__VU % 6],
    }),
    { headers: { 'Content-Type': 'application/json' } }
  );
  registerDuration.add(regRes.timings.duration);

  const regOk = check(regRes, { 'registered 201': (r) => r.status === 201 });
  if (!regOk) {
    quizErrorRate.add(1);
    return;
  }

  const session = regRes.json();
  const authHeaders = {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${session.attemptToken}`,
  };

  // 2. Autosave answers across all 25 questions
  const questions = session.questions || [];
  for (let i = 0; i < questions.length; i++) {
    const q = questions[i];
    const correctKey = ANSWER_KEY[q.questionNumber] || 'A';
    const picked = shouldQualify
      ? (q.questionNumber <= 22 ? correctKey : 'D')
      : (q.questionNumber <= 15 ? correctKey : 'D');

    const ansRes = http.post(
      `${BASE_URL}/api/quiz/answer`,
      JSON.stringify({ questionId: q.id, selectedOptionKey: picked }),
      { headers: authHeaders }
    );
    saveAnswerDuration.add(ansRes.timings.duration);
    if (!check(ansRes, { 'answer saved 200': (r) => r.status === 200 })) {
      quizErrorRate.add(1);
    }
    // Realistic brief think time between autosaves
    if (i % 5 === 0) sleep(0.2);
  }

  // 3. Submit final quiz
  const subRes = http.post(
    `${BASE_URL}/api/quiz/submit`,
    JSON.stringify({ reason: 'MANUAL', attemptToken: session.attemptToken }),
    { headers: authHeaders }
  );
  submitDuration.add(subRes.timings.duration);

  const subOk = check(subRes, { 'submitted 200': (r) => r.status === 200 });
  if (!subOk) {
    quizErrorRate.add(1);
    return;
  }

  const result = subRes.json();

  // 4. Download PDF certificate if qualified
  if (result.qualified) {
    const certRes = http.get(`${BASE_URL}/api/certificates/my-certificate`, {
      headers: { Authorization: `Bearer ${session.attemptToken}` },
    });
    certDuration.add(certRes.timings.duration);
    if (!check(certRes, { 'pdf 200': (r) => r.status === 200 && r.body.startsWith('%PDF-') })) {
      quizErrorRate.add(1);
    }
  } else {
    quizErrorRate.add(0);
  }
}
