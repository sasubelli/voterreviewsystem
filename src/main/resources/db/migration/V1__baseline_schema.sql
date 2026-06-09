CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE voter_records (
    voter_id VARCHAR(20) PRIMARY KEY,
    epic_number VARCHAR(20) UNIQUE NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    relative_name VARCHAR(150),
    age INT NOT NULL,
    gender VARCHAR(10),
    ac_code VARCHAR(10) NOT NULL,
    booth_number INT NOT NULL,
    aadhaar_secure_token VARCHAR(64) UNIQUE,
    status VARCHAR(20) DEFAULT 'ACTIVE'
);

CREATE TABLE sir_revision_log (
    log_id SERIAL PRIMARY KEY,
    voter_id VARCHAR(20) REFERENCES voter_records(voter_id),
    revision_cycle_year INT NOT NULL,
    change_type VARCHAR(20),
    field_changed VARCHAR(50),
    old_value TEXT,
    new_value TEXT,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_voter_records_ac_booth ON voter_records(ac_code, booth_number);
CREATE INDEX idx_voter_name_trgm ON voter_records USING gin (full_name gin_trgm_ops);
