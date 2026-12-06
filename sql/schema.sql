CREATE TABLE IF NOT EXISTS apps (
                                    id BIGSERIAL PRIMARY KEY,
                                    name VARCHAR(255) NOT NULL,
    url VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS health_checks (
                                             id BIGSERIAL PRIMARY KEY,
                                             app_id BIGINT NOT NULL,
                                             status VARCHAR(255) NOT NULL,
    reason VARCHAR(255),
    response_time_ms BIGINT,
    checked_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_health_checks_apps
    FOREIGN KEY (app_id)
    REFERENCES apps(id)
    );

CREATE TABLE IF NOT EXISTS app_users (
                                         id BIGSERIAL PRIMARY KEY,
                                         username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL
    );

CREATE INDEX IF NOT EXISTS idx_health_checks_app_id
    ON health_checks(app_id);

CREATE INDEX IF NOT EXISTS idx_health_checks_checked_at
    ON health_checks(checked_at);

CREATE INDEX IF NOT EXISTS idx_app_users_username
    ON app_users(username);
