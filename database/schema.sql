CREATE TABLE IF NOT EXISTS app_user (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS forest (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    county VARCHAR(100) NOT NULL,
    locality VARCHAR(255) NOT NULL,
    area NUMERIC(12, 2) NOT NULL,
    protection_status VARCHAR(255) NOT NULL,
    owner_id BIGINT NOT NULL REFERENCES app_user(id),
    responsible_ocol_id BIGINT NOT NULL REFERENCES app_user(id)
);

CREATE TABLE IF NOT EXISTS stand (
    id BIGSERIAL PRIMARY KEY,
    forest_id BIGINT NOT NULL REFERENCES forest(id) ON DELETE CASCADE,
    species VARCHAR(255) NOT NULL,
    age INTEGER NOT NULL,
    area NUMERIC(12, 2) NOT NULL,
    allowed_volume NUMERIC(12, 2) NOT NULL,
    intervention_type VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS cutting_request (
    id BIGSERIAL PRIMARY KEY,
    forest_id BIGINT NOT NULL REFERENCES forest(id),
    stand_id BIGINT NOT NULL REFERENCES stand(id),
    requester_id BIGINT NOT NULL REFERENCES app_user(id),
    requested_volume NUMERIC(12, 2) NOT NULL,
    reason TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    submitted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    reviewer_notes TEXT
);

CREATE TABLE IF NOT EXISTS marking_visit (
    id BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL REFERENCES cutting_request(id) ON DELETE CASCADE,
    official_id BIGINT NOT NULL REFERENCES app_user(id),
    scheduled_at TIMESTAMP NOT NULL,
    status VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS exploitation_lot (
    id BIGSERIAL PRIMARY KEY,
    forest_id BIGINT NOT NULL REFERENCES forest(id),
    contractor_id BIGINT NOT NULL REFERENCES app_user(id),
    approved_volume NUMERIC(12, 2) NOT NULL,
    start_date DATE NOT NULL,
    deadline DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    source_type VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS guard_contract (
    id BIGSERIAL PRIMARY KEY,
    forest_id BIGINT NOT NULL REFERENCES forest(id),
    ocol_id BIGINT NOT NULL REFERENCES app_user(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    responsible_engineer VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS alert (
    id BIGSERIAL PRIMARY KEY,
    forest_id BIGINT NOT NULL REFERENCES forest(id),
    county VARCHAR(100) NOT NULL,
    change_area NUMERIC(12, 2) NOT NULL,
    confidence NUMERIC(5, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS alert_settings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES app_user(id) ON DELETE CASCADE,
    notifications_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    selected_counties VARCHAR(1000)
);

CREATE INDEX IF NOT EXISTS idx_forest_owner ON forest(owner_id);
CREATE INDEX IF NOT EXISTS idx_forest_ocol ON forest(responsible_ocol_id);
CREATE INDEX IF NOT EXISTS idx_request_requester ON cutting_request(requester_id);
CREATE INDEX IF NOT EXISTS idx_request_status ON cutting_request(status);
CREATE INDEX IF NOT EXISTS idx_marking_request ON marking_visit(request_id);
CREATE INDEX IF NOT EXISTS idx_alert_county ON alert(county);

