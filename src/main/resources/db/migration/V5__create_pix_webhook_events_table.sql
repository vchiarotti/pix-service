CREATE TABLE pix_webhook_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id VARCHAR(255) NOT NULL UNIQUE,
    end_to_end_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    occurred_at TIMESTAMP NOT NULL,
    processed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_webhook_events_end_to_end_id ON pix_webhook_events(end_to_end_id);
CREATE INDEX idx_webhook_events_event_id ON pix_webhook_events(event_id);
CREATE INDEX idx_webhook_events_occurred_at ON pix_webhook_events(occurred_at);



