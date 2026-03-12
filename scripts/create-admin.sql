-- Cria (ou recria) o usuário ADMIN padrão.
-- Senha: Javadmin@01  (BCrypt $2a$10, cost 10)
--
-- Hash gerado com BCryptPasswordEncoder do Spring Security 6.4.3 — verificado.
--
-- Como executar:
--   psql "$DATABASE_URL" -f scripts/create-admin.sql
--
-- Seguro para re-executar: ON CONFLICT atualiza o registro se o e-mail já existir.

DO $$
DECLARE
    v_id   UUID        := 'a0000000-0000-0000-0000-000000000001';
    v_now  TIMESTAMPTZ := NOW();
    v_hash TEXT        := '$2a$10$Vm6E1UWzcJWMK92UWhrCA.Ew5yw7hp0GDULAcUFe1IUdRk6OnSYsq';
BEGIN
    -- 1. auth_users: credenciais e role
    INSERT INTO auth_users (id, email, password_hash, role, created_at, updated_at)
    VALUES (v_id, 'admin@ecommerce.local', v_hash, 'ADMIN', v_now, v_now)
    ON CONFLICT (email) DO UPDATE
        SET password_hash = EXCLUDED.password_hash,
            role          = EXCLUDED.role,
            updated_at    = EXCLUDED.updated_at;

    -- 2. users: perfil público (FK → auth_users.id, mesmo UUID)
    INSERT INTO users (id, email, name, email_verified, created_at, updated_at)
    VALUES (v_id, 'admin@ecommerce.local', 'Admin', TRUE, v_now, v_now)
    ON CONFLICT (email) DO UPDATE
        SET name           = EXCLUDED.name,
            email_verified = EXCLUDED.email_verified,
            updated_at     = EXCLUDED.updated_at;

    RAISE NOTICE 'Admin criado/atualizado: admin@ecommerce.local';
END;
$$;
