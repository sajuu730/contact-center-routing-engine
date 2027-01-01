CREATE TABLE consumer_inbox (
    event_id bigint PRIMARY KEY CHECK (event_id > 0),
    task_id uuid NOT NULL REFERENCES tasks(id),
    event_type varchar(32) NOT NULL CHECK (event_type IN ('ASSIGNED','COMPLETED','WAITING','DEAD_LETTER')),
    topic varchar(64) NOT NULL CHECK (topic IN ('routing.events','routing.dead-letter')),
    received_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_consumer_inbox_task_received ON consumer_inbox (task_id, received_at DESC);
