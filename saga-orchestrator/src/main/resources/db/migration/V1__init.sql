CREATE TABLE saga_instances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL UNIQUE,
    status VARCHAR(32) NOT NULL,
    current_step VARCHAR(32) NOT NULL,
    simulate_failure_step VARCHAR(64),
    context_json TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE processed_events (
    event_id VARCHAR(36) PRIMARY KEY,
    processed_at TIMESTAMP NOT NULL
);
