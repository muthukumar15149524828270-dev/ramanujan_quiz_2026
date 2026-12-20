# Production Deployment Guide (500–600 Simultaneous Students)

## Recommended Cloud Architecture

- **Frontend (React + Vite)**: Vercel, Netlify, or Cloudflare Pages (CDN-backed, automatic HTTPS).
- **Backend (Spring Boot JAR)**: Render / Railway / AWS EC2 / DigitalOcean Droplet (2–4 vCPU, 4–8 GB RAM, behind Nginx/Caddy HTTPS).
- **Database (PostgreSQL 15–18)**: Neon, Supabase, Render PostgreSQL, or AWS RDS (2 vCPU, 4 GB RAM, `max_connections >= 100`).

> Never commit `.env`, database passwords, or `JWT_SECRET` to GitHub.

## 1. Database Migration & Seeding

Run both SQL scripts against your production PostgreSQL instance:

```bash
psql "$DB_URL" -f database/schema.sql
psql "$DB_URL" -f database/seed_set_a.sql
```

## 2. Backend Environment Variables

```env
SPRING_PROFILES_ACTIVE=prod
PORT=8080
DB_URL=jdbc:postgresql://<host>:5432/ramanujan_quiz_2026?sslmode=require
DB_USERNAME=<db_user>
DB_PASSWORD=<strong_db_password>
HIKARI_MAX_POOL_SIZE=35
HIKARI_MIN_IDLE=10
TOMCAT_MAX_THREADS=250
TOMCAT_ACCEPT_COUNT=300
JWT_SECRET=<generate-64-char-random-string>
ADMIN_USERNAME=<coordinator_username>
ADMIN_PASSWORD=<strong_coordinator_password>
CORS_ALLOWED_ORIGINS=https://quiz.yourcollege.edu
CERT_STORAGE_DIR=/var/data/ramanujan-quiz/certificates
RATE_LIMIT_ENABLED=true
RATE_LIMIT_PER_IP_PER_MIN=6000
RATE_LIMIT_ADMIN_LOGIN_PER_MIN=20
```

Build and run the production JAR:

```bash
cd backend
mvn clean package -DskipTests
java -Xms1024m -Xmx2048m -jar target/ramanujan-quiz-backend-1.0.0.jar
```

> Attach a **persistent disk** to `CERT_STORAGE_DIR` so the uploaded college certificate template survives restarts/redeploys.

## 3. Frontend Deployment

```env
VITE_API_BASE_URL=https://api.quiz.yourcollege.edu
```

Build command: `npm run build`  
Output directory: `dist`  
Configure SPA rewrite rule so all routes (`/register`, `/quiz`, `/result`, `/admin`) serve `index.html`.

## 4. HTTPS & Domain Setup

- Point `quiz.yourcollege.edu` to your frontend CDN.
- Point `api.quiz.yourcollege.edu` to your backend reverse proxy (Nginx/Caddy with Let's Encrypt TLS).
- Ensure `X-Forwarded-For` and `X-Forwarded-Proto` headers are forwarded (`server.forward-headers-strategy: framework` is already enabled in `application-prod.yml`).

## 5. Backup & Recovery

Take an automated snapshot right before and immediately after the quiz closes:

```bash
pg_dump -Fc "$DB_URL" -f "ramanujan_quiz_2026_$(date +%Y%m%d_%H%M).dump"
```

Restore if needed:

```bash
pg_restore --clean --no-owner -d "$DB_URL" ramanujan_quiz_2026_backup.dump
```
