$docs = Join-Path $PSScriptRoot "..\order-service\docs"
New-Item -ItemType Directory -Force -Path $docs | Out-Null
Invoke-WebRequest -Uri "http://localhost:8083/v3/api-docs/v1" -OutFile (Join-Path $docs "openapi-v1.json") -UseBasicParsing
Invoke-WebRequest -Uri "http://localhost:8083/v3/api-docs/v2" -OutFile (Join-Path $docs "openapi-v2.json") -UseBasicParsing
Get-ChildItem $docs
