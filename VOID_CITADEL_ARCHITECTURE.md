# Architecture de la Citadelle du Néant

La base reste `com.dylan59991.starling`, Minecraft 1.20.1, Forge 47.4.0, Java 17. Le module [citadel](src/main/java/com/dylan59991/starling/citadel) utilise les bus Forge du mod existant. Il n’ajoute aucune bibliothèque au projet. Le Mod ID reste `starling`. Les identifiants `starlingrpg:void` et `starlingrpg:void_citadel` désignent la dimension et son générateur.

## Registres et dépendances

| Composant | Responsabilité |
|---|---|
| Citadel | RegisterEvent sur le bus MOD, objets, blocs et leurs BlockItem, onglet, sons, codec de génération, configuration Forge |
| Residents, Resident | 12 PNJ, 6 boss, 8 mini-boss et 4 adversaires communs. Les rôles négatifs sont pacifiques. Les UUID du groupe et la difficulté sont conservés dans le NBT de l’entité |
| VoidEnchantments | Tranchant de faille et Égide du Néant. Progression chez Morvanna et mise à jour des niveaux de Solidité chez Malakar |
| Atlas, CitadelPlan, VoidGenerator | Coordonnées, affectations, géométrie par chunk, conversion des indices de palette en BlockState, colonnes et cartes de hauteur |
| Journey, Ledger | Progression individuelle, délais et événements mondiaux |
| Adventure, VoidEvents | Transactions serveur, voyages, proximité, événements Forge, dégâts, équipement, protections et découvertes |
| VoidCommands | Commandes Brigadier. Voir le [guide](CITADELLE_DU_NEANT.md#commandes) pour les permissions et effets |
| VoidWire, CitadelView | Actions, vue personnelle, classements et HUD |
| client.VoidClient, client.VoidScreen | Distribution CLIENT uniquement, touche K, calque de corruption, modèles et écran en coordonnées logiques 800 × 450. Réutilisation des primitives de dessin PassArt |

Les listes ordonnées [items.json](src/main/resources/citadel/items.json) et [blocks.json](src/main/resources/citadel/blocks.json) associent les numéros du catalogue aux identifiants stables, à partir de 1. Conserver l’ordre pour ne pas déplacer les découvertes, les lots, la palette et les traductions. Voir les [objets](VOID_CITADEL_ITEMS.md) et [blocs](VOID_CITADEL_BLOCKS.md).

## Génération et export

Le [fichier de dimension](src/main/resources/data/starlingrpg/dimension/void.json) utilise le type de l’End et le biome the_void. Une seule forteresse partagée occupe les chunks de −16 à 15 sur les deux axes. L’origine est fixe. Aucune seconde copie et donc aucun paramètre d’espacement. Les douze étages sont numérotés de −2 à 9. Les secrets occupent une couronne à Y=42. La graine influence les détails du terrain. Les centres, parcours et points d’arrivée restent stables.

Minecraft pilote la demande de chunks, les statuts de génération et l’enregistrement des régions. Chaque tâche remplit son propre chunk sur l’exécuteur fourni. Le générateur utilise un tableau de 65 536 octets dans l’emprise, sans ticket permanent. Il ne repeint pas les régions déjà enregistrées. Une mise à jour de la géométrie peut donc laisser des raccords dans un monde de développement. Ne jamais effacer les régions d’une sauvegarde du propriétaire.

Pour reconstruire les modules, depuis la racine avec Java 17 et un répertoire de destination inexistant, exécuter `tools/export-citadel.sh /tmp/modules-citadelle 41`. Le résultat contient un manifeste CSV avec les origines absolues et 2 164 fichiers NBT compressés, version 3465. Chaque module contient les blocs non vides d’un volume 16 × 32 × 16, sans entités. Prévoir de l’air à destination et installer le mod avant un import. Cet export utilise 41 pour chaque appel au plan. Minecraft dérive une graine par chunk via RandomState. L’export sert à reconstruire la géométrie de référence, les fissures peuvent varier en jeu. Le client et le serveur n’ont pas besoin de cette archive pour générer la dimension.

## Confiance et persistance

1. Le client envoie une action limitée à 16 caractères et deux entiers. Le canal `starling:citadel` impose la version 1 et les directions. Le fil principal du serveur récupère le joueur réel et limite les actions à une par trois ticks.
2. Adventure contrôle les conditions selon l’action. Un service exige le bon PNJ vivant à six blocs au plus, la visibilité, la zone, la rencontre et les ressources. Le serveur fixe les prix et les récompenses. Les accès au trône et au cœur dépendent des victoires personnelles. Un objet issu du BattlePass ne valide pas à lui seul ces conditions.
3. Chaque combat conserve le groupe initial. Le montant des PV affiché est projeté sur un attribut vanilla plafonné ici à 1 000. Les coups sont convertis proportionnellement. Les participants admissibles présents dans la salle lors de la mort reçoivent leur part selon le délai personnel. Le tableau Atlas.LOOT associe chaque adversaire majeur à son objet principal.
4. Le serveur renvoie une vue JSON limitée à 32 767 caractères. Une réponse de rafraîchissement tardive respecte la fermeture de l’écran. Le HUD reçoit un octet quand la valeur change, vérifiée toutes les 20 ticks. La vérification périodique d’inventaire tient compte des modifications et fait un passage de secours toutes les 100 ticks. Les classements sont triés sur demande et limités aux dix premiers résultats.
5. Le monde principal porte le SavedData `data/starling_void_citadel.dat`. Version 1, composé players par UUID en tableaux d’octets JSON UTF-8 et composé events en entiers longs. L’absence de fichier crée un registre vide. Une version supérieure provoque une erreur de lecture dans Ledger. Sauvegarder le monde avant toute migration. Les nouveaux champs doivent accepter les valeurs absentes.
6. BattleData reste responsable des saisons et du courrier. Les gains sont mis en file avant la tentative de livraison. [Les clés partielles et historiques](BATTLEPASS_UPDATE.md) protègent les lots récupérés. Les enregistrements joueur, Citadelle et BattlePass sont distincts et ne disposent pas d’une transaction disque commune. Restaurer l’ensemble du monde depuis une même sauvegarde en cas d’incident.

## Configuration

Forge crée `serverconfig/starling-citadel.toml` dans le monde. Arrêter le serveur avant modification manuelle et conserver une copie. Les bornes sont dans Citadel.

| Clés | Défaut et effet |
|---|---|
| corruptionSeconds, travelSeconds | 30 s entre expositions, 3 s entre voyages |
| participants, minimumExperienceLevel | 8 participants maximum, accès à partir du niveau vanilla 0 |
| merchantCost, extraLootPercent | 3 fragments avant réductions, 25 % de butin additionnel |
| bossCooldownSeconds, damageScale, rewardScale | 300 s, facteur de dégâts de mêlée 1, facteur de récompense 1 |
| protect | true pour la protection des blocs de la dimension |
| health1 à health14 | PV de base dans Atlas.HEALTH, dans l’ordre des boss puis des mini-boss |
| eventSeconds1 à eventSeconds6 | 1 800, 7 200, 21 600, 43 200, 86 400 et 604 800 s. Le septième événement dépend de l’invocation d’Oblivion |

Le JSON BattlePass du monde reste indépendant. Les effets intenses se règlent par joueur. Les niveaux de son utilisent les catégories Minecraft. La géométrie, les bases de butin de combat et plusieurs prix ou délais sont encore définis en Java. Consulter [les résultats et limites](TEST_REPORT.md) avant déploiement.

[Exemple TOML produit par Forge dans le monde de test](docs/examples/starling-citadel.toml).
