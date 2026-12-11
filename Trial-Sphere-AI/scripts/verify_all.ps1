param()
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Write-Host "== Backend tests =="
Push-Location "$root\backend"; mvn test; Pop-Location
Write-Host "== AI tests =="
Push-Location "$root\ai-service"; python -m pytest -q; Pop-Location
Write-Host "== Frontend build =="
Push-Location "$root\frontend"; npm run build; Pop-Location
Write-Host "ALL OK"
