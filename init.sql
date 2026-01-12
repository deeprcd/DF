-- Create Schemas
CREATE SCHEMA IF NOT EXISTS dev;
CREATE SCHEMA IF NOT EXISTS non_prod;
CREATE SCHEMA IF NOT EXISTS prod;

-- --- DEV Schema ---

CREATE TABLE IF NOT EXISTS dev.chq_sav_cif (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255),
    checking_account_number VARCHAR(255),
    savings_account_number VARCHAR(255),
    profile_type VARCHAR(50),
    data_state VARCHAR(20) DEFAULT 'NEW',
    updated_date_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS dev.cc_cif (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    email VARCHAR(100),
    checking_account_number VARCHAR(20),
    savings_account_number VARCHAR(20),
    credit_card_number VARCHAR(20),
    profile_type VARCHAR(50),
    data_state VARCHAR(20) DEFAULT 'NEW',
    updated_date_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS dev.inventory_thresholds (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(255),
    threshold_count INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS dev.api_audit_logs (
    id BIGSERIAL PRIMARY KEY,
    trace_id VARCHAR(255),
    service_name VARCHAR(255),
    target_url VARCHAR(255),
    method VARCHAR(10),
    status_code INTEGER,
    duration_ms BIGINT,
    error_body TEXT,
    created_at TIMESTAMP
);

-- --- NON_PROD Schema ---

CREATE TABLE IF NOT EXISTS non_prod.chq_sav_cif (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255),
    checking_account_number VARCHAR(255),
    savings_account_number VARCHAR(255),
    profile_type VARCHAR(255),
    data_state VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS non_prod.cc_cif (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255),
    checking_account_number VARCHAR(255),
    savings_account_number VARCHAR(255),
    credit_card_number VARCHAR(255),
    profile_type VARCHAR(255),
    data_state VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS non_prod.inventory_thresholds (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(255),
    threshold_count INTEGER NOT NULL
);

-- --- PROD Schema ---

CREATE TABLE IF NOT EXISTS prod.chq_sav_cif (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255),
    checking_account_number VARCHAR(255),
    savings_account_number VARCHAR(255),
    profile_type VARCHAR(255),
    data_state VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS prod.cc_cif (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255),
    checking_account_number VARCHAR(255),
    savings_account_number VARCHAR(255),
    credit_card_number VARCHAR(255),
    profile_type VARCHAR(255),
    data_state VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS prod.inventory_thresholds (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(255),
    threshold_count INTEGER NOT NULL
);

-- Seed initial thresholds for DEV
INSERT INTO dev.inventory_thresholds (category, threshold_count) VALUES ('CHQ_SAV_CIF', 50);
INSERT INTO dev.inventory_thresholds (category, threshold_count) VALUES ('CC_CIF', 50);
