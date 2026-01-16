#!/bin/bash

# Docker Build and Push Script for All Services
# Usage: ./build-and-push-docker.sh <dockerhub-username> [--skip-tests] [--skip-push]

set -e

# Check if Docker Hub username is provided
if [ -z "$1" ]; then
    echo "Error: Docker Hub username is required"
    echo "Usage: ./build-and-push-docker.sh <dockerhub-username> [--skip-tests] [--skip-push]"
    exit 1
fi

DOCKERHUB_USERNAME=$1
SKIP_TESTS=false
SKIP_PUSH=false

# Parse arguments
for arg in "$@"; do
    case $arg in
        --skip-tests)
            SKIP_TESTS=true
            shift
            ;;
        --skip-push)
            SKIP_PUSH=true
            shift
            ;;
    esac
done

# Set JAVA_HOME to Java 25 (adjust path if needed)
export JAVA_HOME="/c/Program Files/Java/jdk-25"

echo "========================================="
echo "Building and Pushing Docker Images"
echo "========================================="
echo ""

# Services configuration
declare -a services=(
    "service-reg:8761"
    "companyms:8081"
    "reviewms:8083"
    "jobms:8082"
)

for service_info in "${services[@]}"; do
    IFS=':' read -r service_name service_port <<< "$service_info"
    image_name="${DOCKERHUB_USERNAME}/${service_name}"
    
    echo "Processing: $service_name"
    echo "----------------------------------------"
    
    # Step 1: Build JAR
    echo "[1/3] Building JAR file..."
    cd "$service_name"
    
    if [ "$SKIP_TESTS" = true ]; then
        ./mvnw.cmd clean package -DskipTests
    else
        ./mvnw.cmd clean package
    fi
    
    if [ $? -ne 0 ]; then
        echo "ERROR: Failed to build $service_name"
        exit 1
    fi
    
    cd ..
    
    # Step 2: Build Docker Image
    echo "[2/3] Building Docker image: $image_name"
    docker build -t "$image_name" "$service_name"
    
    if [ $? -ne 0 ]; then
        echo "ERROR: Failed to build Docker image for $service_name"
        exit 1
    fi
    
    # Step 3: Push to Docker Hub
    if [ "$SKIP_PUSH" = false ]; then
        echo "[3/3] Pushing to Docker Hub: $image_name"
        docker push "$image_name"
        
        if [ $? -ne 0 ]; then
            echo "ERROR: Failed to push Docker image for $service_name"
            exit 1
        fi
    else
        echo "[3/3] Skipping push"
    fi
    
    echo "✓ Completed: $service_name"
    echo ""
done

echo "========================================="
echo "All services built successfully!"
echo "========================================="

if [ "$SKIP_PUSH" = false ]; then
    echo ""
    echo "Images pushed to Docker Hub:"
    for service_info in "${services[@]}"; do
        IFS=':' read -r service_name service_port <<< "$service_info"
        echo "  - ${DOCKERHUB_USERNAME}/${service_name}"
    done
fi
