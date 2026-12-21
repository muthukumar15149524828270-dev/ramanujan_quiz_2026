-- =============================================================================
-- RAMANUJAN BIRTHDAY MATHEMATICS QUIZ 2026 - SET A
-- PostgreSQL Database Schema (Compatible with PostgreSQL 14 - 18)
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- -----------------------------------------------------------------------------
-- 1. admin_users
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admin_users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(80)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(150) NOT NULL,
    role            VARCHAR(32)  NOT NULL DEFAULT 'ROLE_ADMIN',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    last_login_at   TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------------------------
-- 2. students
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    id               BIGSERIAL PRIMARY KEY,
    full_name        VARCHAR(150) NOT NULL,
    register_number  VARCHAR(50)  NOT NULL UNIQUE,
    year_of_study    VARCHAR(20)  NOT NULL,
    department       VARCHAR(100) NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_students_reg_not_blank CHECK (LENGTH(TRIM(register_number)) > 0),
    CONSTRAINT chk_students_name_not_blank CHECK (LENGTH(TRIM(full_name)) > 0)
);

CREATE INDEX IF NOT EXISTS idx_students_department ON students (department);
CREATE INDEX IF NOT EXISTS idx_students_year       ON students (year_of_study);
CREATE INDEX IF NOT EXISTS idx_students_created_at ON students (created_at DESC);

-- -----------------------------------------------------------------------------
-- 3. questions
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS questions (
    id               BIGSERIAL PRIMARY KEY,
    question_number  INTEGER      NOT NULL UNIQUE,
    question_set     VARCHAR(10)  NOT NULL DEFAULT 'SET_A',
    section_title    VARCHAR(150),
    question_text    TEXT         NOT NULL,
    marks            INTEGER      NOT NULL DEFAULT 1,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_questions_marks_positive CHECK (marks > 0),
    CONSTRAINT chk_questions_number_positive CHECK (question_number > 0)
);

CREATE INDEX IF NOT EXISTS idx_questions_set_active ON questions (question_set, active, question_number);

-- -----------------------------------------------------------------------------
-- 4. options
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS options (
    id           BIGSERIAL PRIMARY KEY,
    question_id  BIGINT       NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    option_key   VARCHAR(1)   NOT NULL,
    option_text  TEXT         NOT NULL,
    sort_order   INTEGER      NOT NULL,
    is_correct   BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_options_question_key UNIQUE (question_id, option_key),
    CONSTRAINT chk_options_key CHECK (option_key IN ('A', 'B', 'C', 'D'))
);

CREATE INDEX IF NOT EXISTS idx_options_question ON options (question_id, sort_order);

-- Enforce exactly one correct option per question (partial unique index)
CREATE UNIQUE INDEX IF NOT EXISTS uq_options_single_correct_per_question
    ON options (question_id) WHERE is_correct = TRUE;

-- -----------------------------------------------------------------------------
-- 5. quiz_attempts (One attempt per student enforced by UNIQUE constraint)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id                  BIGSERIAL PRIMARY KEY,
    attempt_uid         UUID         NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    student_id          BIGINT       NOT NULL UNIQUE REFERENCES students(id) ON DELETE RESTRICT,
    question_set        VARCHAR(10)  NOT NULL DEFAULT 'SET_A',
    status              VARCHAR(20)  NOT NULL DEFAULT 'IN_PROGRESS',
    started_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    expires_at          TIMESTAMPTZ  NOT NULL,
    submitted_at        TIMESTAMPTZ,
    submission_reason   VARCHAR(30),
    total_questions     INTEGER      NOT NULL DEFAULT 25,
    correct_count       INTEGER      NOT NULL DEFAULT 0,
    wrong_count         INTEGER      NOT NULL DEFAULT 0,
    unanswered_count    INTEGER      NOT NULL DEFAULT 25,
    score               INTEGER      NOT NULL DEFAULT 0,
    qualified           BOOLEAN      NOT NULL DEFAULT FALSE,
    client_ip           VARCHAR(64),
    user_agent          VARCHAR(512),
    last_heartbeat_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_attempts_status CHECK (status IN ('IN_PROGRESS', 'SUBMITTED')),
    CONSTRAINT chk_attempts_reason CHECK (
        submission_reason IS NULL OR
        submission_reason IN ('MANUAL', 'TIMEOUT', 'TAB_SWITCH', 'NAVIGATION')
    ),
    CONSTRAINT chk_attempts_score_range CHECK (score >= 0 AND score <= total_questions)
);

CREATE INDEX IF NOT EXISTS idx_attempts_status        ON quiz_attempts (status);
CREATE INDEX IF NOT EXISTS idx_attempts_qualified     ON quiz_attempts (qualified);
CREATE INDEX IF NOT EXISTS idx_attempts_score         ON quiz_attempts (score DESC);
CREATE INDEX IF NOT EXISTS idx_attempts_submitted_at  ON quiz_attempts (submitted_at DESC);
CREATE INDEX IF NOT EXISTS idx_attempts_heartbeat     ON quiz_attempts (status, last_heartbeat_at DESC);

-- -----------------------------------------------------------------------------
-- 6. student_answers (Idempotent upsert per attempt + question)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_answers (
    id                  BIGSERIAL PRIMARY KEY,
    attempt_id          BIGINT       NOT NULL REFERENCES quiz_attempts(id) ON DELETE CASCADE,
    question_id         BIGINT       NOT NULL REFERENCES questions(id) ON DELETE RESTRICT,
    selected_option_id  BIGINT       REFERENCES options(id) ON DELETE RESTRICT,
    selected_option_key VARCHAR(1),
    answered_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_student_answers_attempt_question UNIQUE (attempt_id, question_id),
    CONSTRAINT chk_selected_option_key CHECK (
        selected_option_key IS NULL OR selected_option_key IN ('A', 'B', 'C', 'D')
    )
);

