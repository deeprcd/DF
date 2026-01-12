
# 1. Consume an Account
Write-Host "Consuming an account..."
$accountResponse = Invoke-RestMethod -Method Get -Uri "http://localhost:8082/api/records/chq-sav"
$accountId = $accountResponse.id
Write-Host "Consumed Account ID: $accountId"
Write-Host "Current State: $($accountResponse.dataState)"

# 2. Consume a Card
Write-Host "Consuming a card..."
$cardResponse = Invoke-RestMethod -Method Get -Uri "http://localhost:8083/api/records/cc"
$cardId = $cardResponse.id
Write-Host "Consumed Card ID: $cardId"
Write-Host "Current State: $($cardResponse.dataState)"

# 3. Simulate Aging (Update DB)
# Note: Using docker exec for Docker Compose
Write-Host "Simulating aging (setting updated_date_time to 15 mins ago)..."
docker exec df-postgres-1 psql -U postgres -d dfs -c "UPDATE dev.chq_sav_cif SET updated_date_time = NOW() - INTERVAL '15 minutes' WHERE id = $accountId;"
docker exec df-postgres-1 psql -U postgres -d dfs -c "UPDATE dev.cc_cif SET updated_date_time = NOW() - INTERVAL '15 minutes' WHERE id = $cardId;"

# 4. Wait for Scheduler
Write-Host "Waiting 15 seconds for scheduler to recycle..."
Start-Sleep -Seconds 15

# 5. Verify Recycle
Write-Host "Verifying Account Cycle..."
$accountCheck = docker exec df-postgres-1 psql -U postgres -d dfs -t -c "SELECT data_state FROM dev.chq_sav_cif WHERE id = $accountId;"
$accountState = $accountCheck.Trim()
Write-Host "Account State: $accountState"

Write-Host "Verifying Card Cycle..."
$cardCheck = docker exec df-postgres-1 psql -U postgres -d dfs -t -c "SELECT data_state FROM dev.cc_cif WHERE id = $cardId;"
$cardState = $cardCheck.Trim()
Write-Host "Card State: $cardState"

if ($accountState -eq "NEW" -and $cardState -eq "") {
    Write-Host "SUCCESS: Account recycled to NEW and Card deleted." -ForegroundColor Green
}
else {
    Write-Host "FAILURE: AccountState='$accountState', CardState='$cardState'" -ForegroundColor Red
}
