# Système de continuité multi-PC — CamSync

Ce dossier permet de sauvegarder l’état du projet, le contexte des conversations, les décisions et les skills spécifiques au projet afin de reprendre exactement au même point sur un autre ordinateur.

## Contenu
- `STATE.md` : snapshot synthétique actuel (où on en est, décisions actées, prochaine étape).
- `PROMPTS.md` : prompt prêt à copier-coller pour relancer l’agent sur un nouvel ordinateur.
- `sessions/` : résumés détaillés de chaque session de travail.
- `skills/` : skills et règles spécifiques au projet CamSync (à versionner ici).
- `scripts/save-handoff.ps1` : valide et pousse la sauvegarde de transfert sur GitHub.
- `scripts/restore-handoff.ps1` : récupère la dernière version sur un autre PC et affiche le contexte de reprise.

## Sur le PC que tu quittes
Dis simplement dans la conversation : **« lance la sauvegarde de transfert »** (ou exécute manuellement `.handoff\scripts\save-handoff.ps1`).

## Sur le nouvel ordinateur
```powershell
git clone https://github.com/goulvant/CamSync.git
cd CamSync
.\.handoff\scripts\restore-handoff.ps1
```
Puis ouvre le dossier `CamSync` dans Antigravity et colle le prompt de `.handoff/PROMPTS.md`.
