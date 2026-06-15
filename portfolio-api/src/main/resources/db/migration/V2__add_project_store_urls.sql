-- V2: Add optional App Store and Play Store URL columns to projects
ALTER TABLE projects ADD COLUMN app_store_url VARCHAR(512);
ALTER TABLE projects ADD COLUMN play_store_url VARCHAR(512);
