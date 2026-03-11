CREATE TABLE orders (
    id               UUID                     NOT NULL,
    user_id          UUID                     NOT NULL,
    status           VARCHAR(20)              NOT NULL,
    total            NUMERIC(15, 2)           NOT NULL,
    shipping_street  VARCHAR(200)             NOT NULL,
    shipping_number  VARCHAR(20)              NOT NULL,
    shipping_complement VARCHAR(100),
    shipping_city    VARCHAR(100)             NOT NULL,
    shipping_state   VARCHAR(50)              NOT NULL,
    shipping_zip_code VARCHAR(20)             NOT NULL,
    shipping_country VARCHAR(10)              NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_orders PRIMARY KEY (id)
);

CREATE TABLE order_items (
    id           UUID           NOT NULL,
    order_id     UUID           NOT NULL,
    product_id   UUID           NOT NULL,
    product_name VARCHAR(200)   NOT NULL,
    unit_price   NUMERIC(15, 2) NOT NULL,
    quantity     INT            NOT NULL,

    CONSTRAINT pk_order_items       PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT chk_order_item_qty   CHECK (quantity > 0)
);

CREATE INDEX idx_orders_user_id    ON orders      (user_id);
CREATE INDEX idx_orders_status     ON orders      (status);
CREATE INDEX idx_order_items_order ON order_items (order_id);
