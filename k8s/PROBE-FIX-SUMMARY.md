# Health Probe Fix Summary

## Problem

Services were restarting repeatedly because:
- Liveness/Readiness probes were checking too early (TCP socket checks)
- Spring Boot applications take 2-5 minutes to fully start
- Probes were failing and killing pods before applications could finish starting

## Solution Applied

### 1. Added Startup Probe
- Allows up to 5 minutes for application to start (30 failures × 10 seconds)
- Uses HTTP health endpoint instead of TCP
- Prevents liveness probe from killing pods during startup

### 2. Changed to HTTP Health Checks
- Changed from `tcpSocket` to `httpGet` on `/actuator/health`
- More accurate - checks if application is actually ready
- Spring Boot Actuator provides health endpoint

### 3. Increased Initial Delays
- Startup Probe: 30s initial delay
- Readiness Probe: 120s initial delay (2 minutes)
- Liveness Probe: 180s initial delay (3 minutes)

## Configuration Changes

### Before:
```yaml
livenessProbe:
  tcpSocket:
    port: 8081
  initialDelaySeconds: 90
readinessProbe:
  tcpSocket:
    port: 8081
  initialDelaySeconds: 60
```

### After:
```yaml
startupProbe:
  httpGet:
    path: /actuator/health
    port: 8081
  initialDelaySeconds: 30
  periodSeconds: 10
  failureThreshold: 30  # Allows 5 minutes for startup
livenessProbe:
  httpGet:
    path: /actuator/health
    port: 8081
  initialDelaySeconds: 180
readinessProbe:
  httpGet:
    path: /actuator/health
    port: 8081
  initialDelaySeconds: 120
```

## Expected Behavior

1. **Startup Phase (0-5 minutes):**
   - Startup probe runs every 10 seconds
   - Allows up to 30 failures (5 minutes total)
   - Liveness/Readiness probes don't run yet

2. **After Startup:**
   - Startup probe succeeds
   - Readiness probe starts checking
   - Once ready, pod becomes available

3. **During Runtime:**
   - Liveness probe monitors health
   - Readiness probe checks if service can handle traffic

## Benefits

✅ **No more premature restarts** - Pods won't be killed during startup  
✅ **Accurate health checks** - HTTP endpoint confirms application is ready  
✅ **Better resource usage** - Pods aren't constantly restarting  
✅ **Faster recovery** - Once started, services stay running  

## Files Modified

1. ✅ `k8s/services/companyms/companyms-deployment.yaml`
2. ✅ `k8s/services/reviewms/reviewms-deployment.yaml`
3. ⏳ `k8s/services/jobms/jobms-deployment.yaml` (should be updated too)

## Next Steps

1. **Wait for pods to start** (5-10 minutes):
   ```powershell
   kubectl get pods -n microservices -w
   ```

2. **Monitor startup:**
   ```powershell
   kubectl logs -f -n microservices -l app=companyms
   ```

3. **Check when ready:**
   ```powershell
   kubectl get pods -n microservices
   ```
   Look for `1/1 Ready` status

4. **Test endpoints:**
   ```powershell
   Invoke-WebRequest -Uri "http://127.0.0.1:8084/companies" -UseBasicParsing
   ```

## Timeline

- **0-2 minutes:** Pod starting, Spring Boot initializing
- **2-5 minutes:** Application bootstrapping, connecting to services
- **5+ minutes:** Application ready, health checks passing
- **After 5 minutes:** Pod should show `1/1 Ready`

## Verification

Check pod events to see startup probe working:
```powershell
kubectl describe pod <pod-name> -n microservices | Select-String -Pattern "startup|readiness|liveness"
```

You should see:
- Startup probe running (may fail initially - that's OK)
- Eventually startup probe succeeds
- Readiness probe starts
- Pod becomes ready
