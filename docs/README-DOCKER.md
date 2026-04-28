# 🚀 Guia de Inicialização Rápida - Docker

## Passo 1: Verificar Pré-requisitos

```bash
# Executar verificação
./check-prerequisites.sh

# Ou manualmente:
docker --version           # Deve ser >= 20.10
docker-compose --version   # Deve ser >= 2.0
```

## Passo 2: Configurar Ambiente (Opcional)

```bash
# Copiar .env de exemplo (já existe por padrão)
cp .env.example .env  # Se quiser personalizar

# Editar .env com suas configurações
nano .env
```

## Passo 3: Iniciar Serviços

```bash
# Método 1: Usando Makefile (recomendado)
make up

# Método 2: Usando docker-compose diretamente
docker-compose up -d --build

# Método 3: Com logs em tempo real
docker-compose up --build
```

## Passo 4: Verificar Status

```bash
# Verificar se todos os serviços estão rodando
docker-compose ps

# Verificar saúde dos serviços
make health

# Ver logs em tempo real
docker-compose logs -f
```

## Passo 5: Acessar Aplicações

### Frontend
- **URL**: http://localhost:3000
- **Descrição**: Interface do usuário

### Ticket App API
- **URL**: http://localhost:8080
- **Swagger**: http://localhost:8080/swagger-ui.html
- **Health**: http://localhost:8080/actuator/health

### Payment Processor API
- **URL**: http://localhost:8081
- **Health**: http://localhost:8081/actuator/health

### MongoDB
- **Host**: localhost:27017
- **Usuário**: mongo
- **Senha**: mongo123

### Redis
- **Host**: localhost:6379
- **Senha**: (vazio)

### RabbitMQ Management
- **URL**: http://localhost:15672
- **Usuário**: guest
- **Senha**: guest

## Comandos Comuns

```bash
# Parar serviços
make down

# Reiniciar serviços
make restart

# Reconstruir e reiniciar
make rebuild

# Ver logs
make logs

# Limpar tudo (incluindo volumes)
make clean

# Acessar terminal do container
make shell-app
make shell-db
make shell-redis
make shell-rabbit
```

## Troubleshooting

### Erro: Porta já em uso
```bash
# Ver o que está usando a porta
lsof -i :8080

# Parar o processo ou alterar porta no docker-compose.yml
```

### Erro: Docker não está rodando
```bash
# macOS
# Iniciar Docker Desktop

# Linux
sudo systemctl start docker
```

### Erro: Permissão negada
```bash
# Linux - adicionar usuário ao grupo docker
sudo usermod -aG docker $USER
newgrp docker
```

### Erro: Saúde do serviço
```bash
# Ver logs específicos
docker-compose logs ticket-app
docker-compose logs mongodb

# Reiniciar serviço específico
docker-compose restart ticket-app

# Reconstruir serviço
docker-compose up -d --build ticket-app
```

## Próximos Passos

1. **Testar API**: Acesse http://localhost:8080/swagger-ui.html
2. **Testar Frontend**: Acesse http://localhost:3000
3. **Ver logs**: `docker-compose logs -f`
4. **Consultar docs**: `cat INFRASTRUCTURE.md`

## Comandos Make

```bash
make              # Mostrar ajuda
make build        # Construir imagens
make up           # Iniciar serviços
make down         # Parar serviços
make restart      # Reiniciar serviços
make logs         # Ver logs
make clean        # Limpar tudo
make rebuild      # Reconstruir e reiniciar
make health       # Verificar saúde
make shell-app    # Acessar ticket-app
make shell-db     # Acessar MongoDB
make shell-redis  # Acessar Redis
make shell-rabbit # Acessar RabbitMQ
make backup       # Backup MongoDB
make restore      # Restore MongoDB
```

## Segurança

⚠️ **IMPORTANTE**: Antes de ir para produção:

1. Altere todas as senhas no `.env`
2. Use uma chave JWT secreta forte
3. Remova portas expostas (use redes internas)
4. Configure HTTPS/SSL
5. Use Docker secrets ou Kubernetes secrets

## Suporte

- Documentação completa: `INFRASTRUCTURE.md`
- Docker Compose docs: https://docs.docker.com/compose/
- Issues: https://github.com/seu-repositorio/issues
