# Kubernetes Deployment Configuration for Minikube

This directory contains Kubernetes manifests for deploying the microservices architecture to Minikube.

## Structure

```
k8s/
├── namespace.yaml                    # Namespace definition
├── secrets.yaml                      # Secrets for passwords
├── configmap.yaml                    # ConfigMaps for configuration
├── postgres/
│   ├── postgres-pvc.yaml            # PersistentVolumeClaim for PostgreSQL
│   ├── postgres-init-configmap.yaml # Init script for database creation
│   ├── postgres-deployment.yaml     # PostgreSQL deployment
│   └── postgres-service.yaml        # PostgreSQL service
└── services/
    ├── service-reg/                 # Eureka Service Registry
    ├── config-server/               # Spring Cloud Config Server
    ├── rabbitmq/                    # RabbitMQ Message Broker
    ├── companyms/                   # Company Microservice
    ├── reviewms/                    # Review Microservice
    ├── jobms/                       # Job Microservice
    ├── gateway/                     # API Gateway
    └── zipkin/                      # Distributed Tracing
```

## Deployment Order

Services should be deployed in the following order to ensure dependencies are met:

1. **Namespace and Configuration**
   ```bash
   kubectl apply -f namespace.yaml
   kubectl apply -f secrets.yaml
   kubectl apply -f configmap.yaml
   ```

2. **Infrastructure Services**
   ```bash
   kubectl apply -f postgres/postgres-pvc.yaml
   kubectl apply -f postgres/postgres-init-configmap.yaml
   kubectl apply -f postgres/postgres-deployment.yaml
   kubectl apply -f postgres/postgres-service.yaml
   ```

3. **Core Services**
   ```bash
   kubectl apply -f services/service-reg/
   kubectl apply -f services/config-server/
   kubectl apply -f services/rabbitmq/
   ```

4. **Microservices**
   ```bash
   kubectl apply -f services/companyms/
   kubectl apply -f services/reviewms/
   kubectl apply -f services/jobms/
   ```

5. **Gateway and Observability**
   ```bash
   kubectl apply -f services/gateway/
   kubectl apply -f services/zipkin/
   ```

## Quick Deploy Script

You can deploy everything at once (Kubernetes will handle dependencies via init containers):

```bash
kubectl apply -f namespace.yaml
kubectl apply -f secrets.yaml
kubectl apply -f configmap.yaml
kubectl apply -f postgres/
kubectl apply -f services/
```

## Accessing Services

After deployment, services are accessible via NodePort:

- **Eureka Dashboard**: `http://<minikube-ip>:30761`
- **Config Server**: `http://<minikube-ip>:30080`
- **RabbitMQ Management**: `http://<minikube-ip>:31672` (admin/admin)
- **API Gateway**: `http://<minikube-ip>:30084`
- **Zipkin**: `http://<minikube-ip>:30411`

To get Minikube IP:
```bash
minikube ip
```

## Port Mapping

| Service | Internal Port | NodePort | Description |
|---------|--------------|----------|-------------|
| postgres | 5432 | - | PostgreSQL Database |
| service-reg | 8761 | 30761 | Eureka Service Registry |
| config-server | 8080 | 30080 | Config Server |
| rabbitmq | 5672 | 30672 | AMQP Port |
| rabbitmq | 15672 | 31672 | Management UI |
| companyms | 8081 | - | Company Microservice |
| reviewms | 8083 | - | Review Microservice |
| jobms | 8082 | - | Job Microservice |
| gateway | 8084 | 30084 | API Gateway |
| zipkin | 9411 | 30411 | Distributed Tracing |

## Health Checks

All deployments include:
- **Liveness Probes**: Restart containers if they become unresponsive
- **Readiness Probes**: Only route traffic when service is ready
- **Init Containers**: Wait for dependencies before starting

## Persistent Storage

PostgreSQL uses a PersistentVolumeClaim (5Gi) to persist data across pod restarts.

## Notes for Minikube

1. **Enable Ingress** (optional):
   ```bash
   minikube addons enable ingress
   ```

2. **Enable Storage Provisioner**:
   ```bash
   minikube addons enable storage-provisioner
   ```

3. **Check Pod Status**:
   ```bash
   kubectl get pods -n microservices
   ```

4. **View Logs**:
   ```bash
   kubectl logs -f <pod-name> -n microservices
   ```

5. **Delete Everything**:
   ```bash
   kubectl delete namespace microservices
   ```

## Troubleshooting

- If pods are stuck in `Init:0/1`, check init container logs:
  ```bash
  kubectl describe pod <pod-name> -n microservices
  ```

- If services can't connect, verify service names match exactly (case-sensitive)

- For persistent volume issues, ensure storage provisioner is enabled in Minikube
