#  E-Commerce White Label

[![Java](https://img.shields.io/badge/Java-80.8%25-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://github.com/matheusilvadev/ecommerce-white-label)
[![TypeScript](https://img.shields.io/badge/TypeScript-18.6%25-3178C6?style=flat&logo=typescript&logoColor=white)](https://github.com/matheusilvadev/ecommerce-white-label)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat&logo=docker&logoColor=white)](https://github.com/matheusilvadev/ecommerce-white-label)
[![Stripe](https://img.shields.io/badge/Stripe-Payments-635BFF?style=flat&logo=stripe&logoColor=white)](https://stripe.com)

Plataforma de e-commerce white label completa, construída de ponta a ponta com **Spring Framework** no back-end e **React** no front-end. O projeto vai além do CRUD: inclui integração com **Stripe** para pagamentos, painel administrativo dedicado e uma stack de **observabilidade** com Grafana, Prometheus e Loki.

---

## Arquitetura

```
ecommerce-white-label/
│
├── backend/              # API REST — Spring Boot (Java)
│   └── ...               # Arquitetura monolítica modular
│
├── frontend/             # Loja do cliente — React (TypeScript)
│   └── ...               # Interface de compra e navegação
│
├── admin/                # Painel administrativo — React (TypeScript)
│   └── ...               # Gestão de produtos, pedidos e configurações
│
├── deploy/               # Scripts e configs de deploy
├── scripts/              # Utilitários de automação
│
├── grafana/              # Dashboards de observabilidade
├── prometheus/           # Coleta de métricas
├── loki/                 # Agregação de logs
├── promtail/             # Agente de coleta de logs
│
├── docker-compose.dev.yml            # Ambiente de desenvolvimento
└── docker-compose.observability.yml  # Stack de monitoramento
```

O projeto segue uma **arquitetura monolítica modular** — os domínios são separados em módulos internos com responsabilidades bem definidas, facilitando a manutenção e uma futura migração para microsserviços se necessário.

---

## Tech Stack

### Back-end
| Tecnologia | Uso |
|---|---|
| **Java** | Linguagem principal do back-end |
| **Spring Boot** | Framework para API REST |
| **Spring Security** | Autenticação e autorização |
| **Stripe API** | Processamento de pagamentos |
| **Maven** | Gerenciamento de dependências |

### Front-end
| Tecnologia | Uso |
|---|---|
| **React** | Framework de UI |
| **TypeScript** | Tipagem estática |

### Infraestrutura & DevOps
| Tecnologia | Uso |
|---|---|
| **Docker / Docker Compose** | Containerização e orquestração |
| **Grafana** | Dashboards de monitoramento |
| **Prometheus** | Coleta e armazenamento de métricas |
| **Loki** | Agregação de logs |
| **Promtail** | Agente de envio de logs para o Loki |

---

##  Observabilidade

Um diferencial deste projeto é a stack completa de observabilidade, separada em seu próprio `docker-compose.observability.yml`:

- **Prometheus** coleta métricas da aplicação Spring Boot (JVM, HTTP requests, latência, etc.)
- **Loki + Promtail** agrega logs de todos os containers em tempo real
- **Grafana** unifica tudo em dashboards visuais

Para subir apenas a stack de observabilidade:

```bash
docker compose -f docker-compose.observability.yml up -d
```

---

## Como Rodar

### Pré-requisitos
- Java 17+
- Node.js 18+
- Docker e Docker Compose

### Desenvolvimento

```bash
# Clone o repositório
git clone https://github.com/matheusilvadev/ecommerce-white-label.git
cd ecommerce-white-label

# Suba o ambiente de desenvolvimento
docker compose -f docker-compose.dev.yml up -d
```

### Variáveis de Ambiente

Crie um arquivo `.env` na raiz com suas credenciais:

```env
STRIPE_SECRET_KEY=sk_test_...
STRIPE_PUBLIC_KEY=pk_test_...
```

> ⚠️ Nunca commite suas chaves reais. Use chaves de teste do Stripe para desenvolvimento.

---

## Pagamentos com Stripe

A integração com o Stripe permite:

- Criação de sessões de checkout
- Processamento seguro de pagamentos
- Webhooks para atualização de status de pedidos

---

## Estrutura do Projeto

| Pasta | Descrição |
|---|---|
| `backend/` | API REST Spring Boot — autenticação, produtos, pedidos, pagamentos |
| `frontend/` | Loja do cliente — catálogo, carrinho, checkout |
| `admin/` | Painel admin — gestão de produtos, pedidos e configurações |
| `deploy/` | Scripts e configurações para deploy |
| `scripts/` | Utilitários de automação |
| `grafana/` | Provisioning de dashboards Grafana |
| `prometheus/` | Configuração do Prometheus |
| `loki/` | Configuração do Loki |
| `promtail/` | Configuração do Promtail |

---

## Decisões Técnicas

- **Monolito modular** em vez de microsserviços — simplifica o deploy e o desenvolvimento para um projeto desta escala, mas mantém a separação de domínios
- **Docker Compose separados** para dev e observabilidade — permite ligar/desligar o monitoramento sem afetar o ambiente de desenvolvimento
- **Stripe** como gateway de pagamento — SDK maduro, excelente documentação e suporte a webhooks
- **Stack de observabilidade completa** — mesmo sendo um projeto pessoal, a prática de monitoramento reflete cenários reais de produção

---

## Licença

Este projeto é de uso pessoal e educacional.

---

## Autor

**Matheus Oliveira**
- GitHub: [@matheusilvadev](https://github.com/matheusilvadev)
- LinkedIn: [Matheus Oliveira](https://www.linkedin.com/in/dev-matheus-silva/)
