#!/bin/bash
# =============================================================================
# Script de Teste End-to-End - Ticket Platform
# =============================================================================

TICKET_APP="http://localhost:8080"
PAYMENT_APP="http://localhost:8081"
PASS=0
FAIL=0

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo_success() { echo -e "${GREEN}✅ $1${NC}"; PASS=$((PASS+1)); }
echo_error() { echo -e "${RED}❌ $1${NC}"; FAIL=$((FAIL+1)); }
echo_info() { echo -e "${YELLOW}ℹ️  $1${NC}"; }
echo_header() { echo -e "\n${BLUE}$1${NC}"; echo "----------------------------------------"; }

print_summary() {
    echo -e "\n=========================================="
    echo -e "📊 RESUMO: ${PASS} aprovados, ${FAIL} falhados"
    echo "=========================================="
    if [ $FAIL -eq 0 ]; then
        echo -e "${GREEN}🎉 TODOS OS TESTES PASSARAM!${NC}"
    else
        echo -e "${RED}⚠️  ALGUNS TESTES FALHARAM${NC}"
    fi
}

trap print_summary EXIT

echo "=========================================="
echo "🧪 TESTE END-TO-END - TICKET PLATFORM"
echo "=========================================="

# 1. Infraestrutura
echo_header "1. INFRAESTRUTURA"
docker exec ticket-mongodb mongosh --eval "db.adminCommand('ping')" --quiet 2>/dev/null | grep -q "ok" && echo_success "MongoDB Ticket" || echo_error "MongoDB Ticket"
docker exec payment-mongodb mongosh --eval "db.adminCommand('ping')" --quiet 2>/dev/null | grep -q "ok" && echo_success "MongoDB Payment" || echo_error "MongoDB Payment"
docker exec ticket-redis redis-cli ping 2>/dev/null | grep -q "PONG" && echo_success "Redis" || echo_error "Redis"
docker exec ticket-rabbitmq rabbitmqctl list_queues name 2>/dev/null | grep -q "queue" && echo_success "RabbitMQ" || echo_error "RabbitMQ"

# 2. Health Checks
echo_header "2. HEALTH CHECKS"
# Ticket App Health (deve retornar 200)
TICKET_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" "${TICKET_APP}/actuator/health")
[ "$TICKET_HEALTH" = "200" ] && echo_success "Ticket App Health" || echo_error "Ticket App Health (Status: $TICKET_HEALTH)"

# Payment App Health (deve retornar 200 - UP)
PAYMENT_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" "${PAYMENT_APP}/actuator/health")
[ "$PAYMENT_HEALTH" = "200" ] && echo_success "Payment App Health" || echo_error "Payment App Health (Status: $PAYMENT_HEALTH - Esperado: 200 UP)"

# 3. Autenticação
echo_header "3. AUTENTICAÇÃO"

# Registro sem email (400)
RESPONSE=$(curl -s -X POST "${TICKET_APP}/api/auth/register" -H "Content-Type: application/json" -d '{"username":"test","password":"123"}')
echo "$RESPONSE" | grep -q '"status":400' && echo_success "Registro sem email → 400" || echo_error "Registro sem email"

# Registro sem password (400)
RESPONSE=$(curl -s -X POST "${TICKET_APP}/api/auth/register" -H "Content-Type: application/json" -d '{"username":"test","email":"t@t.com"}')
echo "$RESPONSE" | grep -q '"status":400' && echo_success "Registro sem password → 400" || echo_error "Registro sem password"

# Registro válido
UNIQUE_ID=$(date +%s)
REGISTER_RESPONSE=$(curl -s -X POST "${TICKET_APP}/api/auth/register" -H "Content-Type: application/json" -d "{\"username\":\"e2e_${UNIQUE_ID}\",\"password\":\"e2e123\",\"email\":\"e2e@${UNIQUE_ID}.com\"}")
JWT=$(echo "$REGISTER_RESPONSE" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)
if [ -n "$JWT" ]; then
    echo_success "Registro válido → 200 OK"
    echo_info "Token: ${JWT:0:60}..."
else
    echo_error "Registro válido falhou"
fi

# Login com senha errada (401)
RESPONSE=$(curl -s -X POST "${TICKET_APP}/api/auth/login" -H "Content-Type: application/json" -d '{"username":"test","password":"errada"}')
echo "$RESPONSE" | grep -q '"status":401' && echo_success "Login senha errada → 401" || echo_error "Login senha errada"

# Login com usuário inexistente (401)
RESPONSE=$(curl -s -X POST "${TICKET_APP}/api/auth/login" -H "Content-Type: application/json" -d '{"username":"inexistente","password":"123"}')
echo "$RESPONSE" | grep -q '"status":401' && echo_success "Login usuário inexistente → 401" || echo_error "Login usuário inexistente"

# 4. API de Ingressos
echo_header "4. API DE INGRESSOS"
if [ -n "$JWT" ]; then
    # Criar ingresso
    TICKET_RESPONSE=$(curl -s -X POST "${TICKET_APP}/api/tickets" -H "Content-Type: application/json" -H "Authorization: Bearer ${JWT}" -d "{\"eventId\":\"event-${UNIQUE_ID}\",\"name\":\"Test\",\"price\":100,\"quantity\":1}")
    TICKET_ID=$(echo "$TICKET_RESPONSE" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
    [ -n "$TICKET_ID" ] && echo_success "Criar ingresso → OK (${TICKET_ID})" || echo_error "Criar ingresso"
    
    # Listar ingressos
    TICKETS=$(curl -s "${TICKET_APP}/api/tickets" -H "Authorization: Bearer ${JWT}")
    TICKET_COUNT=$(echo "$TICKETS" | grep -o '"id"' | wc -l)
    echo_success "Listar ingressos → ${TICKET_COUNT} ingresso(s)"
    
    # Acesso sem JWT (403)
    STATUS=$(curl -s -o /dev/null -w "%{http_code}" "${TICKET_APP}/api/tickets")
    [ "$STATUS" = "403" ] && echo_success "Acesso sem JWT → 403" || echo_error "Acesso sem JWT"
fi

# 5. RabbitMQ
echo_header "5. MENSAGERIA"
docker exec ticket-rabbitmq rabbitmqctl list_queues name messages consumers 2>/dev/null | grep -v "Listing" | grep -v "name" || echo "Não foi possível listar filas"

TICKET_CONSUMERS=$(docker logs ticket-app 2>&1 | grep "Started on queue" | wc -l)
PAYMENT_CONSUMERS=$(docker logs payment-processor 2>&1 | grep "Started on queue" | wc -l)
[ "$TICKET_CONSUMERS" -gt 0 ] && echo_success "Ticket App: ${TICKET_CONSUMERS} consumers" || echo_error "Ticket App consumers"
[ "$PAYMENT_CONSUMERS" -gt 0 ] && echo_success "Payment Processor: ${PAYMENT_CONSUMERS} consumers" || echo_error "Payment Processor consumers"

# 6. Docker
echo_header "6. DOCKER"
docker-compose ps 2>&1 | grep -E "ticket|payment|mongo|redis|rabbit" | awk '{printf "  %-30s %s\n", $1, $2}' || echo "Não foi possível listar containers"

echo -e "\n=========================================="
echo "🎉 TESTE E2E CONCLUÍDO!"
echo "=========================================="

exit $FAIL
