# Quick Start: Using Kubernetes NodePort Services

## Option 1: Use `minikube service` Command (Easiest)

This command automatically handles tunneling for NodePort services on Windows.

### Access Gateway:
```powershell
minikube service gateway -n microservices
```
This will open the service in your browser and show the accessible URL.

### Get URL Only:
```powershell
minikube service gateway -n microservices --url
```

### Access All Services:
```powershell
# Gateway
minikube service gateway -n microservices

# Eureka Dashboard
minikube service service-reg -n microservices

# Config Server
minikube service config-server -n microservices

# Zipkin
minikube service zipkin -n microservices

# RabbitMQ Management
minikube service rabbitmq -n microservices
```

**Use the URL shown by the command in Postman!**

---

## Option 2: Use LoadBalancer + Minikube Tunnel (Most Reliable)

This method works like cloud LoadBalancers and is most reliable on Windows.

### Step 1: Switch to LoadBalancer
```powershell
.\k8s\switch-to-loadbalancer.ps1
```

### Step 2: Start Minikube Tunnel
Open a **NEW terminal** and run:
```powershell
minikube tunnel
```
**Keep this terminal open!** The tunnel runs in the foreground.

### Step 3: Wait for External IP
```powershell
kubectl get services -n microservices
```
Wait until you see `EXTERNAL-IP` assigned (usually `127.0.0.1`).

### Step 4: Access Services
- Gateway: `http://127.0.0.1:8084`
- Eureka: `http://127.0.0.1:8761`
- Config Server: `http://127.0.0.1:8080`
- Zipkin: `http://127.0.0.1:9411`

### To Switch Back to NodePort:
```powershell
.\k8s\switch-to-nodeport.ps1
```

---

## Option 3: Direct NodePort Access (Requires Network Config)

If you want to use `http://192.168.49.2:30084` directly:

### Check Connectivity:
```powershell
minikube ip
ping 192.168.49.2
```

### Check Windows Firewall:
```powershell
# Allow NodePort range
New-NetFirewallRule -DisplayName "Minikube NodePort" `
  -Direction Inbound -LocalPort 30000-32767 -Protocol TCP -Action Allow
```

### Test Access:
```powershell
Invoke-WebRequest -Uri "http://192.168.49.2:30084/companies" -UseBasicParsing
```

---

## Recommended for Postman Testing

**Best Option:** Use **Option 2** (LoadBalancer + Tunnel)
- Most reliable
- Works consistently
- Access via `localhost` ports
- No need to remember minikube IP

**Quick Option:** Use **Option 1** (`minikube service`)
- Fastest to set up
- No configuration changes
- Just run the command and use the URL it provides

---

## Current NodePort Mappings

| Service | NodePort | URL |
|---------|----------|-----|
| Gateway | 30084 | `http://<minikube-ip>:30084` |
| Eureka | 30761 | `http://<minikube-ip>:30761` |
| Config Server | 30080 | `http://<minikube-ip>:30080` |
| Zipkin | 30411 | `http://<minikube-ip>:30411` |
| RabbitMQ AMQP | 30672 | `http://<minikube-ip>:30672` |
| RabbitMQ Management | 31672 | `http://<minikube-ip>:31672` |

Get minikube IP: `minikube ip`

---

## Troubleshooting

### `minikube service` doesn't work
- Try Option 2 (LoadBalancer + tunnel) instead

### Connection timeout
- Check if pods are running: `kubectl get pods -n microservices`
- Check service endpoints: `kubectl get endpoints -n microservices`
- Try port-forwarding as fallback

### Port already in use
- Stop conflicting services
- Or change the NodePort in service YAML

---

## Quick Test

After setting up, test with:
```powershell
# If using LoadBalancer + tunnel
Invoke-WebRequest -Uri "http://127.0.0.1:8084/companies" -UseBasicParsing

# If using minikube service
$url = minikube service gateway -n microservices --url
Invoke-WebRequest -Uri "$url/companies" -UseBasicParsing
```
