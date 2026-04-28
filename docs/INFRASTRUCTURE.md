# 🐳 Infraestrutura Docker - Ticket Platform

## Visão Geral

Esta infraestrutura fornece um ambiente completo de desenvolvimento e produção para a plataforma de ingressos, incluindo todos os serviços necessários.

## Serviços Incluídos

| Serviço | Imagem | Porta | Descrição |
|---------|--------|-------|-----------|
| **mongodb** | mongo:7.0 | 27017 | Banco de dados principal |
| **redis** | redis:7.2-alpine | 6379 | Cache e sessões |
| **rabbitmq** | rabbitmq:3.12-management | 5672, 15672 | Mensageria |
| **ticket-app** | Build local | 8080 | Aplicação principal |
| **payment-processor** | Build local | 8081 | Processador de pagamentos |
| **frontend** | Build local | 3000 | Frontend Next.js |

## Pré-requisitos

- Docker 20.10 ou superior
- Docker Compose 2.0 ou superior
- 2GB RAM mínimo (4GB recomendado)
- 5GB de espaço em disco

## 🚀 Inicialização Rápida

### 1. Subir toda a infraestrutura

```bash
# Construir e iniciar todos os serviços
docker-compose up -d --build

# Verificar status
docker-compose ps
```

### 2. Verificar saúde dos serviços

```bash
# Logs em tempo real
docker-compose logs -f

# Verificar saúde individual
docker-compose ps
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:3000
```

### 3. Parar serviços

```bash
# Parar serviços (mantém dados)
docker-compose down

# Parar e remover volumes (remove dados)
docker-compose down -v
```

## 🔧 Comandos Úteis

### Logs

```bash
# Todos os serviços
docker-compose logs -f

# Serviço específico
docker-compose logs -f ticket-app
docker-compose logs -f mongodb
docker-compose logs -f redis
docker-compose logs -f rabbitmq
docker-compose logs -f frontend

# Últimas 100 linhas
docker-compose logs --tail=100 ticket-app
```

### Reiniciar/Reconstruir

```bash
# Reiniciar serviço
docker-compose restart ticket-app

# Reconstruir e reiniciar
docker-compose up -d --build ticket-app

# Forçar reconstrução
docker-compose build --no-cache ticket-app
docker-compose up -d ticket-app
```

### Acessar Containers

```bash
# Terminal interativo
docker-compose exec ticket-app sh
docker-compose exec mongodb mongosh -u mongo -p mongo123
docker-compose exec redis redis-cli
docker-compose exec rabbitmq rabbitmq-diagnostics

# Variáveis de ambiente
docker-compose exec ticket-app env
```

## 🌐 Acessando os Serviços

### Aplicações

| Serviço | URL | Descrição |
|---------|-----|-----------|
| Frontend | http://localhost:3000 | Interface do usuário |
| Ticket App API | http://localhost:8080 | API principal |
| Payment API | http://localhost:8081 | API de pagamentos |
| Swagger UI | http://localhost:8080/swagger-ui.html | Documentação |

### Bancos de Dados e Ferramentas

| Serviço | URL/Porta | Credenciais |
|---------|-----------|-------------|
| MongoDB | localhost:27017 | mongo/mongo123 |
| Redis | localhost:6379 | sem senha |
| RabbitMQ Management | http://localhost:15672 | guest/guest |

## 🔐 Configuração

### Variáveis de Ambiente (.env)

```bash
# JWT
JWT_SECRET=sua-chave-secreta-aqui

# MongoDB
MONGODB_USERNAME=mongo
MONGODB_PASSWORD=mongo123

# Redis
REDIS_PASSWORD=

# RabbitMQ
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest

# Java
JAVA_TOOL_OPTIONS=-Xmx512m -Xms256m
```

### MongoDB

- **Host**: mongodb
- **Porta**: 27017
- **Bancos**: ticket-platform, payment-processor
- **Usuário**: mongo
- **Senha**: mongo123

### Redis

- **Host**: redis
- **Porta**: 6379
- **Senha**: (vazio - acesso local)

### RabbitMQ

- **Host**: rabbitmq
- **Porta AMQP**: 5672
- **Porta Management**: 15672
- **Usuário**: guest
- **Senha**: guest

## 📊 Monitoramento

### Health Checks

Todos os serviços possuem health checks configurados:

```bash
# Verificar saúde
docker-compose ps

# Testar endpoints
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:3000
```

### Métricas

```bash
# Prometheus metrics (se habilitado)
curl http://localhost:8080/actuator/prometheus
curl http://localhost:8081/actuator/prometheus
```

## 💾 Volumes e Persistência

Os dados são persistidos em volumes Docker:

- `ticket-mongodb-data`: Dados do MongoDB
- `ticket-redis-data`: Dados do Redis
- `ticket-rabbitmq-data`: Dados do RabbitMQ
- `ticket-app-logs`: Logs da aplicação
- `payment-processor-logs`: Logs do processador

### Backup MongoDB

```bash
# Backup
docker-compose exec mongodb mongodump --out=/backup

# Restore
docker-compose exec mongodb mongorestore /backup
```

## 🐛 Troubleshooting

### Problemas Comuns

#### 1. Serviço não inicia
```bash
# Ver logs
docker-compose logs ticket-app

# Verificar dependências
docker-compose ps
```

#### 2. Erro de conexão com MongoDB
```bash
# Verificar se MongoDB está saudável
docker-compose ps mongodb

# Testar conexão
docker-compose exec mongodb mongosh -u mongo -p mongo123 --eval "db.runCommand('ping')"
```

#### 3. Porta já em uso
```bash
# Alterar porta no docker-compose.yml
ports:
  - "8081:8080"  # Mude a porta da esquerda
```

#### 4. Memory issues
```bash
# Ajustar JAVA_TOOL_OPTIONS no .env
JAVA_TOOL_OPTIONS=-Xmx256m -Xms128m
```

### Logs de Inicialização

```bash
# Aguardar inicialização completa
docker-compose logs -f | grep "Started"
```

## 🔄 Desenvolvimento

### Hot Reload (Desenvolvimento)

Para desenvolvimento com hot reload, use perfis de desenvolvimento:

```bash
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d
```

### Build sem Cache

```bash
docker-compose build --no-cache ticket-app
docker-compose up -d ticket-app
```

## 📈 Escalabilidade

### Escalar Serviços

```bash
# Escalar ticket-app para 2 instâncias
docker-compose up -d --scale ticket-app=2
```

### Resource Limits (docker-compose.override.yml)

```yaml
services:
  ticket-app:
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 512M
```

## 🔒 Segurança

### Boas Práticas

1. **Produção**: Altere todas as senhas no `.env`
2. **JWT**: Use uma chave secreta forte e única
3. **Redes**: Isolamento de rede configurado
4. **Usuário**: Aplicações rodam como usuário não-root

### Variáveis Sensíveis

Nunca faça commit de:
- `.env` com credenciais reais
- Chaves JWT de produção
- Senhas de banco de dados

## 📝 Próximos Passos

1. **CI/CD**: Configurar build automático de imagens
2. **Monitoramento**: Adicionar Prometheus + Grafana
3. **Logs**: Centralizar com ELK Stack
4. **Produção**: Configurar reverse proxy (nginx/traefik)
5. **Secrets**: Usar Docker Swarm/K8s secrets

## 📚 Links Úteis

- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [MongoDB Docker Guide](https://hub.docker.com/_/mongo)
- [Redis Docker Guide](https://hub.docker.com/_/redis)
- [RabbitMQ Docker Guide](https://hub.docker.com/_/rabbitmq)
