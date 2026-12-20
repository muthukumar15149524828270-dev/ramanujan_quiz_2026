# Testing Guide

## 1. Automated Backend Integration Tests (No PostgreSQL Required)

```powershell
cd C:\Users\ELCOT\.gemini\antigravity\scratch\ramanujan-quiz-2026\backend
mvn test
```

Tests verify:
- All 25 exact Set A questions and exact answer keys are seeded.
- `/api/public/answer-key` returns `403` while the quiz is open.
- Student question payload never leaks `isCorrect` / `correct`.
- Register number normalization (`" 23cs 101 "` vs `"23cs101"`) blocks duplicates with `409 Conflict`.
- Score `21/25` qualifies and produces a valid `%PDF-` certificate.
- Score `20/25` returns `Not Qualified` and certificate endpoint returns `403 Forbidden`.
- Idempotent double submission preserves the original submission reason & certificate code.
- Admin endpoints require `ROLE_ADMIN` JWT (`401` without token), CSV & Excel export return `200`.

## 2. Frontend Production Build Verification

```powershell
cd C:\Users\ELCOT\.gemini\antigravity\scratch\ramanujan-quiz-2026\frontend
npm run build
```

## 3. Manual End-to-End Checklist Before Event Day

1. Upload your **original college certificate template** (PNG/JPG/PDF) in Admin Dashboard → Certificate Template.
2. Fine-tune X/Y coordinates, font sizes, and color using the live preview, then download a sample qualified PDF to verify crisp alignment and original dimensions.
3. Open **Student Flow** in an incognito window:
   - Register a test student (`TEST001`), confirm duplicate registration is rejected.
   - Verify 25 questions display in exact order with options A–D.
   - Test **switching tabs** — confirm immediate submission with ZERO warning popup and `TAB_SWITCH` reason logged in Admin.
   - Test **reloading** during an active attempt — confirm immediate submission with `NAVIGATION`.
   - Test scoring 20 vs 21 and verify certificate button appears and downloads PDF only for 21–25.
4. Clean up `TEST%` rows in PostgreSQL before opening the quiz to students.

## 4. Concurrency Smoke Test (Optional, Built-In Node Script)

```powershell
node load-tests/smoke-load-test.mjs http://localhost:8080 50
```
