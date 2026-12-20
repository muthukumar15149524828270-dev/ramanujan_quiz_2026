# 600-User Load Testing Report — Ramanujan Birthday Mathematics Quiz 2026

> **Important Honesty Note:** Full 600-VU capacity has **not** yet been verified on this development laptop (8 GB RAM, Windows 11). Do **not** claim 600-user production capacity until the staging/production server passes the k6 test below against live PostgreSQL.

## Target Infrastructure (Recommended for 600 Simultaneous Students)

- **Backend**: 2–4 vCPU, 4–8 GB RAM, Java 17+, `-Xms1024m -Xmx2048m`
- **PostgreSQL**: Managed PostgreSQL 15–18 (2 vCPU, 4 GB RAM, `max_connections = 100`)
- **HikariCP**: `maximum-pool-size = 35`, `minimum-idle = 10`
- **Tomcat**: `threads.max = 250`, `accept-count = 300`

## How to Run k6 on Windows 11

```powershell
winget install GrafanaLabs.k6
k6 run -e BASE_URL=https://api.yourcollege.edu -e MAX_VUS=600 load-tests/k6-quiz-load-test.js
```

## Results Table (Fill After Running Against Staging/Production)

| Metric | Target SLA | Measured Value | Pass / Fail |
|--------|-----------|----------------|-------------|
| Concurrent Virtual Users | 600 | _Pending live run_ | — |
| HTTP Error Rate | < 2% | _Pending live run_ | — |
| Register (`POST /api/quiz/register`) Avg / P95 | P95 < 1500 ms | _Pending live run_ | — |
| Autosave (`POST /api/quiz/answer`) Avg / P95 | P95 < 800 ms | _Pending live run_ | — |
| Final Submit (`POST /api/quiz/submit`) Avg / P95 | P95 < 1500 ms | _Pending live run_ | — |
| Certificate PDF Avg / P95 | P95 < 2500 ms | _Pending live run_ | — |
| HikariCP Active Connections Peak | ≤ 35 | _Pending (`/actuator/metrics/hikaricp.connections.active`)_ | — |
| Backend CPU / Memory Peak | < 80% | _Pending_ | — |

## Cleanup After Load Test

Delete synthetic `K6%` / `SMK%` test rows before the real event:

```sql
DELETE FROM certificates WHERE student_id IN (SELECT id FROM students WHERE register_number LIKE 'K6%' OR register_number LIKE 'SMK%');
DELETE FROM student_answers WHERE attempt_id IN (SELECT a.id FROM quiz_attempts a JOIN students s ON s.id = a.student_id WHERE s.register_number LIKE 'K6%' OR s.register_number LIKE 'SMK%');
DELETE FROM quiz_attempts WHERE student_id IN (SELECT id FROM students WHERE register_number LIKE 'K6%' OR register_number LIKE 'SMK%');
DELETE FROM students WHERE register_number LIKE 'K6%' OR register_number LIKE 'SMK%';
```
