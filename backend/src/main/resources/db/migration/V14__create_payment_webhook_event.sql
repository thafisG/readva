-- Registro de notificações de pagamento já recebidas (idempotência).
-- Não guarda corpo da notificação nem dados pessoais.
CREATE TABLE payment_webhook_event (
    id UUID PRIMARY KEY,
    provider VARCHAR(40) NOT NULL,
    event_key VARCHAR(200) NOT NULL,
    topic VARCHAR(60) NOT NULL,
    resource_id VARCHAR(160),
    status VARCHAR(20) NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 1,
    received_at TIMESTAMP WITH TIME ZONE NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_payment_webhook_event UNIQUE (provider, event_key),
    CONSTRAINT ck_payment_webhook_event_status
        CHECK (status IN ('RECEIVED', 'PROCESSED', 'FAILED'))
);
