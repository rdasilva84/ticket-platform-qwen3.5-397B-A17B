#!/bin/bash
# Script para resetar e recriar dados fake no MongoDB

echo "🔄 Resetando dados fake..."

# Remover coleção de eventos
echo "🗑️  Removendo eventos existentes..."
docker exec ticket-mongodb mongosh --username mongo --password mongo123 --authenticationDatabase admin --eval "use ticket-platform; db.events.drop();"

# Reiniciar o ticket-app para rodar a migration
echo "🔄 Reiniciando ticket-app..."
docker-compose restart ticket-app

echo "✅ Dados resetados com sucesso!"
echo "ℹ️  Aguarde o ticket-app completar a inicialização..."