CREATE INDEX IF NOT EXISTS idx_student_answers_attempt ON student_answers (attempt_id);

-- -----------------------------------------------------------------------------
-- 7. certificates (Only one certificate per qualified attempt)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS certificates (
    id                BIGSERIAL PRIMARY KEY,
    certificate_code  VARCHAR(64)  NOT NULL UNIQUE,
    attempt_id        BIGINT       NOT NULL UNIQUE REFERENCES quiz_attempts(id) ON DELETE RESTRICT,
    student_id        BIGINT       NOT NULL REFERENCES students(id) ON DELETE RESTRICT,
    score_snapshot    INTEGER      NOT NULL,
    issued_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    download_count    INTEGER      NOT NULL DEFAULT 0,
    last_downloaded_at TIMESTAMPTZ,
    CONSTRAINT chk_certificates_score_eligible CHECK (score_snapshot > 20)
);

CREATE INDEX IF NOT EXISTS idx_certificates_student ON certificates (student_id);

-- -----------------------------------------------------------------------------
-- 8. quiz_settings (Single-row persistent configuration managed by Admin)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quiz_settings (
    id                        INTEGER      PRIMARY KEY CHECK (id = 1),
    college_name              VARCHAR(200) NOT NULL DEFAULT 'Department of Mathematics & Engineering',
    event_title               VARCHAR(200) NOT NULL DEFAULT 'Ramanujan Birthday Mathematics Quiz 2026',
    event_subtitle            VARCHAR(200) NOT NULL DEFAULT 'Engineering Mathematics – Matrix and Calculus (Set A)',
    event_date                VARCHAR(60)  NOT NULL DEFAULT '22 December 2026',
    question_set              VARCHAR(10)  NOT NULL DEFAULT 'SET_A',
    duration_minutes          INTEGER      NOT NULL DEFAULT 25,
    passing_score_exclusive   INTEGER      NOT NULL DEFAULT 20, -- Only score > 20 qualifies (21–25)
    registration_enabled      BOOLEAN      NOT NULL DEFAULT TRUE,
    quiz_open                 BOOLEAN      NOT NULL DEFAULT TRUE,
    answer_key_visible        BOOLEAN      NOT NULL DEFAULT FALSE,
    template_filename         VARCHAR(255),
    template_content_type     VARCHAR(100),
    template_width_px         INTEGER,
    template_height_px        INTEGER,
    -- Percentage-based layout coordinates (0.0 to 1.0 from top-left) so positioning scales to any template
    cert_name_x_pct           DOUBLE PRECISION NOT NULL DEFAULT 0.50,
    cert_name_y_pct           DOUBLE PRECISION NOT NULL DEFAULT 0.48,
    cert_name_font_size       DOUBLE PRECISION NOT NULL DEFAULT 28.0,
    cert_reg_x_pct            DOUBLE PRECISION NOT NULL DEFAULT 0.50,
    cert_reg_y_pct            DOUBLE PRECISION NOT NULL DEFAULT 0.54,
    cert_reg_font_size        DOUBLE PRECISION NOT NULL DEFAULT 15.0,
    cert_show_reg_no          BOOLEAN      NOT NULL DEFAULT TRUE,
    cert_dept_x_pct           DOUBLE PRECISION NOT NULL DEFAULT 0.50,
    cert_dept_y_pct           DOUBLE PRECISION NOT NULL DEFAULT 0.59,
    cert_dept_font_size       DOUBLE PRECISION NOT NULL DEFAULT 14.0,
    cert_show_dept            BOOLEAN      NOT NULL DEFAULT TRUE,
    cert_score_x_pct          DOUBLE PRECISION NOT NULL DEFAULT 0.50,
    cert_score_y_pct          DOUBLE PRECISION NOT NULL DEFAULT 0.65,
    cert_score_font_size      DOUBLE PRECISION NOT NULL DEFAULT 14.0,
    cert_show_score           BOOLEAN      NOT NULL DEFAULT TRUE,
    cert_event_x_pct          DOUBLE PRECISION NOT NULL DEFAULT 0.50,
    cert_event_y_pct          DOUBLE PRECISION NOT NULL DEFAULT 0.72,
    cert_event_font_size      DOUBLE PRECISION NOT NULL DEFAULT 14.0,
    cert_show_event           BOOLEAN      NOT NULL DEFAULT FALSE,
    cert_date_x_pct           DOUBLE PRECISION NOT NULL DEFAULT 0.28,
    cert_date_y_pct           DOUBLE PRECISION NOT NULL DEFAULT 0.84,
    cert_date_font_size       DOUBLE PRECISION NOT NULL DEFAULT 12.0,
    cert_show_date            BOOLEAN      NOT NULL DEFAULT TRUE,
    cert_id_x_pct             DOUBLE PRECISION NOT NULL DEFAULT 0.76,
    cert_id_y_pct             DOUBLE PRECISION NOT NULL DEFAULT 0.90,
    cert_id_font_size         DOUBLE PRECISION NOT NULL DEFAULT 10.0,
    cert_show_id              BOOLEAN      NOT NULL DEFAULT TRUE,
    cert_text_color_hex       VARCHAR(7)   NOT NULL DEFAULT '#0B1F3A',
    updated_at                TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

INSERT INTO quiz_settings (id) VALUES (1) ON CONFLICT (id) DO NOTHING;
