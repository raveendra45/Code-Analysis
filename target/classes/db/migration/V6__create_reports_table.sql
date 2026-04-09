-- V6__create_reports_table.sql
-- MySQL-compatible schema

CREATE TABLE reports (
    id VARCHAR(36) PRIMARY KEY,
    scan_id VARCHAR(36) NOT NULL UNIQUE,
    format VARCHAR(10) NOT NULL DEFAULT 'PDF',
    s3_key VARCHAR(512) NOT NULL,
    download_url VARCHAR(2048),
    expires_at DATETIME(6),
    generated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_report_scan FOREIGN KEY (scan_id) REFERENCES scans(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_reports_scan_id ON reports(scan_id);
