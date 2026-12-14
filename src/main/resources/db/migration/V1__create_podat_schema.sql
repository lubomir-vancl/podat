CREATE TABLE departments (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    name VARCHAR(200) NOT NULL UNIQUE,
    description VARCHAR(2000),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE operators (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    login_identity VARCHAR(320) NOT NULL UNIQUE,
    display_name VARCHAR(200) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE operator_department_memberships (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    operator_id UUID NOT NULL REFERENCES operators(id) ON DELETE RESTRICT,
    department_id UUID NOT NULL REFERENCES departments(id) ON DELETE RESTRICT,
    role VARCHAR(40) NOT NULL CHECK (role IN ('OPERATOR', 'DEPARTMENT_ADMIN')),
    valid_from TIMESTAMP WITH TIME ZONE NOT NULL,
    valid_to TIMESTAMP WITH TIME ZONE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_membership_operator_department UNIQUE (operator_id, department_id),
    CONSTRAINT ck_membership_validity CHECK (valid_to IS NULL OR valid_to >= valid_from)
);

CREATE TABLE channels (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    name VARCHAR(200) NOT NULL,
    type VARCHAR(40) NOT NULL CHECK (type IN ('EMAIL', 'DATA_BOX')),
    purpose VARCHAR(40) NOT NULL CHECK (purpose IN ('EXTERNAL', 'REFERENT_INTERNAL')),
    endpoint_identifier VARCHAR(320) NOT NULL,
    default_department_id UUID REFERENCES departments(id) ON DELETE RESTRICT,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX ix_channels_active_type ON channels(active, type);

CREATE TABLE referents (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    display_name VARCHAR(200) NOT NULL,
    type VARCHAR(30) NOT NULL CHECK (type IN ('PERSON', 'SYSTEM')),
    contact_address VARCHAR(320),
    department_id UUID REFERENCES departments(id) ON DELETE RESTRICT,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX ix_referents_department_active ON referents(department_id, active);

CREATE TABLE communication_parties (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    identifier_type VARCHAR(30) NOT NULL CHECK (identifier_type IN ('EMAIL', 'DATA_BOX_ID')),
    identifier_value VARCHAR(320) NOT NULL,
    CONSTRAINT uk_party_identifier UNIQUE (identifier_type, identifier_value)
);

CREATE TABLE cases (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(30) NOT NULL CHECK (status IN ('NEW', 'OPEN', 'IN_PROGRESS', 'RESOLVED')),
    department_id UUID REFERENCES departments(id) ON DELETE RESTRICT,
    channel_id UUID NOT NULL REFERENCES channels(id) ON DELETE RESTRICT,
    party_id UUID REFERENCES communication_parties(id) ON DELETE RESTRICT
);

CREATE INDEX ix_cases_department_status_updated ON cases(department_id, status, updated_at DESC);
CREATE INDEX ix_cases_party ON cases(party_id);
CREATE INDEX ix_cases_channel ON cases(channel_id);

CREATE TABLE messages (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    case_id UUID REFERENCES cases(id) ON DELETE RESTRICT,
    direction VARCHAR(20) NOT NULL CHECK (direction IN ('INBOUND', 'OUTBOUND')),
    status VARCHAR(20) NOT NULL,
    channel_id UUID NOT NULL REFERENCES channels(id) ON DELETE RESTRICT,
    party_id UUID REFERENCES communication_parties(id) ON DELETE RESTRICT,
    referent_id UUID REFERENCES referents(id) ON DELETE RESTRICT,
    sender_address VARCHAR(500),
    recipient_addresses TEXT,
    subject VARCHAR(1000),
    body_text TEXT,
    body_html TEXT,
    message_id_header VARCHAR(1000),
    in_reply_to VARCHAR(1000),
    thread_identifier VARCHAR(1000),
    external_message_id VARCHAR(320),
    received_at TIMESTAMP WITH TIME ZONE,
    sent_at TIMESTAMP WITH TIME ZONE,
    retry_count INTEGER NOT NULL DEFAULT 0 CHECK (retry_count >= 0),
    last_delivery_error TEXT,
    CONSTRAINT ck_message_direction_status_case CHECK (
        (direction = 'INBOUND' AND status IN ('NEW', 'REJECTED') AND case_id IS NULL)
        OR (direction = 'INBOUND' AND status = 'ACCEPTED' AND case_id IS NOT NULL)
        OR (direction = 'OUTBOUND' AND status IN ('QUEUED', 'SENT', 'DEAD'))
    ),
    CONSTRAINT uk_message_channel_external_id UNIQUE (channel_id, external_message_id)
);

CREATE INDEX ix_messages_case_received ON messages(case_id, received_at);
CREATE INDEX ix_messages_outbound_queue ON messages(direction, status, created_at);

CREATE TABLE attachments (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    message_id UUID NOT NULL REFERENCES messages(id) ON DELETE RESTRICT,
    file_name VARCHAR(500) NOT NULL,
    content_type VARCHAR(200),
    size_bytes BIGINT CHECK (size_bytes IS NULL OR size_bytes >= 0),
    storage_reference VARCHAR(1000)
);

CREATE INDEX ix_attachments_message ON attachments(message_id);

CREATE TABLE case_events (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    case_id UUID NOT NULL REFERENCES cases(id) ON DELETE RESTRICT,
    event_type VARCHAR(100) NOT NULL,
    actor_type VARCHAR(30) NOT NULL CHECK (actor_type IN ('OPERATOR', 'REFERENT', 'SYSTEM')),
    actor_id UUID,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    message_id UUID REFERENCES messages(id) ON DELETE RESTRICT,
    data_json TEXT
);

CREATE INDEX ix_case_events_timeline ON case_events(case_id, occurred_at, id);
