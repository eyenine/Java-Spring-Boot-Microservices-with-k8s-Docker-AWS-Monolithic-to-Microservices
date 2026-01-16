# Docker Build and Push Guide

This guide explains how to build Docker images for all microservices and push them to Docker Hub.

## Prerequisites

1. **Docker Desktop** must be installed and running
2. **Docker Hub account** - You need to be logged in to push images
3. **Java 25** installed (or update JAVA_HOME in scripts)
4. **Maven** (or use Maven wrapper `mvnw.cmd`)

## Services

The following services will be built:

- **service-reg** (Eureka Server) - Port 8761
- **companyms** (Company Service) - Port 8081
- **reviewms** (Review Service) - Port 8083
- **jobms** (Job Service) - Port 8082

## Quick Start

### Option 1: Using PowerShell Script (Recommended for Windows)

```powershell
# Build and push all images
.\build-and-push-docker.ps1 -DockerHubUsername "eyenine"

# Build without running tests
.\build-and-push-docker.ps1 -DockerHubUsername "eyenine" -SkipTests

# Build only (don't push to Docker Hub)
.\build-and-push-docker.ps1 -DockerHubUsername "eyenine" -SkipPush
```

### Option 2: Using Bash Script (Git Bash/WSL)

```bash
# Make script executable (first time only)
chmod +x build-and-push-docker.sh

# Build and push all images
./build-and-push-docker.sh eyenine

# Build without running tests
./build-and-push-docker.sh eyenine --skip-tests

# Build only (don't push to Docker Hub)
./build-and-push-docker.sh eyenine --skip-push
```

### Option 3: Manual Build (Individual Services)

#### 1. Build JAR file
```bash
cd service-reg
./mvnw.cmd clean package -DskipTests
cd ..
```

#### 2. Build Docker image
```bash
docker build -t eyenine/service-reg service-reg
```

#### 3. Push to Docker Hub
```bash
docker push eyenine/service-reg
```

Repeat for other services: `companyms`, `reviewms`, `jobms`

## Docker Hub Login

Before pushing, make sure you're logged in to Docker Hub:

```bash
docker login
```

Enter your Docker Hub username and password when prompted.

## Image Names

Images will be tagged as:
- `eyenine/service-reg`
- `eyenine/companyms`
- `eyenine/reviewms`
- `eyenine/jobms`

Replace `eyenine` with your Docker Hub username.

## Troubleshooting

### Java Version Issues

If you encounter Java version errors, ensure JAVA_HOME is set correctly:

**PowerShell:**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
```

**Git Bash:**
```bash
export JAVA_HOME="/c/Program Files/Java/jdk-25"
```

### Docker Not Running

Make sure Docker Desktop is running:
```bash
docker ps
```

### Authentication Errors

If push fails, login again:
```bash
docker login
```

### Build Failures

If a service fails to build:
1. Check the service's `pom.xml` for correct Java version
2. Ensure the JAR file exists in `target/` directory
3. Check Dockerfile paths are correct

## Verifying Images

After building, verify images exist:

```bash
docker images | grep eyenine
```

## Running Images Locally

Test images locally before pushing:

```bash
# Run service-reg
docker run -p 8761:8761 eyenine/service-reg

# Run companyms
docker run -p 8081:8081 eyenine/companyms

# Run reviewms
docker run -p 8083:8083 eyenine/reviewms

# Run jobms
docker run -p 8082:8082 eyenine/jobms
```

## Next Steps

After pushing to Docker Hub, you can:
1. Use these images in `docker-compose.yml`
2. Deploy to cloud platforms (AWS ECS, Azure Container Instances, etc.)
3. Use in Kubernetes deployments
