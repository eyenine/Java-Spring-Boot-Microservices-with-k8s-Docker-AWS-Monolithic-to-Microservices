# How to Fix Backend Services

## Problem Identified

The backend microservices (companyms, reviewms, jobms) were failing with:
```
UnknownHostException: postgres
```

**Root Cause:** Services couldn't resolve the `postgres` hostname using Kubernetes DNS.

## Solution Applied

### 1. Updated Database Connection URLs

Changed from short service names to full FQDN (Fully Qualified Domain Names):

**Before:**
```yaml
SPRING_DATASOURCE_URL: "jdbc:postgresql://postgres:5432/company"
```

**After:**
```yaml
SPRING_DATASOURCE_URL: "jdbc:postgresql://postgres.microservices.svc.cluster.local:5432/company"
```

### 2. Updated ConfigMap Service URLs

Updated all service references in `configmap.yaml`:

**Before:**
```yaml
EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE: "http://service-reg:8761/eureka"
SPRING_CONFIG_IMPORT: "optional:configserver:http://config-server:8080"
MANAGEMENT_TRACING_EXPORT_ZIPKIN_ENDPOINT: "http://zipkin:9411/api/v2/spans"
SPRING_RABBITMQ_HOST: "rabbitmq"
```

**After:**
```yaml
EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE: "http://service-reg.microservices.svc.cluster.local:8761/eureka"
SPRING_CONFIG_IMPORT: "optional:configserver:http://config-server.microservices.svc.cluster.local:8080"
MANAGEMENT_TRACING_EXPORT_ZIPKIN_ENDPOINT: "http://zipkin.microservices.svc.cluster.local:9411/api/v2/spans"
SPRING_RABBITMQ_HOST: "rabbitmq.microservices.svc.cluster.local"
```

### 3. Updated Job Microservice URLs

Updated internal service URLs in `jobms-deployment.yaml`:

**Before:**
```yaml
JOBMS_URL: "http://jobms:8082"
COMPANIMS_URL: "http://companyms:8081"
REVIEWMS_URL: "http://reviewms:8083"
```

**After:**
```yaml
JOBMS_URL: "http://jobms.microservices.svc.cluster.local:8082"
COMPANIMS_URL: "http://companyms.microservices.svc.cluster.local:8081"
REVIEWMS_URL: "http://reviewms.microservices.svc.cluster.local:8083"
```

## Files Modified

1. `k8s/services/companyms/companyms-deployment.yaml`
2. `k8s/services/reviewms/reviewms-deployment.yaml`
3. `k8s/services/jobms/jobms-deployment.yaml`
4. `k8s/configmap.yaml`

## Steps to Apply Fix

### Option 1: Already Applied (Automatic)

The fixes have been applied automatically. Pods have been restarted.

### Option 2: Manual Application

If you need to apply manually:

```powershell
# 1. Apply updated ConfigMap
kubectl apply -f k8s/configmap.yaml

# 2. Apply updated deployments
kubectl apply -f k8s/services/companyms/companyms-deployment.yaml
kubectl apply -f k8s/services/reviewms/reviewms-deployment.yaml
kubectl apply -f k8s/services/jobms/jobms-deployment.yaml

# 3. Restart pods to pick up changes
kubectl delete pods -n microservices -l app=companyms
kubectl delete pods -n microservices -l app=reviewms
kubectl delete pods -n microservices -l app=jobms
```

## Verify Fix

### 1. Check Pod Status
```powershell
kubectl get pods -n microservices
```

All pods should show `1/1 Ready` status.

### 2. Check Logs
```powershell
# Check for errors
kubectl logs -n microservices -l app=companyms --tail=50
kubectl logs -n microservices -l app=reviewms --tail=50
kubectl logs -n microservices -l app=jobms --tail=50
```

Look for:
- ✅ No `UnknownHostException` errors
- ✅ Database connection successful
- ✅ Application started successfully

### 3. Test API Endpoints
```powershell
# Test Gateway endpoints
Invoke-WebRequest -Uri "http://127.0.0.1:8084/companies" -UseBasicParsing
Invoke-WebRequest -Uri "http://127.0.0.1:8084/jobs" -UseBasicParsing
Invoke-WebRequest -Uri "http://127.0.0.1:8084/reviews?companyId=1" -UseBasicParsing
```

Should return `200 OK` instead of `500 Internal Server Error`.

## Why FQDN Works

Kubernetes DNS resolution:
- **Short name:** `postgres` - Works within same namespace, but may fail during startup
- **FQDN:** `postgres.microservices.svc.cluster.local` - Always works, more reliable

Format: `<service-name>.<namespace>.svc.cluster.local`

## Troubleshooting

### If pods still fail:

1. **Check DNS resolution:**
   ```powershell
   kubectl run -it --rm debug --image=busybox --restart=Never -n microservices -- nslookup postgres.microservices.svc.cluster.local
   ```

2. **Check service exists:**
   ```powershell
   kubectl get service postgres -n microservices
   ```

3. **Check pod network:**
   ```powershell
   kubectl exec -it <pod-name> -n microservices -- ping postgres.microservices.svc.cluster.local
   ```

4. **Check database is accessible:**
   ```powershell
   kubectl exec -it postgres-<pod-id> -n microservices -- psql -U postgres -c "\l"
   ```

### If still having issues:

1. **Increase startup delays:**
   - Increase `initialDelaySeconds` in readiness probes
   - Add startup probes

2. **Check resource limits:**
   ```powershell
   kubectl describe pod <pod-name> -n microservices
   ```

3. **Check events:**
   ```powershell
   kubectl get events -n microservices --sort-by='.lastTimestamp'
   ```

## Expected Results

After fix:
- ✅ All pods in `Running` and `Ready` state
- ✅ No `UnknownHostException` in logs
- ✅ Database connections successful
- ✅ Services registered in Eureka
- ✅ Gateway endpoints return `200 OK`
- ✅ API endpoints work in Postman

## Next Steps

1. Wait for pods to become ready (check with `kubectl get pods`)
2. Verify services in Eureka dashboard: `http://127.0.0.1:8761`
3. Test API endpoints via Gateway: `http://127.0.0.1:8084`
4. Use Postman to test all endpoints
