# Ramanujan Birthday Mathematics Quiz 2026 – Set A

Complete, production-ready full-stack online mathematics quiz platform built for the **Srinivasa Ramanujan Birthday Celebration (22 December 2026)**, designed for 500–600 simultaneous students and lightweight local development on Windows 11 (no Docker required).

## Key Features

- **Exact 25 Set A Questions Seeded**: Database SQL seed (`database/seed_set_a.sql`) and idempotent Spring Boot `DataInitializer` load all 25 exact questions, options A–D, and answer key automatically.
- **Secure Backend Scoring & Answer-Key Protection**: Student APIs never expose correct answers; marks are computed only inside pessimistic-locked PostgreSQL transactions (`+1 / 0 / 0`).
- **Single Attempt Enforcement**: Normalized register numbers with PostgreSQL `UNIQUE` constraints on `students.register_number` and `quiz_attempts.student_id`.
- **Strict Browser-Level Anti-Cheating**: Immediate auto-submission with **zero warning popup or confirmation dialog** on tab switch (`visibilitychange`), page leave (`pagehide` + `sendBeacon`), browser navigation (`popstate`), or reload during an active attempt.
- **Idempotent Auto-Submission**: Records submission reason (`MANUAL`, `TIMEOUT`, `TAB_SWITCH`, `NAVIGATION`) with zero duplicate calculations or certificates.
- **Original College Certificate Template PDF Generator**: Upload your college's PNG, JPG, or PDF certificate template in the Admin Dashboard; Apache PDFBox overlays student details while preserving original dimensions and proportions. Strictly validates `score > 20` (21–25) on every download.
- **Full Admin Dashboard**: Live statistics, active participant monitoring, search & department/year filters, CSV/Excel export, 25-question management, registration/quiz toggles, and certificate template alignment preview.
- **500–600 Concurrent Users Ready Architecture**: Tuned HikariCP connection pooling, Tomcat thread pool, zero-join cached questions, lightweight stateless JWT auth, NAT-friendly rate limiting, plus k6 load test suite.

## Project Structure

```
ramanujan-quiz-2026/
├── database/          # PostgreSQL schema.sql & exact seed_set_a.sql
├── backend/           # Java Spring Boot 3.4 + Spring Security + JPA + PDFBox + POI
├── frontend/          # React 18 + Vite + Tailwind CSS + Axios
├── load-tests/        # k6 600-VU script, Node smoke tester, report template
└── docs/              # API, Windows 11 Setup, Security/Anti-Cheat, Testing, Deployment
```

## Quick Start (Windows 11, No Docker)

See [docs/WINDOWS_11_SETUP.md](docs/WINDOWS_11_SETUP.md) for complete step-by-step instructions.

## Documentation

- [API Documentation](docs/API_DOCUMENTATION.md)
- [Windows 11 Local Setup](docs/WINDOWS_11_SETUP.md)
- [Security & Anti-Cheating](docs/SECURITY_AND_ANTICHEAT.md)
- [Testing Guide](docs/TESTING_GUIDE.md)
- [Load Testing Report Template](load-tests/LOAD_TESTING_REPORT_TEMPLATE.md)
- [Production Deployment Guide](docs/DEPLOYMENT_GUIDE.md)
