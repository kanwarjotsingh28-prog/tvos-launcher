$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
Push-Location $root

Write-Host "Building production TVOS web launcher..."
npm run build

$targetDir = Join-Path $root "android-tv\app\src\main\assets\www"
if (Test-Path $targetDir) {
    Remove-Item -Recurse -Force $targetDir
}
New-Item -ItemType Directory -Force -Path $targetDir | Out-Null
Copy-Item -Recurse -Force (Join-Path $root "dist\*") $targetDir

Write-Host "Synced dist/ to $targetDir"
Pop-Location
