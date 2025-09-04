-- V2__alter_users_display_name_nullable.sql

ALTER TABLE users
    MODIFY COLUMN display_name VARCHAR(255) NULL;
