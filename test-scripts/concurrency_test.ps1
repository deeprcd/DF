$numberOfRequests = 20
$uri = "http://localhost:8092/api/v1/chq-sav"
$jobs = @()

Write-Host "Starting $numberOfRequests concurrent requests..."

for ($i = 0; $i -lt $numberOfRequests; $i++) {
    $jobs += Start-Job -ScriptBlock {
        param($uri)
        try {
            $response = Invoke-RestMethod -Method Post -Uri $uri
            return $response
        }
        catch {
            return "Error: $_"
        }
    } -ArgumentList $uri
}

$results = $jobs | Receive-Job -Wait
$uniqueAccounts = $results | Where-Object { $_ -is [PSCustomObject] } | Select-Object -ExpandProperty checkingAccountNumber -Unique

Write-Host "Total Requests: $numberOfRequests"
Write-Host "Successful Responses: $(($results | Where-Object { $_ -is [PSCustomObject] }).Count)"
Write-Host "Unique Accounts: $($uniqueAccounts.Count)"

if ($uniqueAccounts.Count -eq $numberOfRequests) {
    Write-Host "SUCCESS: All accounts are unique." -ForegroundColor Green
}
else {
    Write-Host "FAILURE: Duplicate accounts found or some requests failed." -ForegroundColor Red
}

Remove-Job -Job $jobs
