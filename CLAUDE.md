# E-Commerce White-Label — Instruções para o Agente

## Contexto do Projeto
Sistema de e-commerce white-label, de loja única, genérico e robusto.
Comercializado como produto — o cliente final escolhe onde hospedar.
Cloud-agnostic, empacotado inteiramente em containers Docker.

## Arquitetura
- Padrão: Monólito Modular
- Backend: Java 21 + Spring Boot 3.x
- Frontend (loja): TypeScript + Next.js 14+ (App Router)
- Admin (painel): TypeScript + Next.js 14+ (App Router)
- Banco: PostgreSQL 16
- Cache: Redis 7
- Storage: MinIO (S3-compatible, substituível via STORAGE_PROVIDER)
- Pagamentos: Stripe
- Observabilidade: Prometheus + Grafana Loki + Jaeger + Alertmanager

## Regras de Arquitetura — OBRIGATÓRIAS

### 1. Clean Architecture por módulo
Cada módulo segue ESTRITAMENTE 4 camadas:
- domain/ → Entidades, Value Objects, Domain Events (zero dependências de framework)
- application/ → Use Cases, Ports (interfaces), Application Services
- infrastructure/ → JPA, Redis, APIs externas, adaptadores
- interface/ → Controllers, DTOs de request/response, Mappers

A regra de dependência é INVIOLÁVEL: domain ← application ← infrastructure
                                                           ← interface

### 2. Módulos se comunicam APENAS via:
- Interfaces publicadas (ports)
- Eventos de domínio Spring (@ApplicationEventPublisher)
- NUNCA acessar diretamente classes internas de outro módulo

### 3. Módulos existentes (não criar novos sem discussão)
auth, user, catalog, cart, order, payment, notification, storage, report

### 4. Shared Kernel
Apenas em: shared/dto, shared/exception, shared/event, shared/security, shared/validation
Deve ser estável — evoluir com cautela.

## Regras de Segurança — CRÍTICAS

### Autenticação
- Access Token: JWT (RSA-256, 15 minutos) → retornado no BODY
- Refresh Token: UUID opaco (7 dias) → httpOnly cookie (SameSite=Strict, Secure)
- NUNCA armazenar tokens em localStorage
- Rate limiting OBRIGATÓRIO em /auth/login e /auth/register (Bucket4j)

### Autorização
- RBAC com roles: ADMIN e BUYER
- @PreAuthorize em TODOS os endpoints protegidos
- userId SEMPRE extraído do JWT — NUNCA do body ou query param
- Toda query de recurso privado DEVE filtrar por userId

### Pagamentos
- Valor SEMPRE calculado server-side — NUNCA confiar no frontend
- Webhook Stripe: validar Stripe-Signature ANTES de processar
- Idempotência: checar stripeEventId no Redis antes de processar

### IDOR Prevention
- Order/Endereço/Dados pessoais: WHERE id = :id AND userId = :currentUserId
- Se não encontrar → NotFoundException (não vazar existência)

## Design Patterns — Usar APENAS quando necessário
- Repository Pattern: SEMPRE para persistência (isolar domínio do JPA)
- Strategy Pattern: storage (múltiplos providers)
- Observer Pattern: Spring Events para comunicação entre módulos
- Factory Pattern: criação de entidades com invariantes complexas
- Circuit Breaker: Resilience4j para chamadas ao Stripe e email
- PROIBIDO: over-engineering, padrões sem justificativa clara

## Stack de Dependências — Backend

### pom.xml — dependências principais
- spring-boot-starter-web
- spring-boot-starter-data-jpa
- spring-boot-starter-security
- spring-boot-starter-validation
- spring-boot-starter-actuator
- spring-boot-starter-data-redis
- jjwt-api + jjwt-impl + jjwt-jackson (JWT)
- stripe-java (Stripe SDK)
- resilience4j-spring-boot3 (Circuit Breaker)
- bucket4j-spring-boot-starter (Rate Limiting)
- micrometer-registry-prometheus (Métricas)
- opentelemetry-spring-boot-starter (Traces)
- flyway-core (Migrations)
- postgresql (Driver)
- mapstruct (Mapeamento DTO)
- lombok

