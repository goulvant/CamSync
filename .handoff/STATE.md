# État du projet — CamSync

- **Dernière mise à jour** : 2026-12-19 (fin de Session 01)
- **Dépôt GitHub** : `https://github.com/goulvant/CamSync` (privé, créé et synchronisé)
- **Branche** : `main`
- **Phase actuelle** : Cadrage / Cahier des charges (avant code Android)

## Décisions figées
1. **Nom du projet** : `CamSync`
2. **Usage** : App Android autonome (APK distribuable entre amis), 100 % hors-ligne, pour synchroniser caméra FPV (100 fps) et action-cam (30 / 60 / 100 / 120 fps, sur le drone ou B-roll au sol).
3. **Séquence de clap** :
   - Écran optionnel de données de base (date/heure téléphone + données saisies : n° de vol, lieu, etc.)
   - Compte à rebours style cinéma THX (`3 - 2 - 1`)
   - 2 frames noires
   - 2 frames blanches **+ bip sonore uniquement sur ces 2 frames blanches**
   - 5 frames noires
   - Retour à l’écran de données de base
4. **Menu déroulant FPS action-cam** : `30`, `60`, `100`, `120` fps (mémorisé entre sessions).
5. **Écran / LTPO** : pilotage via `Choreographer` (*vsync* réels), verrouillage sur la fréquence fixe multiple la plus élevée disponible (120 Hz > 90 Hz > 60 Hz) pendant le clap, arrondi au supérieur (`ceil`) pour les cas non multiples (ex. 100 fps).
6. **Stack technique** : Kotlin + Jetpack Compose + `AudioTrack` bas niveau (faible latence).

## Prochaine étape immédiate
Discuter et valider **l’interface utilisateur (UI/UX)** :
- Écran principal / données de base (champs, disposition, mode paysage/portrait, thème)
- Style visuel du compte à rebours THX (`3 - 2 - 1`)
- Déclenchement (bouton, touche volume, délai optionnel)
- Paramètres secondaires (luminosité 100 %, activation écran d’infos, fréquence bip, offset audio)

## Notes techniques en suspens
- Aucun code Android généré pour l’instant (attendre la validation du cahier des charges UI).
- Questions UI préparées pour la reprise :
  1. Orientation : paysage uniquement, portrait, ou les deux ?
  2. Champs exacts de l’écran de données (Date/Heure auto, Lieu, N° de vol avec `+1`, Drone, Pilote, Remarques…)
  3. Déclenchement / lancement : délai optionnel avant départ (2–3 s) ? touche Volume ?
  4. Style exact du compte à rebours THX (`3 - 2 - 1`)
