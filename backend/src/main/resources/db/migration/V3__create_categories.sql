CREATE TABLE categories (
    id         UUID                     NOT NULL,
    name       VARCHAR(100)             NOT NULL,
    slug       VARCHAR(150)             NOT NULL,
    active     BOOLEAN                  NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_categories      PRIMARY KEY (id),
    CONSTRAINT uq_categories_slug UNIQUE      (slug)
);

CREATE INDEX idx_categories_active ON categories (active);
