-- Insere usuário ADMIN no banco de dados.
-- Senha: Javadmin@01  (hash bcrypt $2b$10, cost 10)
--
-- Como executar:
--   psql "$DATABASE_URL" -f scripts/create-admin.sql
--
-- Seguro para re-executar: o bloco DO ignora o insert se o e-mail já existir.

DO $$
DECLARE
    v_id   UUID := '04512158-ede8-48fe-9544-26b43ecdb677';
    v_now  TIMESTAMPTZ := NOW();
BEGIN
    -- 1. auth_users: credenciais e role
    INSERT INTO auth_users (id, email, password_hash, role, created_at, updated_at)
    VALUES (
        v_id,
        'devmatheusilva@gmail.com',
        '$2b$10$RaFClg.EvSF/9hw2iKnLfOR5BJkOabO/9CdgmwWtokXNynnY/SN0q',
        'ADMIN',
        v_now,
        v_now
    )
    ON CONFLICT (email) DO NOTHING;

    -- 2. users: perfil (FK → auth_users.id, mesmo UUID)
    INSERT INTO users (id, email, name, email_verified, created_at, updated_at)
    VALUES (
        v_id,
        'devmatheusilva@gmail.com',
        'Admin',
        TRUE,
        v_now,
        v_now
    )
    ON CONFLICT (email) DO NOTHING;
END;
$$;
