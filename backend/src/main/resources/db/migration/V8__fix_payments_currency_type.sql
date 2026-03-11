-- payments.currency foi criada como CHAR(3) (character de comprimento fixo,
-- preenchido com espaços) em vez de VARCHAR(3), inconsistente com
-- products.price_currency VARCHAR(3). A conversão é implícita no PostgreSQL
-- e não requer USING.
ALTER TABLE payments
    ALTER COLUMN currency TYPE VARCHAR(3);
