$ErrorActionPreference = "Stop"
$raiz = Resolve-Path (Join-Path $PSScriptRoot "..")

Set-Location (Join-Path $raiz "backend")
& .\mvnw.cmd -B -ntp clean verify
Write-Host "Informe JaCoCo: backend\target\site\jacoco\index.html"

Set-Location (Join-Path $raiz "frontend")
npm.cmd run test:unit
npm.cmd run test:e2e
