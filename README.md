<div align="center">

# ⚡ La Papeterie — Electricity Age

**Produisez, stockez et distribuez de l’électricité avec des câbles, des générateurs et des machines intégrées à Create.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Create](https://img.shields.io/badge/Create-6.0.0%2B-8A5CF6)
![Java](https://img.shields.io/badge/Java-17-007396)
![Version](https://img.shields.io/badge/version-0.1.1-6C5CE7)

</div>

---

## Sommaire

- [Fonctionnalités](#-fonctionnalités)
- [Prérequis et installation](#-prérequis-et-installation)
- [Prise en main](#-prise-en-main)
- [Mesures et sécurité](#-mesures-et-sécurité)
- [Commandes et configuration](#-commandes-et-configuration)
- [Compiler depuis les sources](#-compiler-depuis-les-sources)
- [Mods de la suite La Papeterie](#-mods-de-la-suite-la-papeterie)
- [Crédits et licence](#-crédits-et-licence)

## ✨ Fonctionnalités

Le mod ajoute un réseau électrique simulé avec tension, courant, puissance, câblage et machines alimentées.

### Production et stockage
- **Dynamos Create** basse et moyenne tension : produisent de l’électricité à partir de l’énergie mécanique.
- **Générateurs à combustible** : fournissent de l’électricité en consommant du carburant lorsqu’ils alimentent effectivement le réseau.
- **Panneaux solaires** : leur production dépend de la visibilité du ciel et de son obscurcissement.
- **Batterie** : stocke l’énergie électrique et peut la restituer au réseau.

### Transport et utilisation
- Câbles de **basse tension (50 V)** et de **moyenne tension (200 V)**.
- Variantes de câbles fins pour les installations posées sur les surfaces.
- **Four électrique** alimenté par le réseau, avec traitement des recettes de cuisson vanilla.
- **Multimètre** pour mesurer la tension, le courant et la puissance sur les câbles et les machines.
- Onglet créatif dédié aux blocs et objets du mod.

## 📦 Prérequis et installation

| Composant | Version | Requis ? |
|---|---|---|
| Minecraft | 1.20.1 | Oui |
| Minecraft Forge | 47.x | Oui |
| [Create](https://www.curseforge.com/minecraft/mc-mods/create) | 6.0.0 ou plus récent | **Oui** |

1. Installez Create 6.x dans une instance Minecraft 1.20.1 avec Forge 47.x.
2. Téléchargez [`electricity-0.1.1.jar`](../../releases/latest) depuis les [Releases](../../releases).
3. Placez le JAR dans `mods/` du client et du serveur.
4. En multijoueur, installez des versions compatibles des dépendances des deux côtés.

## 🎮 Prise en main

1. Placez une dynamo Create ou un générateur pour produire de l’énergie.
2. Reliez la source, les câbles et les machines à alimenter avec les blocs électriques adaptés.
3. Ajoutez une batterie pour stocker l’énergie, selon votre installation.
4. Utilisez le **multimètre** sur un câble ou une machine pour relever les valeurs du réseau.
5. Consultez les interfaces des machines pour leurs états et options.

Les tensions nominales des câbles et des machines comptent : choisissez le réseau correspondant à votre installation.

## 🔌 Mesures et sécurité

- Les câbles sont conçus pour des niveaux de tension et courants maximum différents; respectez leurs valeurs nominales.
- Le multimètre affiche notamment tension, courant et puissance; sur un câble, il permet également de consulter sa limite de courant et son échauffement.
- Une surtension importante et persistante peut déclencher la logique de protection des nœuds électriques. Prenez en compte les valeurs du réseau lorsque vous raccordez vos machines.

## 💬 Commandes et configuration

Aucune commande ou configuration dédiée n’est déclarée par Electricity Age. Les blocs, les câbles, le multimètre et les interfaces des machines sont les outils de gestion du réseau.

## 🛠️ Compiler depuis les sources

Prérequis : **JDK 17**.

```bash
# Windows
./gradlew.bat build

# Linux / macOS
./gradlew build
```

Le JAR est généré dans `build/libs/`.

## 🧩 Mods de la suite La Papeterie

La Papeterie est une suite de mods développée par **Bready**, en collaboration avec **Yahiito**. Les projets sont indépendants; consultez chaque dépôt pour connaître ses dépendances.

| Mod | Auteur | Description |
|---|---|---|
| [Économie](https://github.com/Yahiito/LaPapeterie-Economie) | Yahiito | Euros, comptes bancaires, cartes bancaires et distributeurs. |
| [Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, amendes et cartes grises. |
| [NoCraft](https://github.com/Yahiito/LaPapeterie-NoCraft) | Yahiito | Désactivation des recettes de craft en jeu, par recette ou par mod. |
| [EssentialsX](https://github.com/Yahiito/LaPapeterie-EssentialsX) | Yahiito | Commandes essentielles (téléportation, admin, chat, modération) avec rôles et permissions. |
| [WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |
| [ArchitectureCraft](https://github.com/Bready214/LaPapeterie-ArchitectureCraft) | Bready | Formes et éléments de construction architecturale. |
| [Casino](https://github.com/Bready214/LaPapeterie-Casino) | Bready | Jetons de casino et caisse de change pour MineVegas Casino. |
| [CinemaTV](https://github.com/Bready214/LaPapeterie-CinemaTV) | Bready | Écrans, médias et équipements de cinéma. |
| [ColonyLife](https://github.com/Bready214/LaPapeterie-ColonyLife) | Bready | Des citoyens MineColonies avec mémoire et interactions. |
| [Electricity Age](https://github.com/Bready214/LaPapeterie-Electricity) | Bready | Réseaux et machines électriques pour Create. |
| [FlenixRoads](https://github.com/Bready214/LaPapeterie-FlenixRoads) | Bready | Routes et marquages routiers. |
| [Malisis’ Doors](https://github.com/Bready214/LaPapeterie-MalisisDoors) | Bready | Portage 1.20.1 de portes et mécanismes animés. |
| [MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) | Bready | Téléphone, applications et services en jeu. |
| [PersoManager](https://github.com/Bready214/LaPapeterie-PersoManager) | Bready | Création et personnalisation du personnage. |
| [EarthHudFix](https://github.com/Bready214/LaPapeterie-EarthHudFix) | Bready | Correctif client des lignes de debug d’Earth Platform. |

## 📄 Crédits et licence

Recréation 1.20.1 inspirée d’**Electrical Age**. Licence indiquée par le projet : **LGPL-3.0 pour le code** et **CC BY-NC-SA 3.0 pour les assets Electrical Age**. Consultez les fichiers de licence et crédits du dépôt avant toute redistribution ou réutilisation des ressources.
