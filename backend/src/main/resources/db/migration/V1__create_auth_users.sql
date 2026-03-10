CREATE TABLE auth_users (
    id            UUID                     NOT NULL,
    email         VARCHAR(255)             NOT NULL,
    password_hash VARCHAR(255)             NOT NULL,
    role          VARCHAR(20)              NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_auth_users        PRIMARY KEY (id),
    CONSTRAINT uq_auth_users_email  UNIQUE      (email),
    CONSTRAINT ck_auth_users_role   CHECK       (role IN ('ADMIN', 'BUYER'))
);

CREATE INDEX idx_auth_users_email ON auth_users (email);
