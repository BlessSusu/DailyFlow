CREATE TABLE analytics_events (
    id VARCHAR(36) PRIMARY KEY,
    event VARCHAR(64) NOT NULL,
    session_id VARCHAR(64),
    payload_json TEXT,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_analytics_event_created ON analytics_events (event, created_at DESC);
