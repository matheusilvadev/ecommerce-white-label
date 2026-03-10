CREATE TABLE products (
    id             UUID                     NOT NULL,
    name           VARCHAR(200)             NOT NULL,
    slug           VARCHAR(250)             NOT NULL,
    description    TEXT,
    price_amount   NUMERIC(15, 2)           NOT NULL,
    price_currency VARCHAR(3)               NOT NULL,
    category_id    UUID                     NOT NULL,
    stock_quantity INT                      NOT NULL DEFAULT 0,
    active         BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_products         PRIMARY KEY (id),
    CONSTRAINT uq_products_slug    UNIQUE      (slug),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT chk_stock_non_negative CHECK (stock_quantity >= 0)
);

CREATE INDEX idx_products_category_id ON products (category_id);
CREATE INDEX idx_products_active       ON products (active);
CREATE INDEX idx_products_price_amount ON products (price_amount);
