# Docker Compose for Microservices

This Docker Compose file orchestrates all microservices in a multi-container setup.

## Architecture

```
┌─────────────┐
│   Gateway   │ (Port 8084)
└──────┬──────┘
       │
       ├──► Service Registry (Eureka) - Port 8761
       │
       ├──► Config Server - Port 8080
       │
       ├──► Company Service - Port 8081
       ├──► Review Service - Port 8083
       └──► Job Service - Port 8082
       │
       └──► PostgreSQL Database - Port 5432
       │
       └──► Zipkin (Tracing) - Port 9411
```

## Services

| Service | Port | Description |
|---------|------|-------------|
| **postgres** | 5432 | PostgreSQL database |
| **service-reg** | 8761 | Eureka Service Registry |
| **config-server** | 8080 | Spring Cloud Config Server |
| **companyms** | 8081 | Company Microservice |
| **reviewms** | 8083 | Review Microservice |
| **jobms** | 8082 | Job Microservice |
| **gateway** | 8084 | API Gateway |
| **zipkin** | 9411 | Distributed Tracing |

## Prerequisites

1. **Docker** and **Docker Compose** installed
2. **Docker Hub** images pulled (or built locally):
   - `eyenine/service-reg`
   - `eyenine/config-server`
   - `eyenine/companyms`
   - `eyenine/reviewms`
   - `eyenine/jobms`
   - `eyenine/gateway`

## Quick Start

### 1. Start All Services

```bash
docker-compose up -d
```

This will:
- Start PostgreSQL database
- Start Eureka Service Registry
- Start Config Server
- Start all microservices
- Start API Gateway
- Start Zipkin for tracing

### 2. Check Service Status

```bash
# View all running containers
docker-compose ps

# View logs
docker-compose logs -f

# View logs for specific service
docker-compose logs -f gateway
```

### 3. Access Services

- **Eureka Dashboard**: http://localhost:8761
- **API Gateway**: http://localhost:8084
- **Company Service**: http://localhost:8081
- **Review Service**: http://localhost:8083
- **Job Service**: http://localhost:8082
- **Config Server**: http://localhost:8080
- **Zipkin**: http://localhost:9411

### 4. Stop All Services

```bash
docker-compose down
```

To remove volumes (database data):

```bash
docker-compose down -v
```

## Database Setup

The PostgreSQL container automatically creates the required databases:
- `company` - for Company Service
- `review` - for Review Service
- `job` - for Job Service

**Database Credentials:**
- Username: `postgres`
- Password: `Eyenineiit2002`
- Host: `postgres` (within Docker network)
- Port: `5432`

## Service Dependencies

Services start in the following order:

1. **PostgreSQL** (must be healthy first)
2. **Service Registry** (Eureka)
3. **Config Server** (depends on Eureka)
4. **Microservices** (Company, Review, Job - depend on PostgreSQL, Eureka, Config Server)
5. **Gateway** (depends on all services)
6. **Zipkin** (independent, can start anytime)

## Health Checks

All services include health checks. You can verify service health:

```bash
# Check health of all services
docker-compose ps

# Check specific service health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
```

## Environment Variables

### Common Environment Variables

- `SPRING_PROFILES_ACTIVE=docker` - Activates docker profile
- `EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE` - Eureka server URL
- `SPRING_CONFIG_IMPORT` - Config server URL
- `SPRING_DATASOURCE_URL` - Database connection URL

### Service-Specific Variables

Each service can be customized via environment variables in `docker-compose.yml`.

## Troubleshooting

### Services Not Starting

1. **Check logs:**
   ```bash
   docker-compose logs [service-name]
   ```

2. **Verify images exist:**
   ```bash
   docker images | grep eyenine
   ```

3. **Check network connectivity:**
   ```bash
   docker network inspect learning-2026_microservices-network
   ```

### Database Connection Issues

1. **Verify PostgreSQL is running:**
   ```bash
   docker-compose ps postgres
   ```

2. **Check database logs:**
   ```bash
   docker-compose logs postgres
   ```

3. **Connect to database:**
   ```bash
   docker exec -it postgres psql -U postgres
   ```

### Eureka Registration Issues

1. **Check Eureka dashboard:** http://localhost:8761
2. **Verify service logs** for registration errors
3. **Check network:** Services must be on the same Docker network

### Port Conflicts

If ports are already in use, modify the port mappings in `docker-compose.yml`:

```yaml
ports:
  - "8081:8081"  # Change first number to available port
```

## Scaling Services

You can scale specific services:

```bash
# Scale company service to 3 instances
docker-compose up -d --scale companyms=3

# Scale job service to 2 instances
docker-compose up -d --scale jobms=2
```

**Note:** When scaling, only one instance can bind to a specific port. Use a load balancer or remove port mappings for scaled services.

## Development Workflow

### 1. Make Code Changes

Edit your service code locally.

### 2. Rebuild and Push Image

```bash
cd [service-directory]
mvn clean package -DskipTests
docker build -t eyenine/[service-name] .
docker push eyenine/[service-name]
```

### 3. Update Running Service

```bash
docker-compose up -d --no-deps --build [service-name]
```

Or pull the latest image:

```bash
docker-compose pull [service-name]
docker-compose up -d [service-name]
```

## Monitoring

### View All Logs

```bash
docker-compose logs -f
```

### View Specific Service Logs

```bash
docker-compose logs -f gateway
docker-compose logs -f jobms
```

### Resource Usage

```bash
docker stats
```

## Clean Up

### Stop and Remove Containers

```bash
docker-compose down
```

### Remove Containers and Volumes

```bash
docker-compose down -v
```

### Remove Everything (Images, Volumes, Networks)

```bash
docker-compose down -v --rmi all
```

## Production Considerations

For production deployment:

1. **Use environment-specific configuration files**
2. **Set up proper secrets management** (don't hardcode passwords)
3. **Configure resource limits** for each service
4. **Set up logging aggregation** (ELK, Splunk, etc.)
5. **Configure monitoring** (Prometheus, Grafana)
6. **Use Docker secrets** for sensitive data
7. **Set up backup strategy** for PostgreSQL
8. **Configure health check intervals** appropriately
9. **Use Docker Swarm or Kubernetes** for orchestration

## Example: Adding a New Service

1. Add service definition to `docker-compose.yml`:

```yaml
new-service:
  image: eyenine/new-service:latest
  container_name: new-service
  ports:
    - "8085:8085"
  environment:
    - SPRING_PROFILES_ACTIVE=docker
    - EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://service-reg:8761/eureka
  networks:
    - microservices-network
  depends_on:
    - service-reg
    - postgres
```

2. Start the new service:

```bash
docker-compose up -d new-service
```

## Useful Commands

```bash
# Start services in background
docker-compose up -d

# Start specific service
docker-compose up -d [service-name]

# View logs
docker-compose logs -f [service-name]

# Restart service
docker-compose restart [service-name]

# Stop service
docker-compose stop [service-name]

# Remove service
docker-compose rm [service-name]

# Execute command in container
docker-compose exec [service-name] sh

# View service status
docker-compose ps

# Pull latest images
docker-compose pull

# Build and start
docker-compose up -d --build
```

## Network Configuration

All services are connected via the `microservices-network` bridge network, allowing them to communicate using service names as hostnames.

Example:
- `http://service-reg:8761` - Access Eureka from any service
- `http://postgres:5432` - Access PostgreSQL from any service
- `http://config-server:8080` - Access Config Server from any service
