$ErrorActionPreference = "Stop"
$raiz = Resolve-Path (Join-Path $PSScriptRoot "..")

Set-Location (Join-Path $raiz "backend")
& .\mvnw.cmd -B -ntp -DskipTests package

Set-Location (Join-Path $raiz "frontend")
npm.cmd ci
npx.cmd playwright install chromium
