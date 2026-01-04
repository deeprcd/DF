$numberOfRequests = 20
$uri = "http://localhost:8093/api/v1/cc"
$jobs = @()

Write-Host "Starting $numberOfRequests concurrent requests to Card Provisioning..."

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
$results | ForEach-Object { Write-Host $_ }
$uniqueAccounts = $results | Where-Object { $_ -is [PSCustomObject] } | Select-Object -ExpandProperty creditCardNumber -Unique

Write-Host "Total Requests: $numberOfRequests"
Write-Host "Successful Responses: $(($results | Where-Object { $_ -is [PSCustomObject] }).Count)"
Write-Host "Unique Cards: $($uniqueAccounts.Count)"

if ($uniqueAccounts.Count -eq $numberOfRequests) {
    Write-Host "SUCCESS: All cards are unique." -ForegroundColor Green
}
else {
    Write-Host "FAILURE: Duplicate cards found or some requests failed." -ForegroundColor Red
}

Remove-Job -Job $jobs
