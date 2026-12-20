# Windows 11 Local Setup Instructions (No Docker Required)

Optimized for an 8 GB RAM Windows 11 laptop.

## Prerequisites Already Detected
- Java JDK
- Apache Maven (`mvn`)
- Node.js & npm
- PostgreSQL 18 (`psql`)

## Step 1: Create the PostgreSQL Database

Open **PowerShell** and connect to PostgreSQL:

```powershell
psql -U postgres -h localhost -p 5432
```

Inside `psql`:

```sql
CREATE DATABASE ramanujan_quiz_2026;
\c ramanujan_quiz_2026
\i 'C:/Users/ELCOT/.gemini/antigravity/scratch/ramanujan-quiz-2026/database/schema.sql'
\i 'C:/Users/ELCOT/.gemini/antigravity/scratch/ramanujan-quiz-2026/database/seed_set_a.sql'
SELECT COUNT(*) AS total_questions FROM questions;
\q
```

Expected output: `total_questions = 25`.

> **Tip:** Even if you only create the empty database `ramanujan_quiz_2026`, the Spring Boot `DataInitializer` automatically seeds the 25 exact Set A questions, default settings, and BCrypt admin user on startup in `dev` profile!

## Step 2: Start the Spring Boot Backend

```powershell
cd C:\Users\ELCOT\.gemini\antigravity\scratch\ramanujan-quiz-2026\backend
$env:DB_URL="jdbc:postgresql://localhost:5432/ramanujan_quiz_2026"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="YOUR_POSTGRES_PASSWORD"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="ChangeMe@2026"
mvn spring-boot:run
```

Backend runs on: `http://localhost:8080`  
Health check: `http://localhost:8080/actuator/health`

## Step 3: Start the React Frontend

Open a **second PowerShell window**:

```powershell
cd C:\Users\ELCOT\.gemini\antigravity\scratch\ramanujan-quiz-2026\frontend
npm install
npm run dev
```

Frontend runs on: `http://localhost:5173`  
Admin Portal: `http://localhost:5173/admin/login`

## Step 4: Optional — Add Local Ramanujan Photo

The homepage automatically loads:
1. `frontend/public/ramanujan-portrait.jpg` (if you place your college's preferred photo here)
2. `frontend/public/ramanujan-portrait.png`
3. Public-domain Wikimedia Commons portrait fallback
4. Dignified SVG emblem fallback if offline
