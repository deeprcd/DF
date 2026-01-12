$topic = "projects/dfs-project/topics/system-audit-logs"
$subUrl = "http://localhost:8085/v1/projects/dfs-project/subscriptions/audit-service-sub"
$body = @{ topic = $topic } | ConvertTo-Json

try {
    Write-Host "Creating Subscription..."
    Invoke-RestMethod -Method Put -Uri $subUrl -ContentType "application/json" -Body $body
    Write-Host "Subscription created successfully."
}
catch {
    Write-Host "Error creating subscription: $_"
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        Write-Host "Response: $($reader.ReadToEnd())"
    }
}
