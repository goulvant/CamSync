param(
    [string]$Message = ""
)

$ErrorActionPreference = "Stop"

# Ensure we run from repo root
$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
Set-Location $RepoRoot

$Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm"
if ([string]::IsNullOrWhiteSpace($Message)) {
    $Message = "handoff: sauvegarde de transfert ($Timestamp)"
}

Write-Host "==> Etat Git actuel:" -ForegroundColor Cyan
git status -s

git add -A

# Check if anything is staged
git diff --cached --quiet
if ($LASTEXITCODE -eq 0) {
    Write-Host "==> Aucune modification locale a committer." -ForegroundColor Yellow
} else {
    git commit -m $Message
    Write-Host "==> Commit cree: $Message" -ForegroundColor Green
}

$HasRemote = (git remote) -contains "origin"
if ($HasRemote) {
    Write-Host "==> Push vers origin/main..." -ForegroundColor Cyan
    git push -u origin main
    Write-Host "==> Sauvegarde de transfert terminee !" -ForegroundColor Green
} else {
    Write-Host "==> Aucun remote 'origin' configure. Configurez-le avec:" -ForegroundColor Yellow
    Write-Host "    git remote add origin https://github.com/goulvant/CamSync.git"
}
