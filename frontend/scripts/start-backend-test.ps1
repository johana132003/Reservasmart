Set-Location (Resolve-Path (Join-Path $PSScriptRoot "..\..\backend"))
$env:SPRING_PROFILES_ACTIVE = "test"
& .\mvnw.cmd -B -ntp -DskipTests package
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -jar "target/reservasmart-1.0.0.jar"
