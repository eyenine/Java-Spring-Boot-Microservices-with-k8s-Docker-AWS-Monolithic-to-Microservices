# How to Access Kubernetes NodePort Services on Minikube (Windows)

## Problem
NodePort services (like `http://192.168.49.2:30084`) are timing out when accessed from Windows host.

## Solutions

### Solution 1: Use `minikube service` Command (Recommended)

The `minikube service` command automatically creates a tunnel to access NodePort services.

#### For Gateway:
```powershell
minikube service gateway -n microservices
```
This will:
- Open the service URL in your default browser
- Create a tunnel automatically
- Show the accessible URL

#### Get URL Only (without opening browser):
```powershell
minikube service gateway -n microservices --url
```

#### For All Services:
```powershell
# Eureka
minikube service service-reg -n microservices

# Config Server
minikube service config-server -n microservices

# Gateway
minikube service gateway -n microservices

# Zipkin
minikube service zipkin -n microservices

# RabbitMQ Management
minikube service rabbitmq -n microservices
```

**Note:** On Windows with Docker driver, this may use a different port mapping. The command will show you the actual accessible URL.

---

### Solution 2: Change to LoadBalancer and Use `minikube tunnel`

This is the most reliable method for Windows.

#### Step 1: Change Service Type to LoadBalancer

Update the service YAML files to use `LoadBalancer` instead of `NodePort`:

**For Gateway:**
```yaml
spec:
  type: LoadBalancer  # Changed from NodePort
  ports:
  - port: 8084
    targetPort: 8084
    protocol: TCP
    name: http
  # Remove nodePort line
```

#### Step 2: Apply Changes
```powershell
kubectl apply -f k8s/services/gateway/gateway-service.yaml
```

#### Step 3: Start Minikube Tunnel
```powershell
minikube tunnel
```
**Important:** Keep this terminal window open! The tunnel runs in the foreground.

#### Step 4: Get External IP
```powershell
kubectl get services -n microservices
```
You'll see an `EXTERNAL-IP` assigned (usually `127.0.0.1` or the minikube IP).

#### Step 5: Access Services
- Gateway: `http://127.0.0.1:8084` or `http://<EXTERNAL-IP>:8084`
- Eureka: `http://127.0.0.1:8761`
- etc.

---

### Solution 3: Use Port-Forwarding (Current Method)

This is what we're currently using. It works but requires separate commands for each service.

```powershell
# Terminal 1
kubectl port-forward -n microservices service/gateway 8084:8084

# Terminal 2
kubectl port-forward -n microservices service/service-reg 8761:8761

# Terminal 3
kubectl port-forward -n microservices service/config-server 8080:8080
```

Then access via `http://localhost:8084`, `http://localhost:8761`, etc.

---

### Solution 4: Fix Direct NodePort Access (Advanced)

If you want to access `http://192.168.49.2:30084` directly:

#### Check Minikube Network:
```powershell
minikube ip
ping 192.168.49.2
```

#### Check Windows Firewall:
```powershell
# Allow inbound connections on NodePort range (30000-32767)
New-NetFirewallRule -DisplayName "Minikube NodePort" -Direction Inbound -LocalPort 30000-32767 -Protocol TCP -Action Allow
```

#### Verify Service is Listening:
```powershell
# From inside minikube
minikube ssh
netstat -tuln | grep 30084
```

---

## Recommended Approach

**For Development/Testing:**
- Use **Solution 1** (`minikube service`) - Simplest and most convenient

**For Production-like Setup:**
- Use **Solution 2** (LoadBalancer + tunnel) - Most reliable, works like cloud LoadBalancer

**For Quick Testing:**
- Use **Solution 3** (Port-forwarding) - Already working, no changes needed

---

## Quick Start Script

Create a PowerShell script to start all services:

```powershell
# start-services.ps1
Write-Host "Starting Minikube Services..." -ForegroundColor Green

Write-Host "`n1. Gateway:" -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "minikube service gateway -n microservices"

Write-Host "2. Eureka:" -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "minikube service service-reg -n microservices"

Write-Host "3. Config Server:" -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "minikube service config-server -n microservices"

Write-Host "4. Zipkin:" -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "minikube service zipkin -n microservices"

Write-Host "`nAll services started!" -ForegroundColor Green
```

---

## Testing NodePort Access

After applying a solution, test with:

```powershell
# Test Gateway
Invoke-WebRequest -Uri "http://localhost:8084/companies" -UseBasicParsing

# Or if using minikube service URL
$gatewayUrl = minikube service gateway -n microservices --url
Invoke-WebRequest -Uri "$gatewayUrl/companies" -UseBasicParsing
```

---

## Troubleshooting

### Issue: `minikube service` doesn't work
- **Solution:** Use `minikube tunnel` with LoadBalancer type

### Issue: Port already in use
- **Solution:** Change the port or stop the conflicting service

### Issue: Connection refused
- **Solution:** Check if pods are running: `kubectl get pods -n microservices`
- Check service endpoints: `kubectl get endpoints -n microservices`

### Issue: Timeout
- **Solution:** Use `minikube tunnel` or port-forwarding instead

---

## Next Steps

1. **Try Solution 1 first** (easiest):
   ```powershell
   minikube service gateway -n microservices
   ```

2. **If that doesn't work, use Solution 2** (most reliable):
   - Change services to LoadBalancer
   - Run `minikube tunnel`
   - Access via localhost

3. **For Postman testing:**
   - Use the URL provided by `minikube service --url`
   - Or use localhost if using tunnel/port-forward
