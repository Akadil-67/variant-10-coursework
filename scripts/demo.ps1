function Call($method,$url,$body){
  $sw = [Diagnostics.Stopwatch]::StartNew()
  try {
    if ($body) { $r = Invoke-WebRequest -Method $method -Uri $url -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes($body)) -UseBasicParsing }
    else { $r = Invoke-WebRequest -Method $method -Uri $url -UseBasicParsing }
    "$($r.StatusCode)  $($sw.ElapsedMilliseconds)ms  $($r.Content)"
  } catch { "$($_.Exception.Response.StatusCode.value__)  $($sw.ElapsedMilliseconds)ms  $($_.ErrorDetails.Message)" }
}
function Show($t){ Write-Host ""; Write-Host "== $t" -ForegroundColor Cyan }
function Hdr($url){
  $r = Invoke-WebRequest -Uri $url -UseBasicParsing
  "Deprecation: $($r.Headers['Deprecation'])"
  "Sunset: $($r.Headers['Sunset'])"
  "Link: $($r.Headers['Link'])"
}

$o = "http://localhost:8083/api"
$p = "http://localhost:8081"

Show "1. Create order via v1 (customer) and v2 (firstName, lastName)"
Call POST "$o/v1/orders" '{"customer":"Akadil Turganbay","item":"Laptop","quantity":5}'
Call POST "$o/v2/orders" '{"firstName":"Aliya","lastName":"Sarsen","item":"Mouse","quantity":200}'

Show "2. Same order, two versions"
Call GET "$o/v1/orders/1"
Call GET "$o/v2/orders/1"

Show "3. Deprecation headers of v1"
Hdr "$o/v1/orders/1"

Show "4. Unified error format (ProblemDetail)"
Call GET "$o/v1/orders/999"
Call POST "$o/v1/orders" '{"customer":"Akadil","quantity":-5}'
Call PUT "$o/v1/orders/1/status" '{"status":"abc"}'

Show "5. Payment: paid, payment_failed, already paid, not found"
Call POST "$o/v1/orders/1/pay"
Call POST "$o/v2/orders/2/pay"
Call POST "$o/v1/orders/1/pay"
Call POST "$o/v1/orders/999/pay"

Show "6. Prepare orders for failure scenarios"
Call POST "$o/v2/orders" '{"firstName":"Test","lastName":"One","item":"Book","quantity":1}'
Call POST "$o/v2/orders" '{"firstName":"Test","lastName":"Two","item":"Book","quantity":1}'
Call POST "$o/v2/orders" '{"firstName":"Test","lastName":"Three","item":"Book","quantity":1}'

Show "7. Payment service is slow (5 s): timeout 2 s, 3 attempts, then 503"
Call POST "$p/admin/delay/5000"
Call POST "$o/v1/orders/3/pay"
Call POST "$p/admin/delay/0"

Show "8. Payment service returns 500: retries, then circuit opens"
Call POST "$p/admin/fail/true"
Call POST "$o/v1/orders/4/pay"
Call GET "http://localhost:8083/actuator/circuitbreakers"

Show "9. Circuit is OPEN: fast 503 without calling payment-service"
Call POST "$o/v1/orders/5/pay"

Show "10. Payment service recovered: wait 21 s for half-open, then success"
Call POST "$p/admin/fail/false"
Start-Sleep -Seconds 21
Call POST "$o/v1/orders/5/pay"
Call GET "http://localhost:8083/actuator/circuitbreakers"
