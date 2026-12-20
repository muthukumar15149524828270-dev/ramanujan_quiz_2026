# API Documentation — Ramanujan Birthday Mathematics Quiz 2026

Base URL (local): `http://localhost:8080`

## Public Endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `GET` | `/api/public/info` | None | Event title, college name, date, question count, duration, registration/quiz status. |
| `GET` | `/api/public/answer-key` | None | Returns 403 while quiz is open or hidden. Returns Set A answer key only after quiz is closed AND admin enables visibility. |
| `GET` | `/actuator/health` | None | Spring Boot health probe. |

## Student Quiz Endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `POST` | `/api/quiz/register` | None | Normalizes register number, validates uniqueness (`409 Conflict` if duplicate), creates student + single attempt, returns signed `attemptToken` + 25 questions (**NO answer key fields**). |
| `GET` | `/api/quiz/session` | Bearer Student JWT | Returns current attempt status, remaining time synced to server clock, 25 questions, and saved answers. |
| `POST` | `/api/quiz/answer` | Bearer Student JWT | Upserts one answer (`{ questionId, selectedOptionKey }`). Updates `last_heartbeat_at`. Rejects expired/submitted attempts (`409`). |
| `POST` | `/api/quiz/submit` | Bearer Student JWT **or** `attemptToken` in JSON body | Idempotent, pessimistic-locked finalization (`reason`: `MANUAL`, `TIMEOUT`, `TAB_SWITCH`, `NAVIGATION`). Calculates score server-side and generates certificate record if score > 20. Supports `navigator.sendBeacon`. |
| `GET` | `/api/quiz/result` | Bearer Student JWT | Returns full score breakdown, qualification status, submission reason, and certificate eligibility. |
| `POST` | `/api/quiz/heartbeat` | Bearer Student JWT | Updates active participant heartbeat timestamp for admin monitoring. |
| `GET` | `/api/certificates/my-certificate` | Bearer Student JWT | Streams high-resolution PDF certificate. Re-validates `score > 20` on backend every request (`403` otherwise). |

## Admin Endpoints (Protected by `ROLE_ADMIN` JWT)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/admin/auth/login` | Authenticates admin with BCrypt password hash, returns signed Admin JWT. |
| `GET` | `/api/admin/stats` | Returns total registrations, active participants (last 2 min heartbeat), completed, qualified, non-qualified, average score, highest score. |
| `GET` | `/api/admin/students` | Filterable list (`search`, `department`, `yearOfStudy`, `status`, `qualified`). |
| `GET` | `/api/admin/export/csv` | Downloads UTF-8 CSV (BOM included for Excel) with formula-injection protection. |
| `GET` | `/api/admin/export/excel` | Downloads formatted `.xlsx` workbook (Apache POI). |
| `GET` | `/api/admin/questions` | Lists all 25 questions including correct answer flags (admin only). |
| `PUT` | `/api/admin/questions/{id}` | Updates question wording/options/answer key and evicts in-memory cache immediately. |
| `GET` | `/api/admin/settings` | Reads persistent event & certificate layout settings. |
| `PUT` | `/api/admin/settings` | Updates registration toggle, quiz open/close, answer key visibility, duration, and certificate field alignment. |
| `POST` | `/api/admin/certificate-template` | Multipart upload (`file`: PNG, JPG/JPEG, or single-page PDF up to 15 MB). Preserves exact dimensions and proportions. |
| `GET` | `/api/admin/certificate-template` | Serves active template bytes for admin preview. |
| `GET` | `/api/admin/certificates/{attemptId}` | Generates/downloads PDF certificate for any qualified attempt. |
