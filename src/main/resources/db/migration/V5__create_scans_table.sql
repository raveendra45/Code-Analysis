-- V5__create_scans_table.sql
-- MySQL-compatible schema

CREATE TABLE scans (
    id VARCHAR(36) PRIMARY KEY,
    project_id VARCHAR(36) NOT NULL,
    triggered_by VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'QUEUED',
    total_files_analyzed INT NOT NULL DEFAULT 0,
    total_issues INT NOT NULL DEFAULT 0,
    critical_issues INT NOT NULL DEFAULT 0,
    high_issues INT NOT NULL DEFAULT 0,
    medium_issues INT NOT NULL DEFAULT 0,
    low_issues INT NOT NULL DEFAULT 0,
    overall_score INT,
    error_message VARCHAR(1000),
    started_at DATETIME(6),
    completed_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_scan_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    CONSTRAINT fk_scan_user FOREIGN KEY (triggered_by) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_scans_project_id ON scans(project_id);
CREATE INDEX idx_scans_status ON scans(status);
CREATE INDEX idx_scans_created ON scans(created_at);

CREATE TABLE scan_results (
    id VARCHAR(36) PRIMARY KEY,
    scan_id VARCHAR(36) NOT NULL,
    category VARCHAR(30) NOT NULL,
    category_score INT NOT NULL,
    issues_count INT NOT NULL DEFAULT 0,
    metadata JSON,
    CONSTRAINT fk_scan_result FOREIGN KEY (scan_id) REFERENCES scans(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_scan_results_scan_id ON scan_results(scan_id);

CREATE TABLE issues (
    id VARCHAR(36) PRIMARY KEY,
    scan_id VARCHAR(36) NOT NULL,
    rule_id VARCHAR(20) NOT NULL,
    rule_name VARCHAR(255) NOT NULL,
    category VARCHAR(30) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    file_path VARCHAR(512) NOT NULL,
    line_number INT,
    column_number INT,
    code_snippet VARCHAR(1000),
    description VARCHAR(2000) NOT NULL,
    recommendation VARCHAR(2000) NOT NULL,
    documentation_url VARCHAR(512),
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_issue_scan FOREIGN KEY (scan_id) REFERENCES scans(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_issues_scan_id ON issues(scan_id);
CREATE INDEX idx_issues_severity ON issues(severity);
CREATE INDEX idx_issues_category ON issues(category);
