# Instructions projet — CamSync

Ce dépôt contient une application Android Kotlin / Jetpack Compose de clap numérique FPV ainsi qu’un système de continuité multi-PC dans `.handoff/`.

## Au démarrage d’une session (ou après changement d’ordinateur)
1. Lire `.handoff/STATE.md` pour connaître l’état exact, les décisions figées et le prochain point à traiter.
2. Lire `docs/SPEC.md` pour le cahier des charges complet.
3. Si des skills projet existent dans `.handoff/skills/`, les lire avant de modifier le code.

## Commande utilisateur : « sauvegarde de transfert »
Quand l’utilisateur indique que la session est terminée et demande une **sauvegarde de transfert** :
1. Mettre à jour `.handoff/STATE.md` (état actuel, décisions prises, prochaines étapes, tâches ouvertes).
2. Créer ou mettre à jour un résumé de session dans `.handoff/sessions/YYYY-MM-DD_session-XX.md`.
3. Mettre à jour `docs/SPEC.md` si le cahier des charges a évolué.
4. Copier dans `.handoff/skills/` toute nouvelle skill ou règle spécifique au projet si besoin.
5. Exécuter `.\.handoff\scripts\save-handoff.ps1 -Push` (ajouter `-IncludeCode` si des fichiers sources ou CI ont été modifiés). Le script utilise une liste blanche de chemins et bloque tout fichier ou motif sensible avant le commit.
