-- CampusTech Hub - PostgreSQL schema

-- Users (owner: Adriana)
CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL    PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(254) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('ADMIN', 'USER'))
);

-- Workshops
CREATE TABLE IF NOT EXISTS workshops (
    id             BIGSERIAL    PRIMARY KEY,
    title          VARCHAR(150) NOT NULL,
    description    VARCHAR(500) NOT NULL,
    mentor         VARCHAR(255) NOT NULL,
    category       VARCHAR(255) NOT NULL,
    starts_at      TIMESTAMP    NOT NULL,
    max_capacity   INTEGER      NOT NULL,
    occupied_seats INTEGER      NOT NULL DEFAULT 0,
    status         VARCHAR(20)  NOT NULL,
    version        BIGINT,
    CONSTRAINT ck_workshops_capacity CHECK (max_capacity > 0),
    CONSTRAINT ck_workshops_seats CHECK (occupied_seats >= 0 AND occupied_seats <= max_capacity),
    CONSTRAINT ck_workshops_status CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'FINISHED', 'CANCELLED'))
);

CREATE INDEX IF NOT EXISTS idx_workshop_status_starts_at ON workshops (status, starts_at);

-- Enrollments (one row per user and workshop; a cancelled one is reactivated, not duplicated)
CREATE TABLE IF NOT EXISTS enrollments (
    id           BIGSERIAL   PRIMARY KEY,
    user_id      BIGINT      NOT NULL,
    workshop_id  BIGINT      NOT NULL,
    status       VARCHAR(20) NOT NULL,
    enrolled_at  TIMESTAMP   NOT NULL,
    cancelled_at TIMESTAMP,
    CONSTRAINT fk_enrollments_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_enrollments_workshop FOREIGN KEY (workshop_id) REFERENCES workshops (id),
    CONSTRAINT uk_enrollment_user_workshop UNIQUE (user_id, workshop_id),
    CONSTRAINT ck_enrollments_status CHECK (status IN ('ACTIVE', 'CANCELLED'))
);
