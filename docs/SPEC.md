# Cahier des charges — CamSync

## 1. Objectif
Application Android **totalement autonome** (distribuable sous forme d’APK entre amis), hors-ligne, sans pub ni compte, permettant de générer un **clap de cinéma numérique** visuel et sonore pour synchroniser :
- **Caméra FPV** (99,9 % du temps à **100 fps**, généralement sans audio exploitable)
- **Action-cam** (**30, 60, 100 ou 120 fps**, embarquée sur le drone ou posée au sol pour du B-roll)

## 2. Séquence de clap (cœur validé)
1. **Écran de données de base (optionnel)** :
   - Données récupérées automatiquement sur le téléphone : date, heure.
   - Données saisies par l’utilisateur : numéro de vol, lieu, etc. *(champs finaux à préciser lors de la phase Interface)*.
2. **Compte à rebours style cinéma / THX** : `3 – 2 – 1`
3. **Séquence de synchronisation** (calée sur la durée d’une frame du FPS choisi pour l’action-cam) :
   - **2 frames noires**
   - **2 frames blanches** synchronisées avec un **bip sonore** qui dure **uniquement sur ces 2 frames blanches**
   - **5 frames noires**
4. **Retour** à l’écran de données de base.

## 3. Choix du FPS de l’action-cam
- **Menu déroulant** sur l’écran de lancement avec 4 valeurs : **`30`**, **`60`**, **`100`**, **`120` fps**.
- Choix **mémorisé** d’une session à l’autre (`DataStore` / `SharedPreferences`).

## 4. Synchronisation avec la fréquence de l’écran & écrans LTPO
L’application lit la fréquence de rafraîchissement réelle de l’écran Android et pilote la séquence via **`Choreographer`** (comptage des *vsync* réels, pas de `delay()` approximatif).

### Verrouillage de fréquence (écrans variables / LTPO)
Pendant toute la durée du clap :
- L’app demande à Android (`preferredDisplayModeId` / `preferredRefreshRate`) la **fréquence fixe la plus élevée possible** qui soit un multiple exact du FPS cible (en pratique **120 Hz** si disponible, sinon **90 Hz**, sinon **60 Hz**).
- Après le retour à l’écran d’informations, la restriction peut être relâchée pour préserver la batterie.

### Calcul du nombre de frames écran (pour 2 frames cibles)
Formule (arrondi **au supérieur** pour ne jamais rater une frame sur la caméra) :

`nbFramesEcran = ceil((2000 / actionCamFps) * screenHz / 1000)`

| FPS Action-cam | Durée cible (2 frames) | Écran 60 Hz | Écran 90 Hz | Écran 120 Hz |
| :--- | :--- | :--- | :--- | :--- |
| **30 fps** | 66,67 ms | 4 img (66,67 ms) | 6 img (66,67 ms) | 8 img (66,67 ms) |
| **60 fps** | 33,33 ms | 2 img (33,33 ms) | 3 img (33,33 ms) | 4 img (33,33 ms) |
| **100 fps** | 20,00 ms | 2 img (33,33 ms) | 2 img (22,22 ms) | 3 img (25,00 ms) |
| **120 fps** | 16,67 ms | 1 img (16,67 ms) | 2 img (22,22 ms) | 2 img (16,67 ms) |

*(Même principe pour les 5 frames noires finales : `ceil((5000 / actionCamFps) * screenHz / 1000)`.)*

## 5. Audio bas niveau
- Utilisation de **`AudioTrack`** en mode faible latence (`PERFORMANCE_MODE_LOW_LATENCY`, PCM mono 48 kHz).
- Signal sinusoïdal (ex. 1 kHz, fréquence configurable plus tard si souhaité) généré à la volée, coupé proprement (passage à zéro / micro-fondu 1 ms) pour éviter tout « poc » parasite.
- Compensation de latence audio/vidéo optionnelle (en ms) à évaluer lors des tests terrain.

## 6. Architecture technique retenue
- Langage : **Kotlin**
- UI : **Jetpack Compose** (Material 3)
- Persistance locale : **SharedPreferences** ou **Preferences DataStore**
- Build : **Gradle (Kotlin DSL)**, APK autonome
- Dépendances réseau : **aucune** (100 % hors-ligne)

## 7. Interface utilisateur, déclenchement & réglages (validés)
- **Orientation** : adaptative (portrait et paysage selon la rotation du téléphone).
- **Écran principal / données de base** :
  - Champs : **Date & Heure automatiques**, **N° de VIDÉO** (avec boutons `-` / `+1`), **Lieu / Spot**, **Drone / Quad**, **Pilote**, **Remarques / Notes libres** (saisie locale synchrone compatible GBoard).
  - Barre supérieure : icône **CamSync** (biohazard + objectif +75 %) + nom + badge style + logo pilote **RanxFPV** centré + icône Paramètres.
  - **Ardoise Info plein écran** intégrée à la séquence de clap : affichée **2 s avant** le `3-2-1` et **2 s après** les 5 frames noires par défaut, avec **horloge temps réel** (chacune activable par case à cocher avec durée `1–5 s` dans les paramètres).
- **Déclenchement** :
  - **Bouton tactile** bien visible à l’écran.
  - **Touche Volume physique** (Volume + / Volume -) pour déclencher sans regarder ou avec des gants.
  - **Délai optionnel avant départ** (ex. `0 s`, `2 s`, `3 s`, `5 s`) configurable.
- **Styles du compte à rebours `3 - 2 - 1`** (sélectionnables dans les paramètres) :
  1. **IMAX 3D** *(par défaut)* : chiffres 3D extrudés en perspective qui avancent vers l’écran, halo bleu/cyan et flux lumineux.
  2. **Cinéma classique** : réticule SMPTE, double cercle concentrique, balayage radar (1 tour/s) et grand chiffre blanc.
  3. **Moderne / épuré** : grand chiffre haute lisibilité + anneau de progression fluide sur fond noir OLED.
- **Paramètres du logiciel** (tous persistés localement) :
  - **Luminosité pendant le clap** : `100 %` par défaut, paramétrable (curseur 20 %–100 % ou luminosité système).
  - **Écran de données avant/après le clap** : activé par défaut, paramétrable (on/off).
  - **Fréquence du bip** : `1000 Hz` par défaut (standard cinéma/broadcast), personnalisable (ex. `500`–`4000 Hz`).
  - **Compensation de latence audio** : `0 ms` par défaut, réglable (`-100 ms` à `+100 ms`) avec **explications et conseils de calibration** intégrés dans l’écran Paramètres.
  - **Pied de page Paramètres** : logo + lien cliquable **RanxFPV** vers YouTube (`https://www.youtube.com/@RanxFPV`) + numéro de version dynamique (`BuildConfig.VERSION_NAME`, actuellement `v1.1.1`).
- **Identité Android & Signature** :
  - APK distribuable : **`CamSync.apk`** (compilé automatiquement via GitHub Actions)
  - Signature : **clé fixe PKCS#12** (`CN=CamSync`, stockée dans l’environnement GitHub protégé `release` restreint aux tags `v*`, signature CI fail-closed avec vérification d’empreinte SHA-256 `apksigner` et contrôle `aapt2`).
  - Package : `com.goulvant.camsync`
  - `minSdk = 29` (Android 10+), `targetSdk = 35`, `compileSdk = 35`
  - Plateforme : Android uniquement (APK autonome gratuit).
