.PHONY: help build up down logs clean rebuild restart shell-db shell-app shell-redis shell-rabbit health backup restore

# Default target
help:
	@echo "Ticket Platform - Docker Commands"
	@echo ""
	@echo "Usage:"
	@echo "  make build          - Build all services"
	@echo "  make up             - Start all services"
	@echo "  make down           - Stop all services"
	@echo "  make restart        - Restart all services"
	@echo "  make logs           - View logs (follow mode)"
	@echo "  make clean          - Remove containers and volumes"
	@echo "  make rebuild        - Rebuild and restart"
	@echo "  make health         - Check health of all services"
	@echo ""
	@echo "Shells:"
	@echo "  make shell-app      - Access ticket-app container"
	@echo "  make shell-db       - Access MongoDB container"
	@echo "  make shell-redis    - Access Redis container"
	@echo "  make shell-rabbit   - Access RabbitMQ container"
	@echo ""
	@echo "Backup:"
	@echo "  make backup         - Backup MongoDB"
	@echo "  make restore        - Restore MongoDB"

# Build
build:
	docker-compose build

# Up
up:
	docker-compose up -d

# Down
down:
	docker-compose down

# Restart
restart:
	docker-compose restart

# Logs
logs:
	docker-compose logs -f

# Clean (remove volumes)
clean:
	docker-compose down -v
	rm -rf .gradle build

# Rebuild
rebuild:
	docker-compose build --no-cache
	docker-compose up -d

# Health check
health:
	@echo "Checking services health..."
	@echo "MongoDB: "
	@docker-compose ps mongodb | grep -q "healthy" && echo "  ✓ Healthy" || echo "  ✗ Unhealthy"
	@echo "Redis: "
	@docker-compose ps redis | grep -q "healthy" && echo "  ✓ Healthy" || echo "  ✗ Unhealthy"
	@echo "RabbitMQ: "
	@docker-compose ps rabbitmq | grep -q "healthy" && echo "  ✓ Healthy" || echo "  ✗ Unhealthy"
	@echo "Ticket App: "
	@curl -s http://localhost:8080/actuator/health | grep -q "UP" && echo "  ✓ Healthy" || echo "  ✗ Unhealthy"
	@echo "Payment Processor: "
	@curl -s http://localhost:8081/actuator/health | grep -q "UP" && echo "  ✓ Healthy" || echo "  ✗ Unhealthy"
	@echo "Frontend: "
	@curl -s -o /dev/null -w "%{http_code}" http://localhost:3000 | grep -q "200" && echo "  ✓ Healthy" || echo "  ✗ Unhealthy"

# Shell access
shell-app:
	docker-compose exec ticket-app sh

shell-db:
	docker-compose exec mongodb mongosh -u mongo -p mongo123

shell-redis:
	docker-compose exec redis redis-cli

shell-rabbit:
	docker-compose exec rabbitmq rabbitmq-diagnostics

# Backup MongoDB
backup:
	docker-compose exec mongodb mongodump --out=/backup --archive=/backup/mongodb-backup.gz

# Restore MongoDB
restore:
	docker-compose exec mongodb mongorestore --archive=/backup/mongodb-backup.gz

# Rebuild specific service
rebuild-app:
	docker-compose up -d --build ticket-app

rebuild-payment:
	docker-compose up -d --build payment-processor

rebuild-frontend:
	docker-compose up -d --build frontend

# View specific logs
logs-app:
	docker-compose logs -f ticket-app

logs-payment:
	docker-compose logs -f payment-processor

logs-frontend:
	docker-compose logs -f frontend

logs-db:
	docker-compose logs -f mongodb
