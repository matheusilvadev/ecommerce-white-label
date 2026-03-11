CREATE TABLE payments (
    id                        UUID         NOT NULL PRIMARY KEY,
    order_id                  UUID         NOT NULL UNIQUE REFERENCES orders(id),
    user_id                   UUID         NOT NULL,
    amount                    NUMERIC(15,2) NOT NULL,
    currency                  CHAR(3)      NOT NULL,
    stripe_payment_intent_id  VARCHAR(100) NOT NULL UNIQUE,
    client_secret             VARCHAR(500) NOT NULL,
    status                    VARCHAR(20)  NOT NULL,
    created_at                TIMESTAMPTZ  NOT NULL,
    updated_at                TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_payments_order_id             ON payments(order_id);
CREATE INDEX idx_payments_user_id              ON payments(user_id);
CREATE INDEX idx_payments_stripe_intent_id     ON payments(stripe_payment_intent_id);
