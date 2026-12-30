# Politique de sécurité — CamSync

## Modèle de sécurité

**CamSync** (`com.goulvant.camsync`) est une application Android **100 % hors-ligne** :
- Aucune permission `INTERNET`, aucun SDK publicitaire, aucune télémétrie, aucun compte utilisateur.
- Seule une permission technique interne de niveau signature (`com.goulvant.camsync.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`) est ajoutée automatiquement par AndroidX dans le manifeste fusionné.
- Les sauvegardes automatiques Cloud et transferts appareil-à-appareil sont désactivés pour le DataStore local (`camsync_prefs`).

## Vérifier l’authenticité de `CamSync.apk`

Les versions officielles publiées sur GitHub Releases sont signées de façon **fail-closed** en CI avec la clé fixe PKCS#12 du projet :

- **Sujet du certificat** : `C=FR, O=RanxFPV, OU=FPV, CN=CamSync`
- **Algorithme** : RSA 2048
- **Empreinte SHA-256 officielle du certificat** :
  `dd9832ae51df3e0e6990c2d01f676b8fa8a42d043892b99ddb607765cf3ebc7c`

Commande de vérification :

```bash
apksigner verify --print-certs CamSync.apk
```

Vérifier l’absence de permission réseau ou dangereuse :

```bash
aapt2 dump permissions CamSync.apk
```

## Signaler une vulnérabilité

Merci de **ne pas ouvrir d’issue publique** pour une faille de sécurité.
Utilisez le **signalement privé de vulnérabilité GitHub** (*Security → Report a vulnerability*) sur le dépôt `https://github.com/goulvant/CamSync`.
