# Testes End-to-End - Ticket Platform

## Visão Geral

Este projeto possui um script de teste E2E completo que valida todos os componentes da plataforma.

## Executar Testes

### Teste Rápido (padrão)
```bash
./test-e2e.sh
```

### O script testa:

1. **Infraestrutura**
   - MongoDB (Ticket e Payment)
   - Redis
   - RabbitMQ

2. **Health Checks**
   - Ticket App API
   - Payment App API

3. **Autenticação**
   - Registro sem email (deve retornar 400)
   - Registro sem password (deve retornar 400)
   - Registro válido (deve retornar 200 + JWT)
   - Login com senha errada (deve retornar 401)
   - Login com usuário inexistente (deve retornar 401)

4. **API de Ingressos**
   - Criar ingresso com JWT
   - Listar ingressos
   - Acesso sem autenticação (deve retornar 403)

5. **Mensageria**
   - Filas RabbitMQ
   - Consumidores ativos

6. **Docker**
   - Status dos containers

## Saída do Teste

O script usa cores para facilitar a visualização:
- ✅ **Verde**: Teste aprovado
- ❌ **Vermelho**: Teste falhou
- ℹ️  **Amarelo**: Informação adicional

## Exemplo de Saída

```
==========================================
🧪 TESTE END-TO-END - TICKET PLATFORM
==========================================

1. INFRAESTRUTURA
----------------------------------------
✅ MongoDB Ticket
✅ MongoDB Payment
✅ Redis
✅ RabbitMQ

2. HEALTH CHECKS
----------------------------------------
✅ Ticket App Health
✅ Payment App Health

...

==========================================
📊 RESUMO: 15 aprovados, 0 falhados
==========================================
🎉 TODOS OS TESTES PASSARAM!
==========================================
```

## Troubleshooting

### Payment App Health falhando
É normal o health check do Payment App falhar se o serviço ainda estiver inicializando. Aguarde alguns segundos e tente novamente.

### Erro de conexão com MongoDB
Verifique se os containers estão rodando:
```bash
docker-compose ps
```

### Erro de autenticação
Os testes de API requerem um token JWT válido. O script automaticamente registra um usuário e obtém um token.

## Validação Manual

### Testar Registro
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456","email":"test@test.com"}'
```

### Testar Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'
```

### Testar API com JWT
```bash
JWT="eyJhbGci..."  # Token obtido no login
curl -X GET http://localhost:8080/api/tickets \
  -H "Authorization: Bearer ${JWT}"
```
