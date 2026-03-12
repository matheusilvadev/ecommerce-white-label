-- =============================================================================
-- Seed: Categorias e Produtos de Exemplo
-- Uso: psql -U <user> -d <database> -f scripts/seed-products.sql
-- =============================================================================

-- Categorias
INSERT INTO categories (id, name, slug, active, created_at, updated_at)
VALUES
    ('a1b2c3d4-0001-0000-0000-000000000001', 'Eletrônicos',   'eletronicos', TRUE, NOW(), NOW()),
    ('a1b2c3d4-0002-0000-0000-000000000002', 'Roupas',        'roupas',      TRUE, NOW(), NOW()),
    ('a1b2c3d4-0003-0000-0000-000000000003', 'Livros',        'livros',      TRUE, NOW(), NOW())
ON CONFLICT (slug) DO NOTHING;

-- Produtos — Eletrônicos
INSERT INTO products (id, name, slug, description, price_amount, price_currency, category_id, stock_quantity, active, created_at, updated_at)
VALUES
    (
        'b1b2c3d4-0001-0000-0000-000000000001',
        'Smartphone Galaxy A55',
        'smartphone-galaxy-a55',
        'Smartphone Samsung Galaxy A55 5G, tela Super AMOLED de 6,6", câmera tripla de 50 MP, bateria de 5000 mAh e 128 GB de armazenamento.',
        2199.90, 'BRL',
        'a1b2c3d4-0001-0000-0000-000000000001',
        50, TRUE, NOW(), NOW()
    ),
    (
        'b1b2c3d4-0002-0000-0000-000000000002',
        'Notebook Lenovo IdeaPad 3',
        'notebook-lenovo-ideapad-3',
        'Notebook com processador Intel Core i5 de 12ª geração, 8 GB RAM, SSD 256 GB, tela Full HD de 15,6" e Windows 11.',
        3499.00, 'BRL',
        'a1b2c3d4-0001-0000-0000-000000000001',
        20, TRUE, NOW(), NOW()
    ),
    (
        'b1b2c3d4-0003-0000-0000-000000000003',
        'Fone de Ouvido Bluetooth JBL Tune 520BT',
        'fone-jbl-tune-520bt',
        'Fone over-ear sem fio com até 57h de bateria, Pure Bass Sound, dobrável e compatível com assistentes de voz.',
        299.90, 'BRL',
        'a1b2c3d4-0001-0000-0000-000000000001',
        100, TRUE, NOW(), NOW()
    ),

-- Produtos — Roupas
    (
        'b1b2c3d4-0004-0000-0000-000000000004',
        'Camiseta Básica 100% Algodão',
        'camiseta-basica-algodao',
        'Camiseta unissex de algodão penteado, corte regular fit, disponível nas cores preto, branco e cinza. Alta durabilidade e conforto.',
        59.90, 'BRL',
        'a1b2c3d4-0002-0000-0000-000000000002',
        200, TRUE, NOW(), NOW()
    ),
    (
        'b1b2c3d4-0005-0000-0000-000000000005',
        'Jaqueta Corta-Vento Impermeável',
        'jaqueta-corta-vento-impermeavel',
        'Jaqueta leve com capuz removível, tecido impermeável e respirável, ideal para atividades ao ar livre. Disponível nos tamanhos P ao GG.',
        189.00, 'BRL',
        'a1b2c3d4-0002-0000-0000-000000000002',
        80, TRUE, NOW(), NOW()
    ),

-- Produtos — Livros
    (
        'b1b2c3d4-0006-0000-0000-000000000006',
        'Clean Code — Robert C. Martin',
        'clean-code-robert-martin',
        'Guia definitivo para escrever código limpo, legível e sustentável. Leitura essencial para desenvolvedores de todos os níveis.',
        89.90, 'BRL',
        'a1b2c3d4-0003-0000-0000-000000000003',
        150, TRUE, NOW(), NOW()
    ),
    (
        'b1b2c3d4-0007-0000-0000-000000000007',
        'Domain-Driven Design — Eric Evans',
        'domain-driven-design-eric-evans',
        'O livro azul do DDD. Aborda modelagem estratégica e tática para sistemas complexos, com padrões como Aggregate, Repository e Domain Events.',
        129.90, 'BRL',
        'a1b2c3d4-0003-0000-0000-000000000003',
        75, TRUE, NOW(), NOW()
    ),
    (
        'b1b2c3d4-0008-0000-0000-000000000008',
        'O Programador Pragmático — Hunt & Thomas',
        'o-programador-pragmatico',
        'Clássico sobre boas práticas de desenvolvimento de software: automação, testes, refatoração e mentalidade de artesão do código.',
        79.90, 'BRL',
        'a1b2c3d4-0003-0000-0000-000000000003',
        90, TRUE, NOW(), NOW()
    )
ON CONFLICT (slug) DO NOTHING;
