# Scripts da Plataforma

## reset-fake-data.sh

Reseta e recria os dados fake no MongoDB.

### Uso

```bash
./scripts/reset-fake-data.sh
```

### O que faz

1. Remove a coleção `events` do MongoDB
2. Reinicia o container `ticket-app`
3. A migration é executada automaticamente e recria os 10 eventos

### Quando usar

- Quando quiser limpar e recriar todos os dados de teste
- Após testes que modificaram muitos dados
- Para garantir que todos os testes começam com os mesmos dados
