CREATE TABLE users (
    id         UUID                     NOT NULL,
    email      VARCHAR(255)             NOT NULL,
    name       VARCHAR(150),
    phone      VARCHAR(30),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_users       PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE      (email),
    CONSTRAINT fk_users_auth  FOREIGN KEY (id) REFERENCES auth_users (id)
);
