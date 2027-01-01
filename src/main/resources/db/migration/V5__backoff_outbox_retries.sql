ALTER TABLE outbox ADD COLUMN next_attempt_at timestamptz NOT NULL DEFAULT now();
CREATE INDEX idx_outbox_pending_due ON outbox (next_attempt_at, id) WHERE NOT published;
