# Helm-based Deployment Script
$ErrorActionPreference = "Stop"

# --- 1. Build Phase ---
Write-Host "--- Phase 1: Build ---" -ForegroundColor Cyan
Write-Host "Rebuilding JARs..."
mvn clean package -DskipTests

Write-Host "Building Docker images..."
docker build -t threshold-monitor:latest ./threshold-monitor
docker build -t account-provisioning:latest ./account-provisioning
docker build -t card-provisioning:latest ./card-provisioning
# Build Audit Service
Write-Host "Building Audit Service Docker Image..."
docker build -t audit-service:latest -f audit-service/Dockerfile audit-service/

# Build DFS UI
Write-Host "Building DFS UI Docker Image..."
docker build -t dfs-ui:latest -f dfs-ui/Dockerfile dfs-ui/

# --- 2. Deployment Phase ---
Write-Host "--- Phase 2: Helm Deployment ---" -ForegroundColor Cyan
Write-Host "Enhancing Helm Chart installation..."

# Uninstall first to ensure Hooks run cleanly for this verification (Optional, but good for "clean slate")
# helm uninstall dfs 2>$null

helm upgrade --install dfs ./k8s/dfs-chart --wait --timeout 5m

Write-Host "--- Deployment Complete ---" -ForegroundColor Green
kubectl get pods
