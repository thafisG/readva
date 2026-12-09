CREATE TABLE reader_subscription (
    reader_id UUID PRIMARY KEY,
    plan_code VARCHAR(20) NOT NULL DEFAULT 'FREE',
    status VARCHAR(20) NOT NULL DEFAULT 'INACTIVE',
    provider VARCHAR(40),
    provider_customer_id VARCHAR(160),
    provider_subscription_id VARCHAR(160),
    current_period_ends_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_reader_subscription_reader
        FOREIGN KEY (reader_id) REFERENCES reader_account (id) ON DELETE CASCADE,
    CONSTRAINT ck_reader_subscription_plan
        CHECK (plan_code IN ('FREE', 'PLUS')),
    CONSTRAINT ck_reader_subscription_status
        CHECK (status IN ('INACTIVE', 'ACTIVE', 'PAST_DUE', 'CANCELED')),
    CONSTRAINT uq_reader_subscription_provider_id
        UNIQUE (provider, provider_subscription_id)
);
