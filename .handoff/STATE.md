# État du projet — CamSync

- **Dernière mise à jour** : 2026-12-20 (Session 02 — v1.1.0)
- **Dépôt GitHub** : `https://github.com/goulvant/CamSync` (privé, synchronisé, CI GitHub Actions `Build CamSync APK`)
- **Branche** : `main`
- **Phase actuelle** : v1.1.0 compilée en CI (`CamSync.apk`), prête pour tests terrain FPV / Action-cam

## Décisions figées
1. **Nom du projet** : `CamSync` (`com.goulvant.camsync`, Android 10+ / API 29 à 35)
2. **Usage** : App Android autonome (APK distribuable entre amis), 100 % hors-ligne, pour synchroniser caméra FPV (100 fps) et action-cam (30 / 60 / 100 / 120 fps, sur le drone ou B-roll au sol).
3. **Séquence de clap** :
   - Écran optionnel de données de base (activé par défaut, désactivable dans les paramètres) : Date/Heure auto, N° de vol (`+1`), Lieu/Spot, Drone/Quad, Pilote, Remarques.
   - Compte à rebours `3 - 2 - 1` avec **3 styles sélectionnables dans les paramètres** : **IMAX 3D** *(par défaut)*, **Cinéma classique**, **Moderne / épuré**.
   - 2 frames noires → 2 frames blanches **+ bip sonore uniquement sur ces 2 frames blanches** → 5 frames noires → retour.
4. **Menu déroulant FPS action-cam** : `30`, `60`, `100`, `120` fps (mémorisé).
5. **Déclenchement & orientation** : adaptatif portrait/paysage, bouton tactile principal + touche Volume physique + délai optionnel avant départ (`0 / 2 / 3 / 5 s`).
6. **Paramètres** : luminosité pendant le clap (`100 %` par défaut, paramétrable), fréquence du bip (`1000 Hz` par défaut, paramétrable), compensation latence audio (`0 ms` par défaut, paramétrable avec guide intégré).
7. **Écran / LTPO** : pilotage via `Choreographer` (*vsync* réels), verrouillage sur la fréquence fixe multiple la plus élevée disponible (120 Hz > 90 Hz > 60 Hz) pendant le clap, arrondi au supérieur (`ceil`).
8. **Stack technique** : Kotlin + Jetpack Compose (Material 3) + `AudioTrack` bas niveau (faible latence).

## Prochaine étape immédiate
Générer le projet Android complet, implémenter le moteur clap temps réel (`Choreographer` + `AudioTrack`), les 3 styles de compte à rebours, l’écran principal adaptatif et l’écran Paramètres, puis compiler l’APK.
