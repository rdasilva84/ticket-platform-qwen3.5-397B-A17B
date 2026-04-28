# Migration de Dados Fake

## Visão Geral

Esta migration popula automaticamente o banco de dados com **eventos fictícios** para testes locais quando a aplicação é iniciada com o profile `docker`.

## Dados Inseridos

A migration cria **10 eventos** de categorias variadas:

| # | Evento | Categoria | Capacidade | Preço |
|---|--------|-----------|------------|-------|
| 1 | Rock in Rio 2026 | SHOW | 100.000 | R$ 450 |
| 2 | Lollapalooza Brasil 2026 | SHOW | 85.000 | R$ 380 |
| 3 | Flamengo vs Palmeiras | ESPORTE | 70.000 | R$ 150 |
| 4 | Stand-up Comedy: João Silva | TEATRO | 500 | R$ 120 |
| 5 | Museu do Amanhã - Exposição | CULTURA | 1.000 | R$ 40 |
| 6 | Coldplay - Music of the Spheres Tour | SHOW | 45.000 | R$ 500 |
| 7 | Carnaval de Salvador 2027 | FESTIVAL | 500.000 | R$ 25 |
| 8 | NBA Global Games: Lakers vs Bulls | ESPORTE | 18.000 | R$ 350 |
| 9 | Ópera: O Fantasma da Ópera | TEATRO | 1.500 | R$ 280 |
| 10 | Festival de Inverno de Bonito | FESTIVAL | 30.000 | R$ 200 |

## Como Funciona

1. **Automático no Docker**: Ao subir o container com `docker-compose up`, a migration é executada automaticamente
2. **Verifica existência**: A migration só roda se não houver eventos no banco
3. **Profile docker**: A migration só executa no profile `docker`

## Configuração

### Habilitar/Desabilitar a Migration

No `docker-compose.yml`, adicione a variável de ambiente:

```yaml
environment:
  - FAKE_DATA_ENABLED=true # true para habilitar, false para desabilitar
```

### Recriar Dados

Para recriar os dados do zero manualmente:

```bash
# Remover eventos existentes
docker exec ticket-mongodb mongosh --username mongo --password mongo123 --authenticationDatabase admin --eval "use ticket-platform; db.events.drop();"

# Reiniciar o container para recriar dados
docker-compose restart ticket-app
```

## Estrutura dos Dados

Cada evento segue este schema:

```json
{
  "_id": "uuid",
  "eventId": "evt-001",
  "name": "Rock in Rio 2026",
  "description": "O maior festival de música do mundo",
  "category": "SHOW",
  "eventDate": "2026-09-15",
  "venue": "Cidade do Rock - Rio de Janeiro",
  "capacity": 100000,
  "price": 450.00,
  "ticketsSold": 0,
  "availableTickets": 100000,
  "status": "ACTIVE",
  "createdAt": "2026-04-28T00:00:00Z",
  "updatedAt": "2026-04-28T00:00:00Z",
  "organizerId": "org-001",
  "organizerName": "Fake Events Organization"
}
```

## Logs

Durante a inicialização, você verá logs como:

```
🌱 Executando migration de dados fake...
📅 Inserindo eventos fake...
✅ Evento inserido: Rock in Rio 2026 (evt-001)
✅ Evento inserido: Lollapalooza Brasil 2026 (evt-002)
...
📊 Total de eventos inseridos: 10
✅ Migration de dados fake concluída com sucesso!
```

## Troubleshooting

### Migration não roda

Verifique se:
1. Profile `docker` está ativo: `SPRING_PROFILES_ACTIVE=docker`
2. Variável `FAKE_DATA_ENABLED=true` está definida
3. MongoDB está acessível

### Dados duplicados

A migration verifica se já existem eventos antes de inserir. Se houver duplicação, limpe manualmente:

```bash
docker exec ticket-mongodb mongosh --username mongo --password mongo123 --authenticationDatabase admin --eval "use ticket-platform; db.events.drop();"
docker-compose restart ticket-app
```

### Erro de conexão MongoDB

Verifique a variável `MONGODB_URI` no `docker-compose.yml`:

```yaml
environment:
  - MONGODB_URI=mongodb://mongo:mongo123@mongodb-ticket-app:27017/ticket-platform?authSource=admin
```

## Próximos Passos (Opcional)

- [ ] Adicionar mais eventos de diferentes categorias
- [ ] Criar usuários fake para testes
- [ ] Adicionar compras/ingressos fake
