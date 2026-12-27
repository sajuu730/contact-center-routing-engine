ALTER TABLE tasks ADD COLUMN sla_seconds integer;
UPDATE tasks SET sla_seconds=round(extract(epoch from deadline-created))::integer;
ALTER TABLE tasks ALTER COLUMN sla_seconds SET NOT NULL;
