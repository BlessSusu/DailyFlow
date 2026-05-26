CREATE TABLE generation_history (
    id VARCHAR(36) PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    role VARCHAR(16) NOT NULL,
    report_type VARCHAR(16) NOT NULL,
    keywords_json TEXT NOT NULL,
    tone VARCHAR(32) NOT NULL,
    style VARCHAR(32) NOT NULL,
    busy_level INT NOT NULL,
    engine VARCHAR(16) NOT NULL,
    engine_used VARCHAR(16) NOT NULL,
    markdown TEXT NOT NULL,
    plain_text TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_history_session_created ON generation_history (session_id, created_at DESC);

CREATE TABLE user_preferences (
    session_id VARCHAR(64) PRIMARY KEY,
    role VARCHAR(16),
    report_type VARCHAR(16),
    tone VARCHAR(32),
    style VARCHAR(32),
    busy_level INT,
    engine VARCHAR(16),
    model_profile VARCHAR(64),
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE integration_credentials (
    id VARCHAR(36) PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    provider VARCHAR(32) NOT NULL,
    credential_json TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    UNIQUE (session_id, provider)
);

CREATE TABLE reminder_subscription (
    session_id VARCHAR(64) PRIMARY KEY,
    email VARCHAR(256) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    remind_hour INT NOT NULL DEFAULT 17,
    remind_minute INT NOT NULL DEFAULT 30,
    updated_at TIMESTAMP NOT NULL
);
