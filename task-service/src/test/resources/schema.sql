CREATE TABLE IF NOT EXISTS task (
    id          UUID         DEFAULT RANDOM_UUID() NOT NULL PRIMARY KEY,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    starter_code TEXT,
    deadline    TIMESTAMP,
    review_deadline TIMESTAMP,
    max_score   INT,
    processed   BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted     BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS outbox_task (
    id              UUID      DEFAULT RANDOM_UUID() NOT NULL PRIMARY KEY,
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP,
    task_id         UUID,
    deadline        TIMESTAMP,
    review_deadline TIMESTAMP,
    max_score       INT,
    sent            BOOLEAN   NOT NULL DEFAULT FALSE
);
