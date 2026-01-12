# Teardown Script for DFS
Write-Host "Tearing down DFS infrastructure..."

# Delete Deployments
Write-Host "Deleting Deployments..."
kubectl delete deployment account-provisioning card-provisioning audit-service threshold-monitor postgres pubsub wiremock 

# Delete Services
Write-Host "Deleting Services..."
kubectl delete service account-provisioning card-provisioning audit-service threshold-monitor postgres pubsub wiremock

# Delete PVCs
Write-Host "Deleting PVCs..."
kubectl delete pvc postgres-pvc

# Delete HPA
Write-Host "Deleting HPAs..."
kubectl delete hpa account-provisioning-hpa card-provisioning-hpa

# Delete ConfigMaps
Write-Host "Deleting ConfigMaps..."
kubectl delete configmap postgres-init-script wiremock-mappings

Write-Host "Teardown complete."
