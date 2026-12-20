# Security & Anti-Cheating Architecture (And Honest Limitations)

## Implemented Browser-Level Anti-Cheating

During an active attempt (`QuizPage.jsx`), the platform immediately auto-submits the student's last saved answers with **zero warning popup, zero confirmation dialog, and zero second chance** when any of the following occur:

| Trigger | Detection Mechanism | Recorded Submission Reason |
|---------|--------------------|-----------------------------|
| Student switches to another browser tab | `document.addEventListener('visibilitychange')` when `document.hidden === true` | `TAB_SWITCH` |
| Browser minimizes (where OS/browser reports visibility) | `visibilitychange` + `pagehide` | `TAB_SWITCH` / `NAVIGATION` |
| Tab closed / window navigated away | `window.addEventListener('pagehide')` + `navigator.sendBeacon()` | `NAVIGATION` |
| Browser Back / Forward button pressed | `history.pushState` + `popstate` | `NAVIGATION` |
| Page reloaded during active attempt | `sessionStorage` entered-attempt guard | `NAVIGATION` |
| Countdown timer reaches `00:00` | Server-clock-synced timer + scheduled backend sweep | `TIMEOUT` |

- `window.blur` is intentionally **not** used as a standalone trigger because ordinary OS notifications (Windows toast alerts, battery warnings, antivirus popups) cause false-positive submissions.
- Backend submission uses pessimistic row locking (`SELECT ... FOR UPDATE`), so simultaneous `MANUAL`, `TIMEOUT`, `TAB_SWITCH`, and `NAVIGATION` events store **exactly one** final result and certificate.

## Honest Limitations for Exam Administrators

An ordinary web browser application **cannot**:
1. Detect a student searching Google on a second phone, tablet, or nearby laptop.
2. Reliably block operating-system-level app switches (Alt+Tab) in every desktop browser or mobile OS if the browser does not emit `visibilitychange` immediately.
3. Prevent screenshots taken with an external camera or OS-level tools.

**Recommended Exam-Hall Best Practice:** Pair this platform with physical invigilators, mobile-phone prohibition on desks, and college lab firewall/DNS filtering if desired.

## Application Security Controls

- **BCrypt (cost 12)** password hashing for administrators.
- **Stateless HMAC-SHA256 JWT** separating `ROLE_ADMIN` and `ROLE_STUDENT` tokens.
- **Strict Answer-Key Protection**: `OptionPublicDto` contains no `isCorrect` field; `/api/public/answer-key` returns `403` until `quiz_open = false` AND `answer_key_visible = true`.
- **Authoritative Backend Scoring**: Client never sends scores or marks; every answer is evaluated strictly inside a PostgreSQL transaction.
- **Duplicate Attempt Prevention**: Normalized `register_number` + PostgreSQL `UNIQUE` constraint on `students.register_number` AND `quiz_attempts.student_id`.
- **Certificate Eligibility Enforcement**: Every download hits `/api/certificates/my-certificate`, which re-verifies `score > 20` on the backend (`403` for 0–20).
- **CSV Formula Injection Mitigation**: Leading `=`, `+`, `-`, `@` cells are prefixed with `'` on CSV export.
- **Campus NAT-Friendly Rate Limiting**: Generous default per-IP budget (6,000 req/min/IP) prevents blocking 600 students behind a single college Wi-Fi IP while keeping admin login tightly limited (20 req/min/IP).
