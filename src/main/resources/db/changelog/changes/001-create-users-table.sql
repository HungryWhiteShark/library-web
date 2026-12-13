--liquibase formatted sql
--changeset dev:1
create table IF not exists "lib_user" (
"id" BIGSERIAL,
"email" text not null,
"avatar"        TEXT,
"citizen_id"    TEXT,
"date_created"  TIMESTAMP(6) WITHOUT TIME ZONE,
"date_updated"  TIMESTAMP(6) WITHOUT TIME ZONE,
"deleted"       TIMESTAMP WITHOUT TIME ZONE,
"full_name"     TEXT                   not null,
"gender"        BOOLEAN                not null,
"password"      TEXT                   not null,
"phone_number"  TEXT,
"role"          INTEGER,
"birthdate"     TIMESTAMP(6) WITHOUT TIME ZONE,
"timezone"      CHARACTER VARYING(255) not null,
primary key ("id"));

