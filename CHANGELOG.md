# Historique de Starling

## 0.1.0 — en préparation

- Initialisation du projet Forge 47.4.0 pour Minecraft 1.20.1 avec Java 17 et le wrapper Gradle 8.8.
- Ajout du registre différé de l’onglet Starling, des traductions française et anglaise, de l’icône et de l’entrée temporaires vanilla.
- Ajout des instructions permanentes, de la documentation de reprise, des propositions et du schéma de vérification.
- Compilation bloquée à la résolution de ForgeGradle. Aucune validation en jeu.

## BattlePass — travail non publié en version jouable

- Ajout des classes métier, de l’intégration Forge, des écrans, du catalogue BattlePass et de ressources originales.
- Ajout des contrôles autonomes, des aperçus et de la documentation. Aucune modification du code initial.
- Compilation du mod bloquée pendant la résolution de ForgeGradle. Validation Minecraft en attente.

## 0.1.0 — correction du registre de structures

- Accès au registre via le monde serveur du joueur, compatible avec Forge 47.4.0 et Minecraft 1.20.1.
- Première compilation réussie du JAR, détection d’un village en solo et vérification de la progression après reconnexion.
- Ajout des captures F2 et actualisation de la transmission. Serveur dédié en attente de l’EULA.

### Refonte des interfaces BattlePass

- Nouvelle présentation des parcours, états des cases, achats et tableau de bord administrateur.
- Catalogue interactif de 50 objets avec accès aux collections. Nouvelle iconographie, textures d’inventaire et faces des huit blocs, cadres, illustrations et police bitmap.
- Libellés français et anglais. Aucun changement de registre, de sauvegarde ou de protocole réseau.

## Citadelle du Néant — version de développement

- Nouvelle dimension et forteresse à l’origine du monde, avec 15 zones et 25 salles secrètes. Export NBT par module et manifeste de placement.
- Ajout des registres, modèles, ressources et traductions pour 52 blocs, 50 objets, 12 PNJ, 18 adversaires et deux enchantements de Morvanna.
- Ajout de l’écran Citadelle, du HUD, des voyages, services, quêtes, combats, récompenses personnelles, classements, événements et commandes. Registre de progression indépendant par UUID.
- Intégration de 15 missions au BattlePass et récupération des récompenses par emplacement, avec conservation des clés de lots historiques. Détail des lots, filtres et compteur.
- Correction pendant les essais de la propriété d’axe héritée d’un tronc, des barres de boss persistantes, de la découverte à la livraison, de la réouverture tardive des écrans et de la mise à niveau de Solidité.
- [Guide](CITADELLE_DU_NEANT.md), [tests et limites](TEST_REPORT.md), [captures F2](docs/VISUAL_REFERENCE.md#citadelle-du-néant--captures-f2). La validation multijoueur et l’équilibrage restent ouverts.
