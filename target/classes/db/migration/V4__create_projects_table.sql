-- V4__create_projects_table.sql
-- MySQL-compatible schema

CREATE TABLE projects (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    team_id VARCHAR(36),
    name VARCHAR(255) NOT NULL,
    source_type VARCHAR(20) NOT NULL,
    source_url VARCHAR(512),
    s3_key VARCHAR(512),
    spring_boot_version VARCHAR(20),
    java_version VARCHAR(10),
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_project_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_project_team FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_projects_user_id ON projects(user_id);
CREATE INDEX idx_projects_team_id ON projects(team_id);
CREATE INDEX idx_projects_created ON projects(created_at);
