$ErrorActionPreference = "Stop"

# Ensure we run from repo root
$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
Set-Location $RepoRoot

$HasRemote = (git remote) -contains "origin"
if ($HasRemote) {
    Write-Host "==> Recuperation des dernieres modifications (git pull)..." -ForegroundColor Cyan
    git pull --ff-only origin main
}

Write-Host ""
Write-Host "================ CONTEXTE DE REPRISE CAMSYNC ================" -ForegroundColor Green
Get-Content (Join-Path $RepoRoot ".handoff\STATE.md")
Write-Host ""
Write-Host "---------------- PROMPT A COLLER ----------------" -ForegroundColor Cyan
Get-Content (Join-Path $RepoRoot ".handoff\PROMPTS.md")
Write-Host "=============================================================" -ForegroundColor Green
