# Script to switch services from NodePort to LoadBalancer
# This makes services accessible via minikube tunnel

Write-Host "Switching services to LoadBalancer type..." -ForegroundColor Green

Write-Host "`n1. Gateway..." -ForegroundColor Cyan
kubectl apply -f "e:\Learning Project\Learning-2026\k8s\services\gateway\gateway-service-loadbalancer.yaml"

Write-Host "2. Service Registry (Eureka)..." -ForegroundColor Cyan
kubectl apply -f "e:\Learning Project\Learning-2026\k8s\services\service-reg\service-reg-service-loadbalancer.yaml"

Write-Host "3. Config Server..." -ForegroundColor Cyan
kubectl apply -f "e:\Learning Project\Learning-2026\k8s\services\config-server\config-server-service-loadbalancer.yaml"

Write-Host "4. Zipkin..." -ForegroundColor Cyan
kubectl apply -f "e:\Learning Project\Learning-2026\k8s\services\zipkin\zipkin-service-loadbalancer.yaml"

Write-Host "`nWaiting for LoadBalancer IPs to be assigned..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

Write-Host "`nService Status:" -ForegroundColor Green
kubectl get services -n microservices

Write-Host "`nNext Steps:" -ForegroundColor Cyan
Write-Host "1. Open a NEW terminal and run: minikube tunnel" -ForegroundColor White
Write-Host "2. Keep that terminal open (tunnel runs in foreground)" -ForegroundColor White
Write-Host "3. Wait for EXTERNAL-IP to be assigned (check with: kubectl get svc -n microservices)" -ForegroundColor White
Write-Host "4. Access services via: http://127.0.0.1:<port>" -ForegroundColor White
Write-Host "   - Gateway: http://127.0.0.1:8084" -ForegroundColor White
Write-Host "   - Eureka: http://127.0.0.1:8761" -ForegroundColor White
Write-Host "   - Config Server: http://127.0.0.1:8080" -ForegroundColor White
Write-Host "   - Zipkin: http://127.0.0.1:9411" -ForegroundColor White