## Stack de Dependências — Frontend e Admin

### package.json — dependências principais
- next@14+
- react + react-dom
- typescript
- tailwindcss
- axios (HTTP client)
- @tanstack/react-query (cache de dados)
- react-hook-form + zod (formulários e validação)
- lucide-react (ícones)

## Banco de Dados
- Migrations SEMPRE via Flyway (nunca spring.jpa.hibernate.ddl-auto=create)
- Scripts em: backend/src/main/resources/db/migration/
- Nomenclatura: V1__create_users.sql, V2__create_products.sql, etc.

## Testes
- Unitários: JUnit 5 + Mockito (camada application/)
- Integração: @SpringBootTest + Testcontainers (PostgreSQL + Redis reais)
- Cobertura mínima: 80% na camada application/

## Convenções de Código — Backend
- Pacote raiz: com.ecommerce
- Entidades com UUID como ID (nunca Long auto-increment exposto)
- Timestamps: createdAt, updatedAt em todas as entidades
- Respostas sempre em ApiResponse<T> ou PageResponse<T>
- Erros sempre em ErrorResponse com código, mensagem e timestamp

## Convenções de Código — Frontend
- App Router do Next.js 14+
- Server Components para páginas públicas (SEO)
- Client Components para áreas autenticadas
- Rotas públicas: app/(public)/
- Rotas BUYER: app/(buyer)/
- Rotas ADMIN: app/(admin)/

## O que NÃO fazer
- NUNCA commitar .env ou secrets
- NUNCA usar spring.jpa.hibernate.ddl-auto=create em produção
- NUNCA calcular preços no frontend
- NUNCA confiar em IDs vindos do cliente para autorização
- NUNCA SQL concatenado (usar queries parametrizadas)
- NUNCA comunicação direta entre módulos (usar events ou ports)
- NUNCA RabbitMQ ou mensageria externa (usar Spring Events internamente)
- NUNCA ELK Stack (usar Grafana Loki)
- NUNCA SSE para tracking de pedido (REST simples no carregamento)
- NUNCA criar módulos novos sem discutir primeiro

## Ordem de implementação sugerida
1. Estrutura base do backend (pom.xml, configurações, shared kernel)
2. Módulo auth (JWT, refresh token, rate limiting)
3. Módulo user (cadastro, perfil)
4. Módulo catalog (produtos, categorias, estoque)
5. Módulo storage (upload de imagens)
6. Módulo cart (carrinho Redis)
7. Módulo order (ciclo de vida do pedido)
8. Módulo payment (Stripe)
9. Módulo notification (emails via Spring Events)
10. Módulo report (dashboard ADMIN)
11. Frontend — loja do BUYER
12. Admin — painel ADMIN
13. Observabilidade (Prometheus, Loki, Jaeger)
14. Deploy (Docker Compose + Helm)

## Regras Inegociáveis
1. Nenhuma função nova sem testes escritos primeiro
2. Nenhum segredo hardcoded — tudo via variáveis de ambiente
3. Commits pequenos e descritivos — uma coisa por commit
4. Função com mais de 30 linhas precisa ser quebrada
5. Nenhuma dependência nova sem aprovação explícita

## Convenção de Commits
- feat: nova funcionalidade
- fix: correção de bug
- test: adição ou correção de testes
- chore: configuração, estrutura, dependências
- refactor: melhoria sem mudança de comportamento

## Instrução para o Agente
Antes de qualquer implementação:
1. Explique o que vai fazer em português
2. Liste os arquivos que vai criar ou modificar
3. Aguarde confirmação explícita antes de executar

Se sugerir uma função, escreva o teste antes do código.
Nunca instale dependências novas sem perguntar antes.
