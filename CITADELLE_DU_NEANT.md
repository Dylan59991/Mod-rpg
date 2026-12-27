# Citadelle du Néant • Guide de jeu

Version de développement pour Minecraft 1.20.1, Forge 47.4.0 et Java 17. Installer le même JAR sur le client et le serveur. Conserver une copie du monde avant de charger cette dimension expérimentale. Utiliser un monde de test pour les commandes d’administration.

![Aperçu du menu](docs/screenshots/void-citadel/apercu.png)

## Entrer et sortir

1. Fabriquer un portail avec huit obsidiennes autour d’un œil de l’Ender. Le poser dans le monde de départ.
2. Fabriquer la clé selon [sa recette](src/main/resources/data/starling/recipes/citadel_key.json). Placer en haut un diamant au milieu et un éclat d’améthyste à droite. Au milieu, placer une perle de l’Ender au centre et un diamant à droite. Placer une seconde perle en bas à gauche.
3. Garder la clé dans l’inventaire et faire un clic droit sur le portail. Les coordonnées de départ sont enregistrées. La clé reste disponible.
4. Parler à Vael’Thor puis rejoindre la Cour des Âmes. Le raccourci **K** est configurable. La commande `/citadel` et les blocs de téléportation ouvrent aussi le menu. Les flèches horizontales changent de série d’onglets. Pour sortir, ouvrir Carte et choisir le retour ou utiliser le portail d’entrée.
5. Les voyages et invocations se font près du centre de la zone. La carte se déplace à la souris. Utiliser la molette pour zoomer et cliquer sur un repère pour tracer une direction. Le bouton d’étage fait défiler les filtres. Un point de mémoire fixe le retour. Les ascenseurs proposent la zone suivante.

## Parcours

Choisir la difficulté avant le départ ou dans les deux premières zones. Le groupe de combat réunit les joueurs admissibles présents dans la même zone et la même difficulté, jusqu’à huit. Le butin est personnel.

- Dans Boss, invoquer les quatre gardiens des zones 3, 7, 11 et 8. Activer ensuite les quatre sceaux dans Quêtes au centre de la zone 13. Les sceaux du BattlePass ne remplacent pas ces victoires.
- Vaincre Nékravos en zone 14. Revenir au sanctuaire et répondre à Noctis. L’artefact d’invocation pour Oblivion peut être obtenu auprès de Zareth après les quatre gardiens. Garder l’artefact pour l’invocation en zone 15.
- Pour chaque secret, chercher l’indice disponible depuis sa zone dans Secrets. Les voies dépendent de la clé, du rang, de la première quête, d’une énigme temporaire ou d’une victoire. Une salle visitée reste découverte. Les coffres ont un délai individuel de douze heures, réduit pendant l’événement. Les adversaires majeurs peuvent être rejoués après leur délai.
- Valider les quêtes chez Zareth, récupérer les paliers chez Orak et réclamer les rangs et succès depuis leurs pages. L’encyclopédie répertorie les zones visitées. Le titre final demande la récupération des neuf autres succès, y compris les conditions de la première victoire sur Oblivion.
- Les seuils de corruption sont 20, 40, 60, 80 et 100 %. Particules, dégâts accrus, obscurité, faiblesse puis possession temporaire. Chercher Elyssia, un générateur ou une potion. Paramètres permet de réduire les effets intenses.
- Les trois premières sections du catalogue regroupent armes, armures et reliques. Saisir directement un nom dans Collection. Les filtres de catégorie et de rareté sont cycliques.

## Atlas technique avec révélations du parcours

| Nº | Zone | Étage | Centre au sol | L × P × H | Résidents | Adversaires |
|---|---|---|---|---|---|---|
| 1 | Porte du Néant | 0 | 0, 80, 224 | 48 × 32 × 45 | Vael'Thor |  |
| 2 | Cour des Âmes | 0 | 0, 80, 120 | 96 × 96 × 24 | Nyxara, Elyssia, Zareth |  |
| 3 | Caserne corrompue | 2 | -116, 96, 106 | 64 × 48 × 32 |  | Tharok, Chevalier déchu |
| 4 | Prison abyssale | -1 | 88, 48, 38 | 64 × 64 × 40 |  | Geôlier abyssal |
| 5 | Bibliothèque interdite | 4 | -96, 120, -78 | 80 × 64 × 48 | Aetherys | Sentinelle runique |
| 6 | Forge du Néant | 3 | -135, 108, 8 | 64 × 64 × 36 | Malakar |  |
| 7 | Jardins de corruption | 2 | 164, 96, 116 | 96 × 80 × 40 | Syl'Vera | Morgath, Araignée spectrale |
| 8 | Laboratoire dimensionnel | 5 | 114, 132, -80 | 64 × 48 × 32 | Morvanna | Vortexus |
| 9 | Catacombes oubliées | -1 | -83, 46, 16 | 96 × 64 × 32 | Orak | Assassin des Ombres |
| 10 | Marché des Ombres | 1 | 80, 88, 102 | 64 × 48 × 24 | Vesper | Mimique royale |
| 11 | Observatoire cosmique | 9 | 0, 192, 38 | 48 × 48 × 64 |  | Azrhael, Gardien temporel |
| 12 | Arène des damnés | 6 | 0, 144, -142 | 96 × 96 × 48 | Kael'Zor |  |
| 13 | Sanctuaire des Gardiens | 7 | 0, 166, 102 | 64 × 64 × 48 | Noctis | Dragon spectral |
| 14 | Salle du Trône | 8 | 0, 180, -38 | 96 × 96 × 64 |  | Nékravos |
| 15 | Cœur du Néant | -2 | 0, 0, -58 | 80 × 80 × 80 |  | Oblivion |

## Commandes

Seule la commande sans argument est publique. Les sous-commandes exigent le niveau de permission 2. Le joueur optionnel doit être connecté. Sans cible, elles s’appliquent au joueur exécutant. La réponse est affichée au personnage ciblé.

| Commande après `/citadel` | Effet |
|---|---|
| `locate`, `generate`, `structure` | Afficher l’entrée, demander son chunk ou vérifier le générateur et le portail. Le reste est généré à la demande. |
| `tp [joueur]` | Entrer sans clé ou revenir à la porte. |
| `inspect [joueur]`, `check [joueur]` | Voir l’étape, les découvertes et la corruption ou le solde et le courrier BattlePass. |
| `zone 1..15 [joueur]` | Débloquer et rejoindre une zone. Peut inscrire les prérequis, à réserver au diagnostic. |
| `secret 1..25 [joueur]` | Marquer la salle comme découverte. |
| `boss 1..14 [joueur]`, `resetboss 1..14 [joueur]` | Invoquer dans la zone correspondante ou lever le délai et retirer le boss de la zone. |
| `corruption 0..100 [joueur]`, `reputation 0..10000000 [joueur]` | Régler une valeur personnelle. |
| `event 1..7 [joueur]` | Déclencher un événement du monde. |
| `reload [joueur]` | Recharger le JSON BattlePass. Le TOML est géré par Forge. |
| `reset joueur confirm` | Effacer le parcours Citadelle uniquement. Sauvegarder au préalable. |

[Objets](VOID_CITADEL_ITEMS.md) · [Blocs](VOID_CITADEL_BLOCKS.md) · [BattlePass](BATTLEPASS_UPDATE.md) · [Architecture](VOID_CITADEL_ARCHITECTURE.md) · [Tests et limites](TEST_REPORT.md)
