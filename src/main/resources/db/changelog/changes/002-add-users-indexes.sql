--liquibase formatted sql
--changeset dev:1
CREATE INDEX idx_users_active_created_id
ON lib_user (date_created DESC, id DESC)
WHERE deleted IS NULL;

CREATE INDEX idx_users_active_role_created_id
ON lib_user (role, date_created DESC, id DESC)
WHERE deleted IS NULL;

CREATE INDEX idx_users_active_email_id
ON lib_user (email ASC, id ASC)
WHERE deleted IS NULL;

CREATE INDEX idx_users_active_fullName_id
ON lib_user (full_name ASC, id ASC)
WHERE deleted IS NULL;

