# Transmission — première mission

## Onglet Starling

Le dépôt était vide localement et sur GitHub. Créations uniquement, aucun fichier antérieur modifié.

- Construction : .gitattributes, .gitignore, build.gradle, settings.gradle, gradle.properties, gradlew, gradlew.bat et gradle/wrapper/gradle-wrapper.{jar,properties}.
- Java : Starling.java et registry/ModCreativeTabs.java dans src/main/java/com/dylan59991/starling/.
- Ressources dans src/main/resources/ : META-INF/mods.toml, pack.mcmeta et assets/starling/lang/{fr_fr,en_us}.json.
- Suivi : AGENTS.md, CHANGELOG.md, docs/{PROJECT_CONTEXT,ARCHITECTURE,AI_HANDOVER,ASSETS_RULES,IDEAS,IMPROVEMENTS,ROADMAP,VISUAL_REFERENCE}.md, [schéma](previews/creative-tab.md) et dossier [captures](screenshots/creative-tab/). Aucune capture réelle.

Voir [le contexte](PROJECT_CONTEXT.md) pour les choix initiaux et [l’architecture](ARCHITECTURE.md) pour l’étoile temporaire et son confinement à la catégorie.

## Résultats et reprise

- Temurin 17.0.18 et Gradle 8.8 vérifiés par SHA-256. Wrapper opérationnel. Vérification du modèle Forge sur le tag 47.4 de MinecraftForge.
- Analyse syntaxique réussie via JavacTask.parse des deux classes, sans résolution de types. Lecture TOML et JSON réussie, contrôle des deux dépendances BOTH, du format 15 et des deux traductions liées à la clé Java.
- Deux tentatives de `./gradlew build test` arrêtées avant compilation par HTTP 403 sur maven.minecraftforge.net lors de la résolution de ForgeGradle. Aucun test Gradle exécuté, aucune suite préexistante. Aucun JAR produit, aucun démarrage client ou serveur, aucune mesure de performance.
- Reprendre avec JDK 17 et accès aux dépôts Forge et Minecraft. Vérifier le réseau effectif après publication du brouillon cloud. Relancer la construction, contrôler le chargement dédié et suivre [la procédure visuelle](VISUAL_REFERENCE.md). Consigner les résultats et les captures réelles. Vérifier git status et git ls-remote origin avant toute reprise.
- Obtenir l’autorisation du propriétaire avant modification de la base, remplacement de l’étoile, ajout de contenu, dépendance ou mise en œuvre d’une idée. Aucune autre fonctionnalité en cours.

## Dernière intervention — BattlePass

Base GitHub 6c80142. Travail destiné à la branche feature/battlepass. Aucun fichier Java, Gradle ou de ressources préexistant modifié. Classes créées sous battlepass/ (Content, Gameplay, BattleData, Packets, core/Account, Missions, Rules, View et client/ClientEvents, PassScreen). Ressources dans battlepass/, assets/starling, assets/starling_battlepass et data/. Ajouts de PassTest, des deux contrôles tools/, du [guide](BATTLEPASS.md) et de trois [aperçus hors jeu](VISUAL_REFERENCE.md). Mise à jour du contexte, de l’architecture, des règles graphiques, de la transmission, de la feuille de route, des propositions et de l’historique.

Tests hors Minecraft avec Java 17.0.18 et Gson 2.10 de Gradle. Assertions réussies pour les quatre modes d’XP, 350 niveaux, les missions et les 1 500 séquences distinctes, les achats, les rejets, la relecture JSON, les bonus, les événements, les nœuds, les collections, les lots et la récupération groupée (672 envois sans doublon à la seconde demande du scénario testé). Le contrôle Python des fichiers JSON, modèles, PNG, butins, blockstates et clés FR/EN réussit. Analyse de syntaxe Java réussie. Aucun contrôle de types Forge.

