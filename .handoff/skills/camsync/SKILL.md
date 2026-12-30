---
name: camsync
description: Contexte complet, cahier des charges technique validé (séquence de clap, Ardoise Info temps réel, IMAX 3D, calcul vsync/LTPO, AudioTrack), architecture Android v1.2 (com.goulvant.camsync), CI GitHub Actions fail-closed (clé fixe PKCS#12, environment release, verification-metadata.xml), Release publique v1.2 (CamSync.apk + CamSync.apk.sha256 + Notice_CamSync_v1.1.1.pdf), règles de sécurité pour les futures versions (issues de l'audit DSH), dépôt public (goulvant/CamSync) et workflow de continuité multi-PC (.handoff / suivi.md / sauvegarde de transfert) du projet Android CamSync (clap numérique FPV). À activer dès que l'utilisateur mentionne CamSync, son application Android de clap numérique FPV, la synchronisation caméra FPV / action-cam, ou la reprise/sauvegarde de transfert de ce projet.
---

# CamSync — Application Android de clap numérique FPV

## 1. Contexte & objectif
- **Objectif** : application Android **totalement autonome** (`com.goulvant.camsync`, APK nommé `CamSync.apk`, Android 10+ / API 29 à 35, Android uniquement pour l’instant), distribuable entre amis, **100 % hors-ligne**, zéro pub, zéro compte, aucune permission sensible (pas d’accès Internet).
- **Usage** : générer un **clap de cinéma numérique** visuel et sonore pour synchroniser :
  - **Caméra FPV** : 99,9 % du temps à **100 fps**, généralement sans piste audio exploitable.
  - **Action-cam** : **30, 60, 100 ou 120 fps**, embarquée sur le drone ou posée au sol pour du B-roll.
- **Justification technique** :
  - La différence de FPS (100 vs 30/60) n’induit pas de dérive à elle seule : les vrais enjeux sont **l’absence d’audio exploitable sur la caméra FPV** et la **dérive d’horloge (*clock drift*)** sur les longs plans (un clap début + optionnellement fin permet de la corriger).
  - La synchro par mouvement/gyro ne fonctionne pas pour du **B-roll au sol** ; le timecode pro n’est pas supporté nativement par les air units FPV. Le clap numérique smartphone est donc la solution la plus fiable et universelle.
  - Le téléphone ne peut pas faire de *genlock* (phase) avec les caméras, mais maîtrise exactement la **durée** du flash pour garantir sa capture sur au moins 1 image complète (souvent 2+) de la caméra la plus lente. Au montage, on cale le **front montant (Noir → Blanc)**.

## 2. Séquence & spécifications fonctionnelles (`v1.2`)

### Séquence de clap complète
1. **Délai optionnel avant départ** (`0 / 2 / 3 / 5 s`).
2. **Ardoise Info plein écran AVANT** : activée par défaut (`2 s`), horloge temps réel (`100 ms`), Date/Heure, `VIDÉO #XX`, FPS, Lieu, Drone, Pilote, Remarques — activable/désactivable (case à cocher + durée `1–5 s`) dans les Paramètres.
3. **Compte à rebours `3 – 2 – 1`** avec 3 styles sélectionnables dans les Paramètres :
   - **IMAX 3D** *(par défaut)* — chiffres 3D extrudés en perspective qui avancent vers l’écran.
   - **Cinéma classique**.
   - **Moderne / épuré**.
4. **Séquence de synchronisation** (calée sur la durée d’une frame du FPS choisi pour l’action-cam) :
   - **2 frames noires**
   - **2 frames blanches** synchronisées avec un **bip sonore uniquement sur ces 2 frames blanches**
   - **5 frames noires**
5. **Ardoise Info plein écran APRÈS** : activée par défaut (`2 s`), horloge temps réel — activable/désactivable (case à cocher + durée `1–5 s`) dans les Paramètres.
6. **Retour** à l’écran d’accueil.

### Sélecteur FPS action-cam
- **Menu déroulant** sur l’écran de lancement : **`30`**, **`60`**, **`100`**, **`120` fps** (mémorisé via `Preferences DataStore`).

### Interface & identité visuelle
- Adaptative portrait / paysage.
- Icône d’application **Biohazard + Objectif Caméra +75 % & REC** dans la palette du logo pilote **RanxFPV** (acier bleu brossé, carbone, circuits argentés, rouge cramoisi).
- Barre supérieure d’accueil : icône CamSync + titre + badge style + logo pilote **RanxFPV** centré + icône Paramètres.
- Champ compteur nommé **`VIDÉO`** (et non `VOL` pour éviter la confusion avec Volume).
- Formulaire d’édition sur **état local synchrone** (compatibilité GBoard / autocorrection / saisie rapide).
- Pied de page des Paramètres : logo + lien cliquable **RanxFPV** vers YouTube (`https://www.youtube.com/@RanxFPV`) + numéro de version (`BuildConfig.VERSION_NAME`).

### Déclenchement & paramètres
- Déclenchement par **bouton tactile principal** ou **touche Volume physique** (`Volume +` / `Volume -`).
- **Luminosité** pendant le clap : `100 %` par défaut, paramétrable (`20–100 %` ou luminosité système).
- **Fréquence du bip** : `1000 Hz` par défaut, paramétrable (`500–4000 Hz` + bouton test).
- **Compensation latence audio** : `0 ms` par défaut, paramétrable (`-100` à `+100 ms`) avec guide de calibration intégré. *(Le haut-parleur Android ayant souvent 30–80 ms de latence par rapport à l’affichage, le flash visuel reste la référence absolue entre FPV et action-cam.)*

## 3. Architecture technique
- **Langage / UI** : Kotlin `2.4.21` + Jetpack Compose (Material 3, BOM `2024.12.01`), AGP `8.13.2`, Gradle `8.14.9` (Kotlin DSL, `distributionSha256Sum` épinglé, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 29`).
- **Moteur temps réel** :
  - `Choreographer` (comptage des *vsync* réels, jamais de `delay()`).
  - `DisplayRefreshController` : verrouillage LTPO sur la fréquence fixe multiple la plus élevée possible (**120 Hz** > **90 Hz** > **60 Hz**) pendant le clap.
  - `ClapTimingCalculator` + tests unitaires `ClapTimingCalculatorTest` (`nbFramesEcran = ceil((2000 / actionCamFps) * screenHz / 1000)` ; idem `5000` pour les 5 frames noires finales).
  - `LowLatencyBeepPlayer` : `AudioTrack` faible latence (`PERFORMANCE_MODE_LOW_LATENCY`, PCM mono 48 kHz), bip sinusoïdal coupé proprement (passage à zéro / micro-fondu ~1 ms), protégé contre les exceptions/valeurs extrêmes (`prepare(): Boolean`, `stop()`/`release()` indépendants, clap visuel préservé en cas de panne audio).
- **Persistance & bornes** : `Preferences DataStore` avec `catch(IOException)` + `safeEdit` (`Snackbar` non bloquant), `CamSyncLimits` + `CamSyncLimitsTest`, `android:allowBackup="false"` + règles d’exclusion `backup_rules.xml` & `data_extraction_rules.xml` (cloud + D2D).
- **CI/CD & Supply Chain** : GitHub Actions (`.github/workflows/build-apk.yml`) → jobs séparés `verify` (tests, `lintDebug`, R8 non signé sans secrets) et `release` (tags `v*` uniquement, environnement protégé `release`, `--no-build-cache`, vérifications `apksigner` SHA-256 + `aapt2`), 4 actions épinglées par SHA, `permissions: contents: read`, `gradle/verification-metadata.xml` (444 composants / 760 SHA-256), Dependabot hebdomadaire (`github-actions` + `gradle`), Secret scanning + Push protection + Private vulnerability reporting, rulesets `protect-main` et `protect-release-tags`.
- **Signature & Publication** : **clé fixe PKCS#12** (`camsync`, RSA 2048, ~27 ans, empreinte SHA-256 `dd9832ae51df3e0e6990c2d01f676b8fa8a42d043892b99ddb607765cf3ebc7c`) stockée exclusivement dans l’environnement GitHub `release` (tags `v*`, `0` secret au niveau dépôt) ; **GitHub Release `v1.2`** publiée avec `CamSync.apk` signé, `CamSync.apk.sha256` et `Notice_CamSync_v1.1.1.pdf` (3 pages A4) ; `SECURITY.md` et `README.md` (`v1.2`) à jour ; assets visuels dans `docs/assets/` ; dépôt **public**.

| FPS Action-cam | Durée cible (2 frames) | Écran 60 Hz | Écran 90 Hz | Écran 120 Hz |
| :--- | :--- | :--- | :--- | :--- |
| **30 fps** | 66,67 ms | 4 img (66,67 ms) | 6 img (66,67 ms) | 8 img (66,67 ms) |
| **60 fps** | 33,33 ms | 2 img (33,33 ms) | 3 img (33,33 ms) | 4 img (33,33 ms) |
| **100 fps** | 20,00 ms | 2 img (33,33 ms) | 2 img (22,22 ms) | 3 img (25,00 ms) |
| **120 fps** | 16,67 ms | 1 img (16,67 ms) | 2 img (22,22 ms) | 2 img (16,67 ms) |

## 4. Dépôt GitHub & continuité multi-PC
- **Dépôt public** : `https://github.com/goulvant/CamSync` (branche `main`).
- **Dossier local (PC initial)** : `<workspace>\CamSync` *(ex. dossier `scratch\CamSync` d’Antigravity — chemin exact conservé dans le skill personnel privé)*.
- **Tutoriel HTML autonome de reprise** : `%USERPROFILE%\Downloads\CamSync_Reprise_Autre_PC.html`.
- **Structure `.handoff/` & suivi** : `SECURITY.md`, `suivi.md`, `README.md` (notice complète `v1.2`), `docs/Notice_CamSync_v1.1.1.pdf`, `docs/assets/`, `.handoff/` (`README.md`, `STATE.md`, `PROMPTS.md`, `sessions/` : `session-01` à `session-04`, `skills/`, `scripts/save-handoff.ps1`, `scripts/restore-handoff.ps1`).
- **Identité Git obligatoire (confidentialité)** : `user.name = "RanxFPV"`, `user.email = "82144047+goulvant@users.noreply.github.com"`.
- **Important** : toujours faire un `git pull --rebase` (ou vérifier `origin/main`) avant de pousser depuis un autre PC afin de ne jamais écraser le travail d’une session précédente.

### Règles de sécurité obligatoires pour les futures versions (retour d’expérience audit DSH)
À vérifier systématiquement à **chaque évolution, PR Dependabot ou nouvelle release** :
1. **Zéro secret ni donnée personnelle dans le dépôt public** : ne jamais utiliser `git add -A` (passer par `save-handoff.ps1` sur liste blanche + scanner anti-secrets) ; conserver `*.p12`, `*.pfx`, `*.jks`, `*.keystore`, `*.pem`, `*.key`, `.env*`, `secrets/`, `/dist/` dans `.gitignore` ; utiliser uniquement l’e-mail GitHub `noreply` et ne jamais mentionner de chemins locaux, adresses e-mail ou gestionnaires de mots de passe dans la doc publique.
2. **Signature release strictement fail-closed** : ne jamais réintroduire de fallback `debug` sur `buildTypes.release` ; exiger `CAMSYNC_REQUIRE_RELEASE_SIGNING=true` et la présence des 4 secrets dans l’environnement protégé **`release`** (jamais au niveau dépôt, uniquement sur tags `v*`, cache désactivé `--no-build-cache`).
3. **Intégrité CI & Supply Chain** : garder les actions GitHub épinglées par **SHA complet** (pas de tags mutables `@v4`), `permissions: contents: read` explicite, zéro artefact `CamSync-debug.apk` publié, `distributionSha256Sum` épinglé et `gradle/verification-metadata.xml` maintenu à jour lors de chaque montée de dépendance (Kotlin, AGP, Gradle, AndroidX, Compose).
4. **Contrôles automatiques de l’APK final** : conserver les vérifications `apksigner verify --print-certs` (empreinte officielle `dd9832ae51df3e0e6990c2d01f676b8fa8a42d043892b99ddb607765cf3ebc7c`), `aapt2 dump badging` (pas d’`application-debuggable`) et `aapt2 dump permissions` (zéro `INTERNET` / permission dangereuse).
5. **Hygiène Android / Kotlin** : conserver `android:allowBackup="false"` + `backup_rules.xml` & `data_extraction_rules.xml` (exclusion du DataStore en cloud et transfert D2D), borner et assainir toute nouvelle entrée utilisateur à l’UI **et** à la lecture/écriture DataStore (`CamSyncLimits` + tests unitaires), protéger tout appel matériel (`AudioTrack`, etc.) sans bloquer le clap visuel, et intercepter les `IOException` DataStore.
6. **Vigilance vulnérabilités & dépendances** : vérifier les avis OSV/Dependabot avant chaque release (ex. `CVE-2026-53914` corrigée par Kotlin `≥ 2.4.20`) et maintenir `SECURITY.md` + `README.md` alignés avec le numéro de version publié.
7. **Rétrocompatibilité APK** : ne jamais changer `applicationId` (`com.goulvant.camsync`) ni la clé fixe PKCS#12 ; toujours incrémenter `versionCode`.

### Protocole « sauvegarde de transfert »
1. Mettre à jour `.handoff/STATE.md`.
2. Créer ou mettre à jour `.handoff/sessions/YYYY-MM-DD_session-XX.md`.
3. Mettre à jour `docs/SPEC.md` si le cahier des charges a évolué.
4. Copier dans `.handoff/skills/` toute nouvelle skill ou règle spécifique au projet.
5. Exécuter `.\.handoff\scripts\save-handoff.ps1 -Push` (ajouter `-IncludeCode` si le code ou la CI a changé ; liste blanche + garde-fou anti-secrets).

## 5. État actuel & prochaine étape (`v1.2` — 30/12/2026)
- **Version publiée** : **`v1.2`** (`versionCode = 4`, `https://github.com/goulvant/CamSync/releases/tag/v1.2`) avec **`CamSync.apk`** signé (clé fixe PKCS#12, sauvegardée dans un coffre-fort hors ligne), `CamSync.apk.sha256` et **`Notice_CamSync_v1.1.1.pdf`** ; dépôt **public**.
- **Durcissement sécurité terminé (`main` + `v1.2`)** : remédiation complète de l’audit DSH (purge historique Git `3B`, CI/CD fail-closed + environnement `release` `2B`, `gradle/verification-metadata.xml` SHA-256, Kotlin `2.4.21` / AGP `8.13.2` / Gradle `8.14.9` `1A`, `APP-01..04`, `SECURITY.md`, rulesets GitHub).
- **Prochaine étape** :
  - Poursuivre les tests terrain de `CamSync.apk` (`v1.2`) et examiner les PR Dependabot compatibles.
