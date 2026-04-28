# Ticket Platform

Plataforma completa de venda de ingressos com backend Spring Boot, frontend Next.js e infraestrutura Docker.

## 🏗️ Arquitetura

```
┌─────────────────┐      ┌──────────────────┐      ┌─────────────────┐
│   Frontend      │      │   Ticket App     │      │    Payment      │
│   Next.js       │─────▶│   Spring Boot    │◀────▶│   Spring Boot   │
│   :3000         │      │   :8080          │      │   :8081         │
└─────────────────┘      └──────────────────┘      └─────────────────┘
         │                        │                        │
         │                        │                        │
         └────────────────────────┼────────────────────────┘
                                  │
                    ┌─────────────┼─────────────┐
                    │             │             │
              ┌─────▼─────┐ ┌────▼────┐ ┌──────▼──────┐
              │  MongoDB  │ │  Redis  │ │  RabbitMQ   │
              │  :27017   │ │  :6379  │ │  :5672      │
              │           │ │         │ │             │
              │  Dados    │ │ Cache   │ │ Mensageria  │
              └───────────┘ └─────────┘ └─────────────┘
```

### Fluxo de Requisição

1. **Frontend** (Next.js) consome APIs do **Ticket App**
2. **Ticket App** gerencia eventos, ingressos e compras
3. **Payment Processor** processa pagamentos de forma assíncrona
4. **MongoDB** armazena todos os dados
5. **Redis** faz cache de consultas frequentes
6. **RabbitMQ** gerencia fila de processamento de pagamentos

## 🚀 Inicialização Rápida

### Com Docker (Recomendado)

```bash
# 1. Verificar pré-requisitos
./scripts/check-prerequisites.sh

# 2. Iniciar todos os serviços
make up
# ou: docker-compose up -d --build

# 3. Verificar status
make health
# ou: docker-compose ps

# 4. Acessar aplicações
# Frontend: http://localhost:3000
# API: http://localhost:8080/swagger-ui.html
```

### Sem Docker (Desenvolvimento)

```bash
# 1. Backend
cd ticket-app
./gradlew bootRun

# 2. Frontend
cd web-app
npm install
npm run dev
```

## 📦 Serviços

| Serviço | Porta | Descrição |
|---------|-------|-----------|
| **Frontend** | 3000 | Next.js 14 + React 18 + TypeScript |
| **Ticket App** | 8080 | API principal (Spring Boot, Kotlin) |
| **Payment** | 8081 | Processador de pagamentos |
| **MongoDB** | 27017 | Banco de dados principal |
| **Redis** | 6379 | Cache de consultas |
| **RabbitMQ** | 5672 | Fila de mensagens |
| **RabbitMQ Management** | 15672 | Interface administrativa |

## 🛠️ Tecnologias

### Backend (Spring Boot)
- **Linguagem**: Kotlin 1.9.23
- **Framework**: Spring Boot 3.2.2
- **Banco de Dados**: MongoDB (dados estruturados)
- **Cache**: Redis (consultas frequentes)
- **Mensageria**: RabbitMQ (processamento assíncrono)
- **Segurança**: Spring Security + JWT
- **Build**: Gradle 8.5
- **Testes**: JUnit 5, Mockito, Testcontainers

### Frontend (Next.js)
- **Framework**: Next.js 14 (App Router)
- **Biblioteca**: React 18
- **Linguagem**: TypeScript
- **Estilização**: Tailwind CSS
- **Gerenciamento de Estado**: React Query
- **HTTP Client**: Fetch API

## 📚 Documentação

- [docs/README-DOCKER.md](docs/README-DOCKER.md) - Guia de inicialização Docker
- [docs/INFRASTRUCTURE.md](docs/INFRASTRUCTURE.md) - Detalhes da infraestrutura
- [docs/MIGRATION.md](docs/MIGRATION.md) - Migração de dados e seed
- [docs/MONGODB-ISOLATION.md](docs/MONGODB-ISOLATION.md) - Isolamento de dados por evento
- [docs/DOCKER-SETUP.md](docs/DOCKER-SETUP.md) - Configuração Docker
- [docs/TESTES.md](docs/TESTES.md) - Guia de testes
- [docs/PROJECT-ORGANIZATION.md](docs/PROJECT-ORGANIZATION.md) - Organização do projeto
- [Frontend README](web-app/README.md) - Detalhes do frontend

## 🔧 Comandos Úteis

### Docker
```bash
make up              # Iniciar serviços
make down            # Parar serviços
make logs            # Ver logs
make health          # Verificar saúde
make clean           # Limpar tudo
make rebuild         # Rebuild completo
```

