# Script to switch services back to NodePort

Write-Host "Switching services back to NodePort type..." -ForegroundColor Green

Write-Host "`n1. Gateway..." -ForegroundColor Cyan
kubectl apply -f "e:\Learning Project\Learning-2026\k8s\services\gateway\gateway-service.yaml"

Write-Host "2. Service Registry (Eureka)..." -ForegroundColor Cyan
kubectl apply -f "e:\Learning Project\Learning-2026\k8s\services\service-reg\service-reg-service.yaml"

Write-Host "3. Config Server..." -ForegroundColor Cyan
kubectl apply -f "e:\Learning Project\Learning-2026\k8s\services\config-server\config-server-service.yaml"

Write-Host "4. Zipkin..." -ForegroundColor Cyan
kubectl apply -f "e:\Learning Project\Learning-2026\k8s\services\zipkin\zipkin-service.yaml"

Write-Host "`nService Status:" -ForegroundColor Green
kubectl get services -n microservices

Write-Host "`nAccess via:" -ForegroundColor Cyan
$minikubeIp = minikube ip
Write-Host "  - Gateway: http://$minikubeIp:30084" -ForegroundColor White
Write-Host "  - Eureka: http://$minikubeIp:30761" -ForegroundColor White
Write-Host "  - Config Server: http://$minikubeIp:30080" -ForegroundColor White
Write-Host "  - Zipkin: http://$minikubeIp:30411" -ForegroundColor White
Write-Host "`nOr use: minikube service <service-name> -n microservices" -ForegroundColor Yellow
