# CamSync

Application Android autonome de **clap numérique FPV** pour synchroniser facilement une caméra FPV (100 fps) et une action-cam (30 / 60 / 100 / 120 fps, embarquée ou en B-roll au sol).

## Stack technique
- **Kotlin** + **Jetpack Compose** (Android natif, 100 % hors-ligne, zéro pub, zéro compte)
- **AudioTrack** bas niveau (mode faible latence) pour un bip propre synchronisé avec le flash blanc
- **Choreographer** + verrouillage de fréquence d’écran (support écrans 60 / 90 / 120 Hz / LTPO)

## Documentation & Continuité multi-PC
- [Cahier des charges](docs/SPEC.md)
- [État du projet & reprise sur un autre PC](.handoff/STATE.md)
- [Guide de transfert / reprise](.handoff/README.md)
- [Instructions agent projet](AGENTS.md)
