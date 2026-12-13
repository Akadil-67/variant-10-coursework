$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8083'
$order = Invoke-RestMethod -Method Post -Uri "$base/api/v3/orders" -ContentType 'application/json' -Body '{"item":"Book","quantity":1}'
$headers = @{'Idempotency-Key'=[guid]::NewGuid().ToString()}
$r = Invoke-WebRequest -UseBasicParsing -Method Post -Uri "$base/api/v3/orders/$($order.id)/pay" -Headers $headers
if ($r.StatusCode -ne 202) { throw "Expected 202" }
"POST -> $($r.StatusCode)"
$r.Content
$location = [string]($r.Headers['Location'] | Select-Object -First 1)
$repeat = Invoke-WebRequest -UseBasicParsing -Method Post -Uri "$base/api/v3/orders/$($order.id)/pay" -Headers $headers
if (($repeat.Content | ConvertFrom-Json).operationId -ne ($r.Content | ConvertFrom-Json).operationId) { throw 'Duplicate operation' }
"Same key -> same operation"
for ($i=0; $i -lt 25; $i++) {
    $operation = Invoke-RestMethod -Uri "$base$location"
    "GET -> $($operation.status)"
    if ($operation.status -eq 'SUCCEEDED') { exit 0 }
    if ($operation.status -in @('DECLINED','REVIEW_REQUIRED')) { throw $operation.status }
    Start-Sleep -Milliseconds 400
}
throw 'Payment did not finish within demo timeout'