Gradle 8.8 échoue avant compilation avec HTTP 403 pour les métadonnées ForgeGradle sur maven.minecraftforge.net, y compris hors bac à sable. Aucun test Gradle exécuté. Aucun JAR, client, serveur ou capture réelle. Reprendre par l’accès réseau, les contrôles du guide et ses écarts. Aucun accord pour modifier les classes ou ressources historiques ni pour intégrer les idées supplémentaires. Recueillir la fin manquante de la section 14.

## Dernière intervention — correction autorisée du registre de structures

Accord du propriétaire pour corriger Gameplay.java. Le serveur lit désormais le registre depuis sp.serverLevel().registryAccess(). Une seule ligne Java modifiée. Documentation actualisée dans BATTLEPASS, ARCHITECTURE, PROJECT_CONTEXT, ROADMAP, VISUAL_REFERENCE, AI_HANDOVER, IDEAS, IMPROVEMENTS et CHANGELOG. Neuf [captures F2](VISUAL_REFERENCE.md) créées, sans modification de ressource existante.

Le réseau de cette session a permis le téléchargement. Gradle 8.8 et Temurin 17.0.18 ont compilé et réobfusqué build/libs/starling-0.1.0.jar. Sept avertissements de dépréciation, aucune erreur. Aucun test automatiquement découvert par Gradle. Les assertions autonomes et le contrôle de ressources ont réussi.

Lancer le client depuis le terminal du bureau graphique avec l’environnement Java 17 actif. Le terminal sans affichage échouait à initialiser GLFW. En solo, le déplacement de Dev vers le village trouvé par /locate structure minecraft:village_plains a enregistré village_plains dans les structures du compte. La sauvegarde data/starling_battlepass.dat contient 40 missions, 12 650 XP, 12 opérations de récupération, 12 objets découverts et 120 StarTokens. Le niveau et le solde ont persisté après sortie et réouverture du monde. Les tests utilisent les classes de développement de runClient, pas une installation séparée du JAR.

Serveur dédié arrêté à l’EULA, non acceptée pour le propriétaire. Pas de validation multijoueur, audio OpenAL indisponible et service d’authentification inaccessible. Conserver les limites du guide BattlePass. Tout changement de code supplémentaire reste soumis à accord.

## Reprise graphique autorisée — branche feature/battlepass

Base 12a2ad6. Le propriétaire a demandé une reprise des interfaces et textures, y compris les icônes. Les références du chat sont des cibles artistiques. Aucun système de jeu ni configuration du dépôt modifié. Les classes serveur et le protocole sont inchangés.

- Modifié `client/PassScreen.java`. Créé `client/PassArt.java`. La composition, les zones interactives et le texte dynamique sont distincts des PNG. Le catalogue et le tableau de bord utilisent les données fournies par le serveur.
- Ajout des fichiers `assets/starling/font/court.json`, `textures/font/court.png` et de 103 PNG dans `textures/gui/pass/`, dont les 50 vignettes dans `catalog/`. Reprise de la bannière, des 42 textures d’objet et des 24 faces de bloc. Modification des langues fr_fr et en_us de starling_battlepass.
- Suivi dans CHANGELOG, ARCHITECTURE, ASSETS_RULES, PROJECT_CONTEXT, BATTLEPASS, VISUAL_REFERENCE, ROADMAP, IDEAS, IMPROVEMENTS et ici. Aucune nouvelle règle permanente.
- Gradle 8.8 et Temurin 17.0.18. `./gradlew --offline build test` réussit avec réobfuscation. La tâche test ne découvre aucun test. Les assertions autonomes et le contrôle Python des ressources ont réussi. Lancement graphique de runClient depuis le bureau avec Forge 47.4.0 en français. Le premier essai a montré des noms trop comprimés et le titre de saison trop proche du cadre. Correction par retour à la ligne et réajustement des marges. La vignette 50 ouvre la page 5/5 de la collection intégrale.
- Le serveur dédié s’est arrêté à l’EULA. Aucun accord donné pour le propriétaire. Le client de développement a signalé un service d’authentification inaccessible. Pas de test de charge, de validation multijoueur ou d’installation du JAR dans un lanceur indépendant.
- Revoir les [captures et écarts](VISUAL_REFERENCE.md). Conserver les limites du [guide](BATTLEPASS.md). Tout changement de serveur, de mécanique ou de ressources au-delà de cet accord exige une nouvelle validation. Les 40 propositions de la série 4 restent à l’état d’idées.

