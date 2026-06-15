-- ─────────────────────────────────────────────────────────────────────────────
-- V1__create_schema.sql
-- Initial database schema for the portfolio API.
--
-- Laravel equivalent: database/migrations/2024_01_01_000000_create_portfolio_tables.php
-- This file runs ONCE on first startup and is never modified.
-- To change the schema later: create V2__add_something.sql
-- ─────────────────────────────────────────────────────────────────────────────


-- ─── Experiences ─────────────────────────────────────────────────────────────

CREATE TABLE experiences (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    company      VARCHAR(255) NOT NULL,
    role         VARCHAR(255) NOT NULL,
    period_start VARCHAR(100),
    period_end   VARCHAR(100),
    is_current   BOOLEAN      NOT NULL DEFAULT FALSE,
    sort_order   INT          NOT NULL DEFAULT 0
);

-- @ElementCollection table for responsibilities list
CREATE TABLE experience_responsibilities (
    experience_id BIGINT NOT NULL,
    sort_index    INT    NOT NULL,
    responsibility TEXT,
    PRIMARY KEY (experience_id, sort_index),
    FOREIGN KEY (experience_id) REFERENCES experiences (id) ON DELETE CASCADE
);


-- ─── Projects ────────────────────────────────────────────────────────────────

CREATE TABLE projects (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    role       VARCHAR(255),
    url        VARCHAR(255),
    period     VARCHAR(100),
    sort_order INT NOT NULL DEFAULT 0
);

-- @ElementCollection table for tech stack list
CREATE TABLE project_stack (
    project_id BIGINT NOT NULL,
    sort_index INT    NOT NULL,
    technology VARCHAR(255),
    PRIMARY KEY (project_id, sort_index),
    FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE
);

-- @ElementCollection table for highlights list
CREATE TABLE project_highlights (
    project_id BIGINT NOT NULL,
    sort_index INT    NOT NULL,
    highlight  TEXT,
    PRIMARY KEY (project_id, sort_index),
    FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE
);


-- ─── Skills ──────────────────────────────────────────────────────────────────

CREATE TABLE skill_categories (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
);

-- @ElementCollection table for skill items list
CREATE TABLE skill_items (
    skill_category_id BIGINT      NOT NULL,
    sort_index        INT         NOT NULL,
    item              VARCHAR(255),
    PRIMARY KEY (skill_category_id, sort_index),
    FOREIGN KEY (skill_category_id) REFERENCES skill_categories (id) ON DELETE CASCADE
);


-- ─── Admin Users ─────────────────────────────────────────────────────────────

CREATE TABLE admin_users (
    id       BIGINT       AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    CONSTRAINT uk_admin_username UNIQUE (username)
);
