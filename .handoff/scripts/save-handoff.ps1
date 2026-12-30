param(
    [string]$Message = "",
    [switch]$IncludeCode,
    [switch]$Push
)

$ErrorActionPreference = "Stop"

# Ensure we run from repo root
$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
Set-Location $RepoRoot

$CurrentBranch = (git rev-parse --abbrev-ref HEAD).Trim()
if ($CurrentBranch -ne "main") {
    throw "La sauvegarde de transfert doit etre executee depuis la branche 'main' (branche actuelle : '$CurrentBranch')."
}

$HasRemote = (git remote) -contains "origin"
if ($HasRemote) {
    Write-Host "==> Verification de l'etat de origin/main..." -ForegroundColor Cyan
    git fetch origin main --quiet
    $BehindCount = [int](git rev-list --count "HEAD..origin/main")
    if ($BehindCount -gt 0) {
        throw "La branche locale est en retard de $BehindCount commit(s) sur origin/main. Lancez d'abord 'git pull --rebase' ou '.\.handoff\scripts\restore-handoff.ps1'."
    }
}

$Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm"
if ([string]::IsNullOrWhiteSpace($Message)) {
    $Message = "handoff: sauvegarde de transfert ($Timestamp)"
}

Write-Host "==> Etat Git actuel:" -ForegroundColor Cyan
git status -s

# Explicit whitelist staging (never use 'git add -A')
$AllowedPaths = @('.handoff', 'docs', 'README.md', 'AGENTS.md', 'SECURITY.md', 'suivi.md')
if ($IncludeCode) {
    $AllowedPaths += @('app', 'gradle', '.github', 'build.gradle.kts', 'settings.gradle.kts', 'gradle.properties', '.gitignore')
}

$PathsToStage = $AllowedPaths | Where-Object { Test-Path (Join-Path $RepoRoot $_) }
if ($PathsToStage.Count -gt 0) {
    git add -- $PathsToStage
}

# Warn if unstaged tracked changes remain outside the whitelist
if (-not $IncludeCode) {
    $UnstagedTracked = git diff --name-only
    if ($UnstagedTracked) {
        Write-Host ""
        Write-Host "==> ATTENTION: modifications de code suivies NON indexees:" -ForegroundColor Yellow
        $UnstagedTracked | ForEach-Object { Write-Host "    - $_" -ForegroundColor Yellow }
        Write-Host "    Relancez avec -IncludeCode pour les inclure dans la sauvegarde." -ForegroundColor Yellow
        Write-Host ""
    }
}

# Pre-commit anti-secret gate (file names)
$StagedFiles = git diff --cached --name-only --diff-filter=ACMR
$BlockedFiles = $StagedFiles | Where-Object {
    $_ -match '(?i)(\.(p12|pfx|jks|keystore|pem|key|crt|der)$|(^|/)\.env(\.|$)|(^|/)(secrets?|credentials?)(/|$)|camsync-release)'
}
if ($BlockedFiles) {
    git reset | Out-Null
    throw "Fichiers sensibles detectes dans l'index, commit annule :`n$($BlockedFiles -join "`n")"
}

# Pre-commit anti-secret gate (added diff lines)
$AddedLines = git diff --cached -U0 | Where-Object { $_ -match '^\+[^+]' }
$SecretHits = $AddedLines | Where-Object {
    $_ -match '-----BEGIN [A-Z0-9 ]*PRIVATE KEY-----' -or
    $_ -match '\bghp_[A-Za-z0-9]{20,}\b' -or
    $_ -match '\bgithub_pat_[A-Za-z0-9_]{20,}\b'
}
if ($SecretHits) {
    git reset | Out-Null
    throw "Motif de secret detecte dans le diff indexe, commit annule (aucune valeur affichee)."
}

# Check if anything is staged
git diff --cached --quiet
if ($LASTEXITCODE -eq 0) {
    Write-Host "==> Aucune modification indexee a committer." -ForegroundColor Yellow
} else {
    git commit -m $Message
    Write-Host "==> Commit cree: $Message" -ForegroundColor Green
}

if ($Push -and $HasRemote) {
    Write-Host "==> Push vers origin/main..." -ForegroundColor Cyan
    git push -u origin main
    Write-Host "==> Sauvegarde de transfert terminee !" -ForegroundColor Green
} elseif ($HasRemote) {
    Write-Host "==> Commit local pret. Relisez 'git show --stat' puis executez :" -ForegroundColor Yellow
    Write-Host "    git push origin main   (ou relancez save-handoff.ps1 avec -Push)" -ForegroundColor Yellow
} else {
    Write-Host "==> Aucun remote 'origin' configure. Configurez-le avec:" -ForegroundColor Yellow
    Write-Host "    git remote add origin https://github.com/goulvant/CamSync.git"
}
