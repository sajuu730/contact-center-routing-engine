CREATE TABLE agent_skills(agent_id uuid REFERENCES agents(id) ON DELETE CASCADE, skill text NOT NULL, PRIMARY KEY(agent_id,skill));
INSERT INTO agent_skills SELECT id,skill FROM agents;
CREATE INDEX agent_skills_lookup ON agent_skills(skill,agent_id);