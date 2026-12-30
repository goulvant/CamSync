# Suivi du projet — CamSync

- **Dépôt GitHub** : `https://github.com/goulvant/CamSync` (public, branche `main`)
- **Version actuelle** : `v1.2` (`versionCode = 4`)
- **Package Android** : `com.goulvant.camsync` (APK distribuable : `CamSync.apk`, signé avec clé fixe PKCS#12)
- **Dernière mise à jour** : 2026-12-30 (Session 04 — Durcissement sécurité complet & Release `v1.2`)

---

## 1. Résumé de la conversation & historique des évolutions

### Session 01 — 19/12/2026 (Cadrage, environnement & continuité multi-PC)
- Validation de la pertinence du clap numérique visuel + sonore pour synchroniser une **caméra FPV (100 fps, sans audio fiable)** et une **action-cam (30 / 60 / 100 / 120 fps, drone ou B-roll au sol)**.
- **Analyse technique & alternatives écartées** :
  - La différence de FPS (100 vs 30/60) n’induit pas de dérive à elle seule : les vrais enjeux sont **l’absence d’audio exploitable sur la caméra FPV** et la **dérive d’horloge (*clock drift*)** sur les longs plans (un clap de début + optionnellement de fin permet de la corriger).
  - *Clap physique (mains / bâton)* : sujet au flou de mouvement avec filtre ND en plein soleil et difficile si l’action-cam est loin au sol.
  - *Synchro gyro / mouvement* : fonctionne uniquement si l’action-cam est embarquée sur le drone (**impossible pour du B-roll au sol**).
  - *Timecode pro (ex. Tentacle Sync)* : non supporté nativement par les air units FPV.
  - *Phase / genlock* : impossible entre le téléphone et les caméras, mais le **front montant (Noir → Blanc)** garantit une synchro fiable dès lors que le flash dure au moins 2 frames de la caméra la plus lente.
  - *Latence audio Android* : le haut-parleur a souvent **30–80 ms** de décalage par rapport à l’écran ; le **flash visuel** reste la référence absolue entre FPV et action-cam.
- Définition de la séquence de clap de base (`données de base → 3-2-1 THX → 2 noires → 2 blanches + bip uniquement sur ces 2 frames → 5 noires → retour`), du menu déroulant `30 / 60 / 100 / 120 fps` et du pilotage temps réel par `Choreographer` (*vsync*, verrouillage LTPO 120 / 90 / 60 Hz, arrondi `ceil`) + `AudioTrack` faible latence.
- **Environnement PC principal (initialisation)** :
  - Git `2.56.1.windows.2` GitHub CLI (`gh`) installé via `winget` et authentifié sur le compte `goulvant`.
  - Création du dépôt GitHub privé `https://github.com/goulvant/CamSync` (branche `main`), mise en place du système `.handoff/` (`save-handoff.ps1` / `restore-handoff.ps1`, `STATE.md`, `PROMPTS.md`, `AGENTS.md`, `docs/SPEC.md`), premier commit `ea76a95` puis sauvegarde de transfert `967cf79`.
  - Génération d’un **tutoriel HTML autonome de reprise** : `%USERPROFILE%\Downloads\CamSync_Reprise_Autre_PC.html` (zéro dépendance externe, boutons *Copier* sur chaque commande et sur le prompt de reprise).
  - *Note* : le renommage automatique de la conversation via l’API interne Antigravity est bloqué par une règle de sécurité locale (à faire manuellement dans la barre latérale).

### Session 02 — 19–20/12/2026 (UI/UX, `v1.0.0` → `v1.1.0` → `v1.1.1`)
1. **Conception de l’interface et aperçus interactifs** :
   - Validation de l’orientation adaptative (portrait & paysage), des champs d’information, du déclenchement (bouton tactile + touche Volume + délai optionnel) et des paramètres.
   - Comparaison interactive des styles de compte à rebours : **Cinéma classique** et **Moderne / épuré** conservés ; **Minimaliste pur** écarté ; création et validation du style **IMAX 3D** (chiffres 3D extrudés en perspective qui avancent vers l’écran) choisi **par défaut**.
2. **Génération du projet Android `v1.0.0` (`22c0a1e`)** :
   - Création de la structure Gradle Kotlin DSL + Jetpack Compose + moteur `Choreographer` / `AudioTrack` + persistance `Preferences DataStore` + tests unitaires.
   - Ajout du workflow **GitHub Actions** (`.github/workflows/build-apk.yml`) pour compiler les APK dans le cloud (Java/SDK Android non installés sur le PC).
3. **Retours du premier test téléphone & `v1.1.0` (`1d6193e`)** :
   - **Nom de l’APK** : artefact renommé en **`CamSync.apk`** (et `CamSync-debug.apk`).
   - **Clavier GBoard** : correction du saut de curseur et des lettres perdues en passant le formulaire d’édition sur un **état local synchrone** (sauvegarde à la validation/fermeture).
   - **Libellé `VOL` → `VIDÉO`** : renommé partout pour éviter toute confusion avec le volume.
   - **Ardoise Info plein écran** : ajoutée **2 s avant** le `3-2-1` et **2 s après** les 5 frames noires par défaut, avec section **« Ardoise Info »** dans les Paramètres (case à cocher + menu déroulant `1–5 s` pour Avant et pour Après).
   - **Nouvelle icône CamSync** : création de l’icône **Biohazard + Objectif Caméra +75 % & REC** dans la palette et les textures exactes du logo pilote **RanxFPV** (acier bleu brossé, carbone, circuits argentés, rouge cramoisi).
   - **Branding RanxFPV** : logo pilote centré dans la barre d’entête d’accueil (sans augmenter sa hauteur) et ajouté en petit tout en bas des Paramètres (hors cadre) avec lien cliquable vers YouTube (`https://www.youtube.com/@RanxFPV`) + numéro de version dynamique.
4. **Correctif `v1.1.1` (`10a2ceb`) & clarifications** :
   - **Horloge temps réel sur l’Ardoise Info** : correction de l’heure figée (rafraîchissement toutes les `100 ms` pendant toute la durée de l’ardoise avant et après le clap).
   - **Google Play Protect** : comportement normal pour un APK hors Play Store ; l’app est 100 % hors-ligne et sans aucune permission sensible.
   - **Clé de signature & Play Store** : conservation de la clé variable pendant les tests/affinage ; passage prévu en clé fixe lors de la première version publiée *(finalisé en **PKCS#12** lors de la Session 03)*.
5. **Sauvegarde de transfert (`cba0cf9`), création du skill `camsync` (`ef20a09`) & consolidation `suivi.md` (25–28/12/2026)** :
   - **25/12/2026** — Création du skill **`camsync`** aux deux emplacements (contenus strictement identiques) :
     - Skill personnel global (synchronisé automatiquement dans le dépôt privé de skills) : `<dossier-skills-personnel>/camsync/SKILL.md`.
     - Copie dans le dépôt projet : `.handoff/skills/camsync/SKILL.md`.
   - Détection de l’avance de `origin/main` (4 commits de la Session 02 jusqu’à `cba0cf9`) → `git pull --rebase origin main`, mise à niveau des deux copies du skill sur l’état réel **`v1.1.1`**, puis push propre (`ef20a09`).
   - **28/12/2026** — Vérification complète Git local vs GitHub (`ac15a86`), rapatriement de `suivi.md` (`git pull --ff-only origin main`), vérification d’identité des deux copies de `SKILL.md` (seules les fins de ligne LF/CRLF différaient), puis enrichissement de `suivi.md` avec l’historique et l’environnement du PC principal (`e7ef8c9`).

### Session 03 — 28/12/2026 (Release publique `v1.1.1`, clé fixe, notice & PDF)
1. **Clé de signature fixe & confidentialité (`638c4f4`)** :
   - Génération d’un keystore **PKCS#12** dédié (`camsync`, RSA 2048, validité 10 000 jours / ~27 ans), stocké hors dépôt et sauvegardé dans un coffre-fort hors ligne.
   - Injection dans les **GitHub Actions Secrets** (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`).
   - Mise à jour de `app/build.gradle.kts` et `.github/workflows/build-apk.yml` (décodage temporaire dans `$RUNNER_TEMP`, signature release, vérification `apksigner`, suppression en fin de job) — build CI **`52208736687`** vert.
   - Nettoyage de tous les chemins locaux personnels dans les fichiers du dépôt public.
2. **Publication de la Release `v1.1.1` & passage en public** :
   - Création de la **GitHub Release `v1.1.1`** avec **`CamSync.apk`** signé (3,17 Mo).
   - Passage du dépôt `https://github.com/goulvant/CamSync` en **`PUBLIC`** et ajout de la description du dépôt.
3. **Nouveaux assets visuels, notice d’utilisation & PDF (`332cc26`)** :
   - Intégration des nouveaux assets dans `docs/assets/` : `camsync-banner.jpg` (Logo + Titre), `camsync-title.jpg` (Titre seul) et `ranxfpv-logo.png` (Logo pilote).
   - Rédaction et validation de la **notice d’utilisation complète** (installation, interface, séquence de clap, paramètres, terrain & montage, calibration latence audio, tableau FPS/Hz, signature **RanxFPV** en pied de page).
   - Remplacement de **`README.md`** par cette notice.
   - Génération et vérification visuelle page par page du PDF **`docs/Notice_CamSync_v1.1.1.pdf`** (3 pages A4, 836 Ko), puis ajout à la **Release `v1.1.1`** aux côtés de `CamSync.apk`.

### Session 04 — 30/12/2026 (Remédiation complète de l’audit de sécurité DSH)
- **Confidentialité & historique Git (`3B` / `REPO-02`)** : purge complète des adresses e-mail personnelles/pro, chemins locaux et mentions d’outils privés dans l’historique Git (`git-filter-repo`), passage à l’identité publique `RanxFPV` (`users.noreply.github.com`), ajout de `restore-handoff.ps1 -SyncRewrittenHistory` pour réaligner le PC portable.
- **Sécurité dépôt & scripts (`REPO-01`)** : exclusions étendues dans `.gitignore` (`*.p12`, `*.pfx`, `*.pem`, `*.key`, `.env*`, `secrets/`, `credentials*`, `/dist/`), liste blanche et scanner anti-secrets bloquant dans `save-handoff.ps1` (push explicite via `-Push`).
- **CI/CD fail-closed & supply chain (`CI-01`, `CI-02`, `CI-03`, `CI-04`, `CI-05`, `CI-06`, `CI-07`)** :
  - Suppression du fallback debug sur `release`, verrou `CAMSYNC_REQUIRE_RELEASE_SIGNING=true`, vérification obligatoire d’empreinte SHA-256 `apksigner` et de permissions `aapt2`.
  - Séparation en 2 jobs (`verify` sans secrets sur `main`/PR, `release` uniquement sur tags `v*` dans l’environnement protégé GitHub `release`, sans artefact debug).
  - Épinglage par SHA de toutes les actions GitHub, ajout de `.github/dependabot.yml`, bloc `permissions: contents: read`.
  - Montée ciblée (`1A`) : **Kotlin `2.4.21`** (corrige `CVE-2026-53914`), **AGP `8.13.2`**, **Gradle `8.14.9`** (SHA-256 épinglé).
- **Durcissement Android (`APP-01` à `APP-04`)** : `allowBackup="false"` + règles d’exclusion cloud/D2D, bornage & assainissement des champs Ardoise Info / délai / numéro de vidéo + tests unitaires, protection complète d’`AudioTrack` (flash visuel conservé en mode dégradé), gestion `IOException` sur `DataStore` avec `Snackbar`.
- **Gouvernance & documentation (`DOC-01`)** : ajout de `SECURITY.md`, mise à jour de `README.md` / `STATE.md` / `SPEC.md`, activation de secret scanning, push protection, Dependabot, private vulnerability reporting, migration des 4 secrets vers `environment: release` et rulesets `protect-main` / `protect-release-tags`.
- **Intégrité Gradle & Release `v1.2`** : ajout de `gradle/verification-metadata.xml` (442 composants / 757 empreintes SHA-256), passage en **`v1.2` (`versionCode = 4`)** et publication de la GitHub Release `v1.2` (`- Bug Fix` / `- Minor Security Update`).

---

## 2. Décisions prises

| Sujet | Décision validée |
| :--- | :--- |
| **Plateforme** | **Android uniquement** (`minSdk 29` / Android 10+, `targetSdk 35`, `compileSdk 35`). Pas de portage iOS (coût Apple Developer 99 \$/an et contrainte de distribution). |
| **Autonomie / Confidentialité** | 100 % hors-ligne, aucune pub, aucun compte, **aucune permission Internet**. |
| **Orientation** | Adaptative (**portrait et paysage** selon la rotation du téléphone). |
| **Champs de l’ardoise** | Date & Heure automatiques (temps réel), **N° de `VIDÉO`** (avec boutons `-` / `+1`), Lieu / Spot, Drone / Quad, Pilote, Remarques / Notes libres. |
| **Ardoise Info** | Affichée **2 s avant** le compte à rebours et **2 s après** les 5 frames noires par défaut ; configurable séparément (case à cocher + durée `1–5 s`). |
| **Séquence de clap** | `[Délai optionnel]` → `[Ardoise Info avant]` → `3 - 2 - 1` → **2 frames noires** → **2 frames blanches + bip uniquement sur ces 2 frames** → **5 frames noires** → `[Ardoise Info après]` → retour accueil. |
| **Styles `3 - 2 - 1`** | **IMAX 3D** *(par défaut)*, **Cinéma classique**, **Moderne / épuré** (sélectionnables dans les Paramètres). |
| **Cadence action-cam** | Menu déroulant mémorisé : **`30`**, **`60`**, **`100`**, **`120` fps**. |
| **Déclenchement** | Bouton tactile principal + **touche Volume physique** (`Volume +` / `Volume -`) + délai optionnel avant départ (`0 / 2 / 3 / 5 s`). |
| **Luminosité** | `100 %` forcée pendant le clap par défaut, paramétrable (`20–100 %` ou luminosité système). |
| **Audio & synchronisation** | `AudioTrack` faible latence, **`1000 Hz`** par défaut (`500–4000 Hz` + bouton test), compensation de latence audio **`0 ms`** par défaut (`-100` à `+100 ms`) avec guide de calibration intégré. |
| **Identité visuelle** | Icône **Biohazard + Objectif +75 % & REC** (palette RanxFPV) ; logo **RanxFPV** dans l’entête d’accueil et en pied de page cliquable YouTube dans les Paramètres + `vX.Y.Z`. |
| **Signature & distribution** | **Clé fixe PKCS#12** (`camsync`, RSA 2048, ~27 ans) injectée via GitHub Actions Secrets (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`) et sauvegardée hors dépôt. **GitHub Release `v1.1.1`** publiée avec `CamSync.apk` signé ; dépôt **public**. Google Play Store envisageable plus tard (compte 25 \$ à vie, format `.aab`, test fermé 12 testeurs / 14 jours). |

---

## 3. Structure du logiciel

### Stack technique
- **Langage** : Kotlin `2.1.0`
- **UI** : Jetpack Compose (Material 3, BOM `2024.12.01`)
- **Build** : Gradle `8.11.1` (Kotlin DSL), AGP `8.7.3`, JDK 17
- **Persistance** : `Preferences DataStore` (`1.1.1`)
- **Synchronisation écran / audio** : `Choreographer` (*vsync*), `preferredDisplayModeId` / `preferredRefreshRate` (LTPO), `AudioTrack` (`MODE_STATIC`, `PERFORMANCE_MODE_LOW_LATENCY`, PCM mono 48 kHz)
- **Formule de durée d’affichage** (arrondi au supérieur `ceil`) :
  - `nbFramesEcran = ceil((nbFramesCamera * screenHz) / actionCamFps - 1e-6)`
  - Priorité de verrouillage : multiple exact le plus élevé (`120 Hz` > `90 Hz` > `60 Hz`).

### Arborescence du dépôt

```text
CamSync/
├── .github/workflows/
│   └── build-apk.yml                    # CI GitHub Actions : tests + build + upload CamSync.apk
├── .handoff/                            # Continuité multi-PC
│   ├── STATE.md                         # État exact du projet & décisions figées
│   ├── PROMPTS.md / README.md
│   ├── scripts/                         # save-handoff.ps1 & restore-handoff.ps1
│   ├── sessions/                        # session-01 (19/12), session-02 (20/12), session-03 (28/12)
│   └── skills/camsync/SKILL.md          # Skill projet CamSync synchronisé
├── docs/
│   ├── assets/                          # camsync-banner.jpg, camsync-title.jpg, ranxfpv-logo.png
│   ├── Notice_CamSync_v1.1.1.pdf        # Notice d’utilisation imprimable (3 pages A4, jointe à la Release)
│   └── SPEC.md                          # Cahier des charges complet
├── app/
│   ├── build.gradle.kts                 # Config Android (v1.1.1, versionCode 3, BuildConfig)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # Config écran & zéro permission Internet
│       │   ├── java/com/goulvant/camsync/
│       │   │   ├── MainActivity.kt              # Orchestration, plein écran immersif, touches Volume
│       │   │   ├── data/
│       │   │   │   ├── CamSyncModels.kt         # Enums & data classes (ActionCamFps, CountdownStyle, AppSettings, FlightInfo)
│       │   │   │   └── SettingsRepository.kt    # Persistance locale Preferences DataStore
│       │   │   ├── engine/
│       │   │   │   ├── ClapTimingCalculator.kt      # Calcul exact des frames écran (ceil) & choix Hz
│       │   │   │   ├── DisplayRefreshController.kt  # Verrouillage LTPO & luminosité temporaire
│       │   │   │   ├── LowLatencyBeepPlayer.kt      # Générateur PCM sinusoïdal AudioTrack (micro-fondu 1 ms)
│       │   │   │   └── ClapSequenceController.kt    # Machine à états temps réel pilotée par Choreographer
│       │   │   └── ui/
│       │   │       ├── theme/Theme.kt           # Thème sombre CamSync
│       │   │       ├── clap/CountdownCanvas.kt  # Ardoise Info temps réel + 3 styles (IMAX 3D, Classique, Moderne)
│       │   │       ├── home/HomeScreen.kt       # Accueil adaptatif, entête logos, saisie synchrone GBoard, bouton CLAP
│       │   │       └── settings/SettingsScreen.kt # Paramètres, Ardoise Info, audio + guide, footer RanxFPV YouTube
│       │   └── res/
│       │       ├── drawable-nodpi/              # ic_camsync_logo.png, ic_launcher_foreground_img.png, ic_ranxfpv_logo.png
│       │       ├── mipmap-*/                    # Icônes d’application toutes densités + adaptatives v26
│       │       └── values/                      # strings.xml, themes.xml
│       └── test/java/com/goulvant/camsync/engine/
│           └── ClapTimingCalculatorTest.kt      # Tests unitaires de la matrice FPS / Hz
├── gradle/
│   ├── libs.versions.toml               # Catalogue des dépendances
│   └── wrapper/gradle-wrapper.properties
├── AGENTS.md                            # Règles projet & protocole sauvegarde de transfert
├── README.md                            # Notice d’utilisation complète CamSync v1.1.1
├── suivi.md                             # Ce document de suivi
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

---

## 4. État actuel & prochaines étapes

- **Fait** : `CamSync v1.1.1` publié en **GitHub Release** avec clé de signature fixe (`CamSync.apk`, keystore sauvegardé dans un coffre-fort hors ligne), **notice d’utilisation finale** (remplaçant `README.md` + PDF `docs/Notice_CamSync_v1.1.1.pdf` joint à la Release), nouveaux assets visuels (`docs/assets/camsync-banner.jpg`, `camsync-title.jpg`, `ranxfpv-logo.png`), dépôt passé en **public** avec description, chemins locaux retirés, skill `camsync` synchronisé.
- **À faire** :
  1. Poursuivre les tests terrain de `CamSync.apk` (`v1.1.1`) avec caméra FPV + action-cam et recueillir les retours des premiers testeurs.
  2. Affiner l’interface ou les réglages selon les retours terrain et publier `v1.1.2` / `v1.2.0` avec la même clé fixe.
