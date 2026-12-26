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
