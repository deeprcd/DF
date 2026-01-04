$url = "http://localhost:8092/api/v1/chq-sav"
$count = 20
Write-Host "Consuming $count records..."
for ($i=1; $i -le $count; $i++) {
    try {
        $response = Invoke-RestMethod -Method Post -Uri $url -ErrorAction Stop
        Write-Host "Consumed record $i : $($response.id)"
    } catch {
        Write-Error "Failed to consume record $i : $_"
    }
}
Write-Host "Finished consumption."
