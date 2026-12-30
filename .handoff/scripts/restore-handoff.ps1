param(
    [switch]$SyncRewrittenHistory
)

$ErrorActionPreference = "Stop"

# Ensure we run from repo root
$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
Set-Location $RepoRoot

$HasRemote = (git remote) -contains "origin"
if ($HasRemote) {
    if ($SyncRewrittenHistory) {
        $Dirty = git status --porcelain
        if ($Dirty) {
            throw "Des modifications locales non committees existent. Sauvegardez-les avant d'executer -SyncRewrittenHistory."
        }
        Write-Host "==> Realignement sur l'historique reecrit de origin/main..." -ForegroundColor Cyan
        git fetch origin --prune --tags --force
        git reset --hard origin/main
        git config user.name "RanxFPV"
        git config user.email "82144047+goulvant@users.noreply.github.com"
        Write-Host "==> Copie locale alignee et identite Git noreply configuree." -ForegroundColor Green
    } else {
        Write-Host "==> Recuperation des dernieres modifications (git pull)..." -ForegroundColor Cyan
        git pull --ff-only origin main
        if ($LASTEXITCODE -ne 0) {
            Write-Host ""
            Write-Host "ATTENTION: l'historique distant a ete reecrit (purge confidentialite)." -ForegroundColor Yellow
            Write-Host "Si vous n'avez aucune modification locale non committee, lancez :" -ForegroundColor Yellow
            Write-Host "    .\.handoff\scripts\restore-handoff.ps1 -SyncRewrittenHistory" -ForegroundColor Yellow
            exit 1
        }
    }
}

Write-Host ""
Write-Host "================ CONTEXTE DE REPRISE CAMSYNC ================" -ForegroundColor Green
Get-Content (Join-Path $RepoRoot ".handoff\STATE.md")
Write-Host ""
Write-Host "---------------- PROMPT A COLLER ----------------" -ForegroundColor Cyan
Get-Content (Join-Path $RepoRoot ".handoff\PROMPTS.md")
Write-Host "=============================================================" -ForegroundColor Green
