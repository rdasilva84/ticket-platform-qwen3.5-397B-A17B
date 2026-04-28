#!/bin/bash

echo "🔍 Verificando pré-requisitos..."
echo ""

ERRORS=0

# Check Docker
if command -v docker &> /dev/null; then
    DOCKER_VERSION=$(docker --version | cut -d' ' -f3 | tr -d ',')
    echo "✓ Docker instalado: $DOCKER_VERSION"
else
    echo "✗ Docker não encontrado"
    ERRORS=$((ERRORS + 1))
fi

# Check Docker Compose
if command -v docker-compose &> /dev/null || docker compose version &> /dev/null; then
    COMPOSE_VERSION=$(docker-compose --version 2>/dev/null | cut -d' ' -f4 | tr -d ',' || docker compose version | cut -d' ' -f4)
    echo "✓ Docker Compose: $COMPOSE_VERSION"
else
    echo "✗ Docker Compose não encontrado"
    ERRORS=$((ERRORS + 1))
fi

# Check Docker running
if docker info &> /dev/null; then
    echo "✓ Docker daemon está rodando"
else
    echo "✗ Docker daemon não está rodando"
    ERRORS=$((ERRORS + 1))
fi

# Check ports
echo ""
echo "Verificando portas..."
PORTS_OK=true

for port in 27017 6379 5672 8080 8081 3000; do
    if lsof -i :$port &> /dev/null; then
        echo "⚠ Porta $port já está em uso"
        PORTS_OK=false
    else
        echo "✓ Porta $port disponível"
    fi
done

echo ""
if [ $ERRORS -eq 0 ] && [ "$PORTS_OK" = true ]; then
    echo "✅ Todos os pré-requisitos estão OK!"
    echo ""
    echo "Próximo passo: execute 'make up' para iniciar os serviços"
    exit 0
else
    echo "❌ Alguns pré-requisitos não foram atendidos"
    echo ""
    if [ $ERRORS -gt 0 ]; then
        echo "Erros críticos encontrados: $ERRORS"
        echo "Instale Docker e Docker Compose antes de continuar"
    fi
    if [ "$PORTS_OK" = false ]; then
        echo "Portas em uso - altere as portas no docker-compose.yml ou pare os serviços conflitantes"
    fi
    exit 1
fi
