--liquibase formatted sql
--changeset maxim:1
CREATE TABLE notification_task (
                                   id BIGSERIAL PRIMARY KEY,
                                   chat_id BIGINT NOT NULL,
                                   message VARCHAR(255) NOT NULL,
                                   date_time TIMESTAMP NOT NULL
);