### Scripts
```bash
./scripts/check-prerequisites.sh   # Verificar pré-requisitos
./scripts/test-e2e.sh              # Testes E2E
./scripts/reset-fake-data.sh       # Resetar dados (MongoDB)
```

### Backend
```bash
./gradlew build    # Build completo
./gradlew test     # Testes
./gradlew check    # Check (testes + lint)
```

### Frontend
```bash
npm run dev        # Desenvolvimento
npm run build      # Build produção
npm run start      # Start produção
```

## 🎯 Funcionalidades

### Core
- ✅ **Autenticação JWT com RBAC**: Login, registro e controle de acesso
- ✅ **Listagem de Eventos**: Catálogo completo com filtros
- ✅ **Compra de Ingressos**: Fluxo completo de compra
- ✅ **Processamento de Pagamentos**: Assíncrono com RabbitMQ
- ✅ **Gestão de Ingressos**: Reserva, confirmação e cancelamento

### Infraestrutura
- ✅ **Cache com Redis**: Otimização de consultas frequentes
- ✅ **Mensageria com RabbitMQ**: Processamento assíncrono
- ✅ **MongoDB**: Armazenamento principal
- ✅ **Health Checks**: Monitoramento de todos os serviços
- ✅ **Logs com Correlation ID**: Rastreabilidade de requisições
- ✅ **Prometheus**: Métricas e monitoramento

### Dados
- ✅ **Migration Automática**: Seed de dados fake (10 eventos, 1000 tickets)
- ✅ **Isolamento por Evento**: Estrutura multi-tenant por evento
- ✅ **Reset Manual**: Script para recriar dados via MongoDB

## 🔐 Credenciais Padrão

### MongoDB
- Host: localhost:27017
- Usuário: mongo
- Senha: mongo123

### RabbitMQ Management
- URL: http://localhost:15672
- Usuário: guest
- Senha: guest

## 📝 Estrutura do Projeto

```
.
├── README.md                    # Único arquivo .md na raiz
├── docs/                        # Documentação completa
│   ├── README-DOCKER.md         # Guia de inicialização Docker
│   ├── INFRASTRUCTURE.md        # Detalhes da infraestrutura  
│   ├── MIGRATION.md             # Migração de dados e seed
│   ├── MONGODB-ISOLATION.md     # Isolamento de dados por evento
│   ├── DOCKER-SETUP.md          # Configuração Docker
│   ├── TESTES.md                # Guia de testes
│   ├── PROJECT-ORGANIZATION.md  # Organização do projeto
│   └── CHANGELOG_EMAIL_FIELD.md # Histórico de mudanças
├── scripts/                     # Scripts utilitários
│   ├── README.md                # Documentação dos scripts
│   ├── check-prerequisites.sh   # Verificar pré-requisitos
│   ├── test-e2e.sh              # Testes end-to-end
│   └── reset-fake-data.sh       # Resetar dados fake
├── ticket-app/                  # Backend principal (Spring Boot + Kotlin)
│   ├── src/main/kotlin/         # Código fonte
│   ├── src/test/kotlin/         # Testes
│   └── build.gradle.kts
├── payment-processor/           # Processador de pagamentos
│   ├── src/main/kotlin/
│   └── build.gradle.kts
├── web-app/                     # Frontend (Next.js + React)
│   ├── src/
│   ├── public/
│   └── package.json
├── docker-compose.yml           # Orquestração Docker
├── Dockerfile                   # Imagem base
├── Makefile                     # Comandos úteis
└── .gitignore                   # Git ignore configurado
```

## 🐛 Troubleshooting

### Port already in use
```bash
# Verificar porta
lsof -i :8080

# Alterar porta no docker-compose.yml
```

### Docker issues
```bash
# Verificar pré-requisitos
./scripts/check-prerequisites.sh

# Limpar e reconstruir
make clean
make rebuild
```

### Application errors
```bash
# Ver logs
docker-compose logs ticket-app

# Reiniciar serviço
docker-compose restart ticket-app
```

## 📊 Monitoramento

### Health Checks
- **Ticket App**: http://localhost:8080/actuator/health
- **Payment**: http://localhost:8081/actuator/health
- **Frontend**: http://localhost:3000

### Métricas (Prometheus)
- **Ticket App**: http://localhost:8080/actuator/prometheus
- **Payment**: http://localhost:8081/actuator/prometheus

## 🔒 Segurança

⚠️ **Produção**: Altere todas as credenciais no `.env` antes de fazer deploy!

```bash
# .env
JWT_SECRET=sua-chave-forte-aqui
MONGODB_PASSWORD=senha-forte
RABBITMQ_PASSWORD=senha-forte
```

## 📝 Licença

Proprietário - Todos os direitos reservados.
