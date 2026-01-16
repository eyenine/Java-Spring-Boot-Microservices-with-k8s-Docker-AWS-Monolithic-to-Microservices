# Docker Build and Push Script for All Services
# Usage: .\build-and-push-docker.ps1 -DockerHubUsername "your-username" [-SkipTests] [-SkipPush]

param(
    [Parameter(Mandatory=$true)]
    [string]$DockerHubUsername,
    
    [switch]$SkipTests,
    [switch]$SkipPush
)

$ErrorActionPreference = "Stop"

# Set JAVA_HOME to Java 25
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"

# Services configuration
$services = @(
    @{Name="service-reg"; Port=8761; ImageName="$DockerHubUsername/service-reg"},
    @{Name="companyms"; Port=8081; ImageName="$DockerHubUsername/companyms"},
    @{Name="reviewms"; Port=8083; ImageName="$DockerHubUsername/reviewms"},
    @{Name="jobms"; Port=8082; ImageName="$DockerHubUsername/jobms"}
)

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "Building and Pushing Docker Images" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

foreach ($service in $services) {
    Write-Host "Processing: $($service.Name)" -ForegroundColor Yellow
    Write-Host "----------------------------------------" -ForegroundColor Gray
    
    # Step 1: Build JAR
    Write-Host "[1/3] Building JAR file..." -ForegroundColor Green
    Push-Location $service.Name
    
    $mvnArgs = "clean", "package"
    if ($SkipTests) {
        $mvnArgs += "-DskipTests"
    }
    
    & .\mvnw.cmd $mvnArgs
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Failed to build $($service.Name)" -ForegroundColor Red
        Pop-Location
        exit 1
    }
    
    Pop-Location
    
    # Step 2: Build Docker Image
    Write-Host "[2/3] Building Docker image: $($service.ImageName)" -ForegroundColor Green
    docker build -t $service.ImageName $service.Name
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Failed to build Docker image for $($service.Name)" -ForegroundColor Red
        exit 1
    }
    
    # Step 3: Push to Docker Hub
    if (-not $SkipPush) {
        Write-Host "[3/3] Pushing to Docker Hub: $($service.ImageName)" -ForegroundColor Green
        docker push $service.ImageName
        if ($LASTEXITCODE -ne 0) {
            Write-Host "ERROR: Failed to push Docker image for $($service.Name)" -ForegroundColor Red
            exit 1
        }
    } else {
        Write-Host "[3/3] Skipping push (use -SkipPush to suppress this message)" -ForegroundColor Yellow
    }
    
    Write-Host "✓ Completed: $($service.Name)" -ForegroundColor Green
    Write-Host ""
}

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "All services built successfully!" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Cyan

if (-not $SkipPush) {
    Write-Host ""
    Write-Host "Images pushed to Docker Hub:" -ForegroundColor Cyan
    foreach ($service in $services) {
        Write-Host "  - $($service.ImageName)" -ForegroundColor White
    }
}
