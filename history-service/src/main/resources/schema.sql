CREATE TABLE IF NOT EXISTS generation_history (
    event_id     UUID                     PRIMARY KEY,
    entity_name  TEXT                     NOT NULL,
    id_type      VARCHAR(50)              NOT NULL,
    generated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status       VARCHAR(20)              NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_generation_history_date
    ON generation_history (generated_at DESC);
