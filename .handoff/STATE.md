# État du projet — CamSync

- **Dernière mise à jour** : 2026-12-30 (Durcissement sécurité complet suite à l’audit DSH)
- **Dépôt GitHub** : `https://github.com/goulvant/CamSync` (public, synchronisé, CI GitHub Actions `Build CamSync APK`)
- **Branche** : `main`
- **Phase actuelle** : Première release publique `v1.1.1` (`CamSync.apk` signé avec clé fixe + notice d’utilisation `README.md` & `docs/Notice_CamSync_v1.1.1.pdf`).

## Décisions figées
1. **Nom & identité** : `CamSync` (`com.goulvant.camsync`, APK nommé `CamSync.apk`, Android 10+ / API 29 à 35, Android uniquement pour l’instant).
2. **Usage** : App Android autonome distribuable entre amis, 100 % hors-ligne, zéro permission sensible (pas d’accès Internet), pour synchroniser caméra FPV (100 fps) et action-cam (`30 / 60 / 100 / 120` fps).
3. **Séquence de clap complète** :
   - Délai optionnel avant départ (`0 / 2 / 3 / 5 s`)
   - **Ardoise Info plein écran AVANT** : activée par défaut (`2 s`), horloge qui défile en temps réel (`100 ms`), Date/Heure, `VIDÉO #XX`, FPS, Lieu, Drone, Pilote, Remarques — activable/désactivable (case à cocher + durée `1–5 s`) dans les Paramètres.
   - **Compte à rebours `3 - 2 - 1`** avec 3 styles sélectionnables dans les Paramètres : **IMAX 3D** *(par défaut)*, **Cinéma classique**, **Moderne / épuré**.
   - **2 frames noires → 2 frames blanches + bip sonore uniquement sur ces 2 frames → 5 frames noires**.
   - **Ardoise Info plein écran APRÈS** : activée par défaut (`2 s`), horloge temps réel — activable/désactivable (case à cocher + durée `1–5 s`) dans les Paramètres.
   - Retour à l’écran d’accueil.
4. **Interface & Identité visuelle** :
   - Adaptative portrait / paysage.
   - Icône d’application **Biohazard + Objectif Caméra +75 % & REC** dans la palette du logo pilote **RanxFPV** (acier bleu brossé, carbone, circuits argentés, rouge cramoisi).
   - Barre supérieure d’accueil : icône CamSync + titre + badge style + logo pilote **RanxFPV** centré + icône Paramètres (hauteur standard conservée).
   - Champ compteur nommé **`VIDÉO`** (et non `VOL` pour éviter la confusion avec Volume).
   - Saisie des infos sur état local synchrone (100 % compatible GBoard / autocorrection / saisie rapide).
   - Pied de page des Paramètres (hors cadre, tout en bas) : logo + lien cliquable **RanxFPV** vers YouTube (`https://www.youtube.com/@RanxFPV`) + numéro de version (`BuildConfig.VERSION_NAME`).
5. **Déclenchement & Paramètres** :
   - Bouton tactile principal + touche Volume physique (`Volume +` / `Volume -`).
   - Luminosité pendant le clap : `100 %` par défaut, paramétrable (`20–100 %` ou luminosité système).
   - Fréquence du bip : `1000 Hz` par défaut, paramétrable (`500–4000 Hz` + bouton test).
   - Compensation latence audio : `0 ms` par défaut, paramétrable (`-100` à `+100 ms`) avec guide de calibration intégré.
6. **Signature & Publication** :
   - **Clé de signature fixe PKCS#12** (`camsync`, RSA 2048, validité ~27 ans, empreinte SHA-256 `dd9832ae51df3e0e6990c2d01f676b8fa8a42d043892b99ddb607765cf3ebc7c`) stockée dans l’**environnement GitHub protégé `release`** (restreint aux tags `v*`) avec signature **fail-closed** (zéro fallback debug) et vérification automatique `apksigner` + `aapt2`.
   - Première **GitHub Release `v1.1.1`** publiée avec `CamSync.apk` signé et `Notice_CamSync_v1.1.1.pdf` ; dépôt passé en **public** ; nouveaux assets visuels dans `docs/assets/` (`camsync-banner.jpg`, `camsync-title.jpg`, `ranxfpv-logo.png`).
   - Les futures mises à jour (`v1.1.2`, `v1.2.x`, etc.) s’installeront **par-dessus** sans perte de réglages tant que la même clé est conservée.

## Prochaine étape immédiate
- Poursuivre les tests terrain de `CamSync.apk` (`v1.1.1`) avec caméra FPV + action-cam (vérifier l’horloge temps réel sur l’Ardoise Info, la lisibilité face caméra, et mesurer l’éventuel décalage audio/image dans le logiciel de montage).
- Décider de la publication d’une release `v1.1.2` (ou `v1.2.0`) intégrant les correctifs de sécurité appliqués sur `main`.
