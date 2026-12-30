![CamSync — Clap numérique FPV](docs/assets/camsync-banner.jpg)

# Notice d’utilisation — CamSync v1.1.1

*Application Android autonome de clap de cinéma numérique pour pilotes FPV.*

- **Télécharger l’application** : [`CamSync.apk` (dernière release)](https://github.com/goulvant/CamSync/releases/latest)
- **Notice imprimable (PDF)** : [`docs/Notice_CamSync_v1.1.1.pdf`](docs/Notice_CamSync_v1.1.1.pdf) *(également jointe dans la section Assets de la release)*

| Caractéristique | Détail |
| :--- | :--- |
| **Plateforme** | Android 10+ (API 29 à 35) |
| **Fonctionnement** | **100 % hors-ligne** (aucun réseau requis) |
| **Permissions demandées** | **Aucune** par l’app *(ni Internet, ni micro, ni caméra, ni localisation ; seule une permission interne AndroidX de niveau signature est ajoutée automatiquement)* |
| **Modèle** | Gratuit, sans publicité, sans compte |
| **Code source** | Public sur [github.com/goulvant/CamSync](https://github.com/goulvant/CamSync) |

---

## 1. Pourquoi CamSync ?

En vol FPV, on filme souvent avec deux caméras aux caractéristiques très différentes :
- **La caméra FPV** : généralement en **100 fps**, souvent **sans piste audio exploitable**.
- **L’action-cam** : en **30, 60, 100 ou 120 fps**, montée sur le drone **ou posée au sol pour du B-roll**.

Au montage, la synchronisation devient vite pénible :
- Un **clap manuel** est parfois flou en plein soleil (filtre ND) ou difficile à voir quand l’action-cam est loin au sol.
- La **synchronisation par le mouvement / gyro** est impossible dès que l’action-cam reste au sol.
- Un **timecode matériel pro** n’est pas compatible nativement avec les systèmes FPV.
- Sur les longs plans, les horloges internes des deux caméras peuvent légèrement dériver (*clock drift*).

**CamSync** règle le problème avec un **clap numérique visuel et sonore** calibré sur la cadence réelle de l’action-cam et sur la fréquence exacte de l’écran du téléphone.

---

## 2. Installation sur Android

1. Depuis ton téléphone Android (**Android 10 ou plus récent**), ouvre la page des versions :  
   **https://github.com/goulvant/CamSync/releases/latest**
2. Télécharge le fichier **`CamSync.apk`** dans la section *Assets*.
3. Ouvre le fichier téléchargé depuis les notifications ou l’application *Fichiers*.
4. Si Android te le demande, autorise **« Installer des applis inconnues »** pour ton navigateur ou ton gestionnaire de fichiers.
5. Valide l’installation, puis lance **CamSync**.

> [!NOTE]
> **Google Play Protect & confidentialité**  
> Il est normal qu’Android affiche un avertissement **Play Protect** lors de l’installation d’un APK téléchargé hors du Play Store. **CamSync** est totalement hors-ligne, son fichier `AndroidManifest.xml` ne demande **aucune permission sensible** (pas même l’accès à Internet ; seule la permission interne de niveau signature `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` est ajoutée automatiquement par AndroidX) et tout son code source est consultable publiquement sur GitHub. Voir [`SECURITY.md`](SECURITY.md) pour vérifier l’empreinte SHA-256 du certificat de signature.

---

## 3. Découverte de l’interface

### Barre supérieure
- **Logo et titre `CamSync`**.
- **Badge du style actif** (`IMAX 3D`, `Cinéma classique` ou `Moderne / épuré`).
- **Logo pilote RanxFPV**.
- **Icône Paramètres** (roue dentée) en haut à droite.

### Orientation adaptative
L’application s’adapte automatiquement à la rotation du téléphone :
- **Mode portrait** : lecture verticale empilée, pratique pour préparer le clap à une main.
- **Mode paysage** : disposition optimisée en **2 colonnes** (ardoise de vol à gauche, contrôles et bouton de clap à droite), idéale face aux caméras.

### Ardoise de vol (écran d’accueil)
Affichée par défaut sur l’écran principal (désactivable dans les Paramètres pour passer en **mode clap rapide**) :
- **Date (`dd/MM/yyyy`)** et **heure (`HH:mm:ss`)** automatiques en direct.
- **Compteur `VIDÉO #01`** avec boutons **`-`** et **`+`** pour incrémenter en un geste entre deux LiPos ou deux prises.
- **Champs haute lisibilité** :
  - **Lieu / Spot**
  - **Drone / Quad**
  - **Pilote**
  - **Remarques** *(affiché uniquement si le champ est renseigné)*
- **Bouton `Modifier les infos`** : ouvre un formulaire d’édition fluide (compatible saisie rapide / GBoard) ; valide avec **`Terminer`** pour sauvegarder automatiquement tes infos d’une session à l’autre.

> [!TIP]
> **Mode clap rapide**  
> Si tu désactives *« Afficher les infos sur l’écran d’accueil »* dans les Paramètres, l’accueil se recentre uniquement sur les contrôles (FPS, délai) et le gros bouton **`LANCER LE CLAP`**.

### Carte Contrôles
- **Cadence Action-cam** (menu déroulant mémorisé) : **`30 fps`**, **`60 fps`** *(défaut)*, **`100 fps`** ou **`120 fps`**.
- **Lecture technique en direct** : affiche le calcul réel appliqué à ton écran, par exemple :  
  `Écran : 120 Hz → 4 img (33.3 ms)`
- **Délai avant départ** (raccourcis rapides) : **`0 s`**, **`2 s`**, **`3 s`**, **`5 s`**.

### Déclenchement & annulation
- **Déclencher le clap** :
  - appui sur le gros bouton **`LANCER LE CLAP`**, **ou**
  - appui sur la touche physique **`Volume +`** ou **`Volume -`** *(désactivable dans les Paramètres — très pratique avec des gants ou le masque FPV sur la tête)*.
- **Annuler instantanément à tout moment** :
  - toucher l’écran,
  - appuyer sur le bouton **Retour** d’Android,
  - appuyer de nouveau sur une touche **Volume**,
  - ou passer l’application en arrière-plan.

---

## 4. Déroulé d’une séquence de clap

Pendant toute la séquence, CamSync passe automatiquement en **plein écran immersif** (barres système masquées), applique la luminosité configurée et verrouille la fréquence d’écran la plus adaptée.

```mermaid
flowchart LR
    A["Délai (0 / 2 / 3 / 5 s)"] --> B["Ardoise Info AVANT (1–5 s)"]
    B --> C["3 - 2 - 1 (3 s)"]
    C --> D["2 frames noires"]
    D --> E["2 frames blanches + BIP"]
    E --> F["5 frames noires"]
    F --> G["Ardoise Info APRÈS (1–5 s)"]
    G --> H["Retour accueil"]
```

1. **Délai avant départ** *(optionnel : `0 / 2 / 3 / 5 s`)* : affiche `DÉPART DANS X s` pour te laisser le temps de placer le téléphone devant les caméras.
2. **Ardoise Info plein écran AVANT** *(activée par défaut : `2 s`, réglable de `1` à `5 s`)* : affiche en grand `VIDÉO #XX`, `CAMSYNC · XX FPS`, **l’horloge temps réel** (rafraîchie toutes les `100 ms`), la date, le Lieu, le Drone, le Pilote et les Remarques.
3. **Compte à rebours `3 – 2 – 1`** *(1 seconde par chiffre)* selon le style choisi :
   - **IMAX 3D** *(par défaut)* : chiffres 3D extrudés en perspective qui avancent vers l’écran, halo bleu, flux de particules lumineuses et flare anamorphique.
   - **Cinéma classique** : réticule SMPTE, double cercle concentrique, balayage radar (1 tour/s) et grand chiffre blanc.
   - **Moderne / épuré** : grand chiffre haute lisibilité et anneau de progression cyan fluide sur fond noir OLED.
4. **2 frames caméra noires** *(séparation franche avant le flash)*.
5. **2 frames caméra blanches + bip audio sinusoïdal** : le bip dure **uniquement sur ces 2 frames blanches**, généré en PCM mono 48 kHz faible latence via `AudioTrack` (avec micro-fondu de `1 ms` pour éviter tout « poc » parasite).
6. **5 frames caméra noires** *(séparation franche après le flash)*.
7. **Ardoise Info plein écran APRÈS** *(activée par défaut : `2 s`, réglable de `1` à `5 s`, horloge temps réel)*.
8. **Retour automatique** à l’écran d’accueil (restauration immédiate des barres système, de la luminosité et de la fréquence d’écran).

---

## 5. Tous les paramètres détaillés

Accessibles via la roue dentée en haut à droite :

| Section | Paramètre | Valeur par défaut | Options / plage |
| :--- | :--- | :--- | :--- |
| **Style du compte à rebours (3 - 2 - 1)** | Style visuel | **IMAX 3D** | `IMAX 3D`, `Cinéma classique`, `Moderne / épuré` |
| **Ardoise Info** | Avant le clap | **Activé · 2 s** | Case à cocher + durée `1 à 5 s` |
| **Ardoise Info** | Après le clap | **Activé · 2 s** | Case à cocher + durée `1 à 5 s` |
| **Écran & Affichage** | Afficher les infos sur l’écran d’accueil | **Activé** | On / Off (Off = mode clap rapide) |
| **Écran & Affichage** | Luminosité personnalisée pendant le clap | **Activé · 100 %** | On / Off + curseur `20 à 100 %` |
| **Déclenchement** | Touche Volume physique | **Activé** | On / Off (`Volume +` / `Volume -`) |
| **Déclenchement** | Délai avant départ | **0 s (Aucun)** | `0 s`, `2 s`, `3 s`, `5 s` |
| **Audio & Synchronisation** | Fréquence du bip | **1000 Hz** | `500 à 4000 Hz` (pas de `100 Hz`) + bouton **Tester le bip** |
| **Audio & Synchronisation** | Compensation latence audio | **0 ms** | `-100 à +100 ms` + boutons fins **`-1 ms`**, **`0 ms`**, **`+1 ms`** |

En bas de l’écran Paramètres figurent le lien cliquable vers la chaîne YouTube **RanxFPV** et le numéro de version exact installé (`CamSync v1.1.1`).

---

## 6. Utilisation terrain & synchronisation au montage

### Sur le terrain
1. Vérifie que la **Cadence Action-cam** sélectionnée correspond bien au réglage de ton action-cam (`30 / 60 / 100 / 120 fps`).
2. Mets le volume média du téléphone assez haut et **utilise toujours le haut-parleur du téléphone** *(jamais un casque ou une enceinte Bluetooth, dont la latence varie de 100 à 300 ms)*.
3. Lance l’enregistrement sur les deux caméras (FPV + action-cam).
4. Oriente l’écran du téléphone vers les deux objectifs et déclenche le clap (bouton **`LANCER LE CLAP`** ou touche **Volume**).
5. **Astuce anti-dérive (*clock drift*)** : pour un vol ou un plan B-roll long (plusieurs minutes), refais un second clap en fin de prise pour vérifier si les deux pistes ont dérivé.
6. Incrémente le compteur **`VIDÉO`** avec **`+`** avant la prise suivante.

### Dans ton logiciel de montage
*(DaVinci Resolve, Premiere Pro, Final Cut Pro, CapCut…)*
1. Importe les deux rushs (FPV et action-cam).
2. Repère l’**Ardoise Info** pour identifier immédiatement le n° de vidéo, le spot, le drone et l’heure exacte.
3. Avance **image par image** sur chaque piste jusqu’au **front montant (transition exacte Noir → Blanc)** du flash blanc.
4. Aligne les deux fronts montants : tes deux caméras sont synchronisées !

### Calibrer la compensation de latence audio
1. Filme un clap avec ton action-cam (son activé, téléphone sur haut-parleur, sans Bluetooth).
2. Dans ton logiciel de montage, zoome sur les **2 frames blanches** et observe la forme d’onde du bip :
   - Si le bip démarre **APRÈS** le début du flash blanc *(cas le plus fréquent sur Android)* → règle une valeur **NÉGATIVE** (ex. **`-15 ms`**) pour déclencher le son plus tôt.
   - Si le bip démarre **AVANT** le flash blanc → règle une valeur **POSITIVE** (ex. **`+10 ms`**).
3. Ajuste au besoin par pas de **`-1 ms` / `+1 ms`** et vérifie sur un nouveau clap.

> [!NOTE]
> **Référence absolue de synchro**  
> Même si l’offset audio n’est pas calibré sur un téléphone, le **flash visuel (transition Noir → Blanc)** reste la référence absolue entre la caméra FPV et l’action-cam.

---

## 7. Précision technique (FPS / Hz & écrans LTPO)

CamSync pilote la séquence via **`Choreographer`** (comptage des *vsync* réels de l’écran, jamais d’un simple timer approximatif).  
Sur les écrans à fréquence variable (LTPO), l’application demande à Android de se verrouiller pendant le clap sur la **fréquence fixe la plus élevée** compatible et multiple de la cible (**`120 Hz` > `90 Hz` > `60 Hz`**).

Formule appliquée (arrondi au supérieur `ceil` pour garantir qu’aucune frame ne soit ratée par la caméra) :

$$\text{nbFramesEcran} = \left\lceil \frac{2000}{\text{actionCamFps}} \times \frac{\text{screenHz}}{1000} \right\rceil$$

| Cadence Action-cam | Durée cible (2 frames) | Écran 60 Hz | Écran 90 Hz | Écran 120 Hz |
| :--- | :--- | :--- | :--- | :--- |
| **30 fps** | 66,67 ms | 4 img (66,7 ms) | 6 img (66,7 ms) | 8 img (66,7 ms) |
| **60 fps** | 33,33 ms | 2 img (33,3 ms) | 3 img (33,3 ms) | 4 img (33,3 ms) |
| **100 fps** | 20,00 ms | 2 img (33,3 ms) | 2 img (22,2 ms) | 3 img (25,0 ms) |
| **120 fps** | 16,67 ms | 1 img (16,7 ms) | 2 img (22,2 ms) | 2 img (16,7 ms) |

*(La même formule est appliquée aux **5 frames noires finales** en remplaçant `2000` par `5000`.)*

---

<div align="center">

<img src="docs/assets/ranxfpv-logo.png" alt="Logo pilote RanxFPV" width="170" />

**Auteur : RanxFPV**  
[YouTube @RanxFPV](https://www.youtube.com/@RanxFPV) · [Dépôt GitHub CamSync](https://github.com/goulvant/CamSync)  
*CamSync v1.1.1*

</div>
