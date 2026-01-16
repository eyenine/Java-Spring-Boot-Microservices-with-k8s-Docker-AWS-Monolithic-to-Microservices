# Quick Start Guide - Docker Compose

## 🚀 Start All Services

```bash
# Start all services in detached mode
docker-compose up -d

# View logs
docker-compose logs -f

# Check service status
docker-compose ps
```

## 📍 Access Services

Once all services are running, access them at:

- **Eureka Dashboard**: http://localhost:8761
- **API Gateway**: http://localhost:8084
- **Company Service**: http://localhost:8081
- **Review Service**: http://localhost:8083
- **Job Service**: http://localhost:8082
- **Config Server**: http://localhost:8080
- **Zipkin Tracing**: http://localhost:9411

## 🛑 Stop Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (deletes database data)
docker-compose down -v
```

## 🔍 Useful Commands

```bash
# View logs for specific service
docker-compose logs -f gateway

# Restart a service
docker-compose restart jobms

# Check service health
curl http://localhost:8081/actuator/health

# View all running containers
docker-compose ps
```

## ⚠️ Troubleshooting

### Services won't start

1. Check if images exist:
   ```bash
   docker images | grep eyenine
   ```

2. Pull images if missing:
   ```bash
   docker-compose pull
   ```

3. Check logs:
   ```bash
   docker-compose logs [service-name]
   ```

### Database connection issues

1. Verify PostgreSQL is running:
   ```bash
   docker-compose ps postgres
   ```

2. Check database logs:
   ```bash
   docker-compose logs postgres
   ```

### Port already in use

Modify port mappings in `docker-compose.yml`:
```yaml
ports:
  - "8081:8081"  # Change first number
```

## 📚 Full Documentation

See [README-DOCKER-COMPOSE.md](README-DOCKER-COMPOSE.md) for complete documentation.
