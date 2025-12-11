CREATE TABLE idempotency_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope VARCHAR(100) NOT NULL,
    key_value VARCHAR(255) NOT NULL,
    response_data TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(scope, key_value)
);

CREATE INDEX idx_idempotency_keys_scope_key ON idempotency_keys(scope, key_value);