Cinq captures F2 sont référencées dans [VISUAL_REFERENCE](VISUAL_REFERENCE.md). Après redémarrage, Dev est au niveau 17, avec 135 ST, 12 opérations et une mission terminée. Le recentrage, la page précédente, l’ouverture du panneau, la navigation et le redimensionnement du catalogue ont été contrôlés. Les achats et les changements administratifs n’ont pas été exécutés pour ces captures. L’audio OpenAL était indisponible. Le chargement du monde a signalé un retard du serveur intégré sous rendu logiciel, sans mesure de coût attribuable à l’interface.

Pour le client graphique, utiliser `./gradlew --no-daemon --offline runClient` depuis le terminal du bureau avec le cache disponible. La réutilisation d’un démon lancé hors du bureau a causé un échec GLFW, résolu avec cette commande. La définition et la licence de la police, ainsi que les 103 PNG de l’interface, ont été comparés aux fichiers empaquetés dans le JAR.

## Citadelle du Néant et lots individuels

Base 06182fc sur feature/battlepass, travaux sur feature/void-citadel. Accord explicite du propriétaire pour l’intégration et la conservation des acquis. Le projet reste sous Java 17 et Forge 47.4.0, identifiant starling. Aucune dépendance de mod ajoutée.

- Code antérieur modifié avec accord dans battlepass, Rules.java, Account.java, Missions.java, View.java, BattleData.java, Gameplay.java, Packets.java, PassScreen.java, PassArt.java, les deux traductions de starling_battlepass et PassTest.java. Les clés de récupération historiques restent valides. Garder l’ordre des lots déjà publiés.
- Créations dans le package citadel et son sous-package client, catalogues citadel, ressources assets/starling, traductions assets/starling_void, données de butin, recettes, tags, dimension data/starlingrpg et outils de contrôle et d’export dans tools. Voir [architecture](../VOID_CITADEL_ARCHITECTURE.md), [guide](../CITADELLE_DU_NEANT.md), [objets](../VOID_CITADEL_ITEMS.md), [blocs](../VOID_CITADEL_BLOCKS.md), [lots](../BATTLEPASS_UPDATE.md), [configuration exemple](examples/starling-citadel.toml).
- Documentation permanente et CHANGELOG actualisés. [20 propositions](../FUTURE_FEATURES.md) et [20 améliorations](../SYSTEM_IMPROVEMENTS.md) également consignées dans IDEAS et IMPROVEMENTS. Aucune proposition nouvelle n’est autorisée au développement par cet enregistrement.
- Résultats, erreurs et limites détaillés dans [TEST_REPORT](../TEST_REPORT.md). Compilation, assertions indépendantes, export, client et serveur intégré vérifiés. [Captures réelles](VISUAL_REFERENCE.md#citadelle-du-néant--captures-f2) et [dernier écran de Morvanna](screenshots/void-citadel/enchantements.png). Le registre de test a été alimenté avec assistance.
- Priorités de reprise, tester le JAR installé, le serveur dédié avec EULA acceptée par son exploitant, les parties concurrentes et déconnexions, puis la survie sans commandes. Vérifier la charge à froid. Revoir la diversité des modèles et animations, les salles, la progression des PNJ et l’accompagnement de Syl’Vera avec le propriétaire. Redemander l’accord avant de toucher à du code existant en dehors du périmètre validé. Préserver toutes les sauvegardes et captures.
