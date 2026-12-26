# Starling RPG — instructions permanentes

Le propriétaire décide du périmètre et des validations. Ces directives s’appliquent à chaque IA, à chaque tâche. GitHub (Dylan59991/Mod-rpg) est la référence officielle. Reprendre cette base, jamais la recréer. Conserver les décisions et règles historiques sauf permission explicite. Une suggestion ou une entrée de feuille de route ne vaut jamais autorisation.

## Avant toute intervention

1. Lire ce fichier, CHANGELOG.md et toute la documentation dans docs/, notamment AI_HANDOVER.md. Consulter les captures et références visuelles, y compris celles fournies dans le chat.
2. Examiner branche, historique récent, état local et distant, différences indexées ou non et fichiers non suivis. Identifier les conflits. Préserver les travaux en cours.
3. Étudier l’intégralité des systèmes concernés et leurs dépendances. Respecter les décisions précédentes et réutiliser les classes et systèmes en place. Définir précisément le périmètre minimal.
4. Si le code existant doit changer, expliquer pourquoi, lister les fichiers et attendre l’accord explicite du propriétaire avant modification. Faire de même pour toute intervention non autorisée. Les mises à jour documentaires de suivi sont demandées à chaque tâche.

## Limites et conventions

- Sans autorisation explicite, aucune suppression de fonctionnalité, réécriture, substitution, modification d’architecture, de configuration ou de sauvegarde, aucun renommage de classe, package ou méthode, aucun changement de Mod ID, d’identifiant d’item, de bloc ou d’entité, aucune refactorisation. Ne toucher à rien hors périmètre.
- Conserver Minecraft 1.20.1, Forge 47.x, Java 17 et Gradle/ForgeGradle. Ne changer aucune version sans accord. Aucune dépendance externe supplémentaire sans autorisation. Vérifier les API sur la version ciblée.
- Java orienté objet, SOLID, DRY, KISS. Packages par responsabilité, classes PascalCase, méthodes camelCase, constantes UPPER_SNAKE_CASE. Séparer les modules, documenter responsabilités et liens, éviter allocations inutiles, duplication et traitements par tick.
- Préserver client et serveur dédié. Isoler les références client. Valider côté serveur direction, droits, état et bornes des messages réseau. N’ajouter de réseau que si nécessaire.
- Appliquer [les règles des ressources](docs/ASSETS_RULES.md). Aucune suppression, substitution, modification, déplacement ou mise à l’échelle sans accord. Signaler toute texture manquante. Respecter le style existant.

## Vérification et livraison obligatoires

1. Examiner les fichiers et différences Git. Depuis la racine avec JDK 17, exécuter `./gradlew --version`, `./gradlew build test` (Windows : `gradlew.bat`). Vérifier les tâches exécutées et le JAR sous build/libs. Distinguer échec, tests absents, ignorés et réussis. Corriger seulement les erreurs de la tâche dans le cadre autorisé, puis revérifier.
2. Si possible, lancer `./gradlew runClient` et tester en jeu. Vérifier le serveur dédié via `./gradlew runServer` dans le respect de l’EULA, sans l’accepter pour le propriétaire. Ne jamais inventer un résultat ou déclarer terminée une fonction non vérifiée.
3. Montrer directement dans le chat chaque nouveauté visible avec légendes. Couvrir selon le cas interfaces, menus, commandes, inventaires, onglets, objets, équipements, blocs, modèles, entités, boss, effets, animations, compétences, progression, HUD, structures et donjons. Suivre [le protocole visuel](docs/VISUAL_REFERENCE.md), y compris en cas de lancement impossible.
4. Actualiser le contexte, l’architecture, la feuille de route et les règles de ressources selon les changements réels. Actualiser AI_HANDOVER, VISUAL_REFERENCE et CHANGELOG à chaque tâche. Modifier AGENTS uniquement pour des règles explicitement validées.
5. Pour chaque tâche, proposer et consigner dans docs/IDEAS.md 20 idées RPG nouvelles sans doublon et dans docs/IMPROVEMENTS.md 5 améliorations fonctionnelles, 5 optimisations techniques, 5 extensions et 5 propositions graphiques ou ergonomiques. Préciser intérêt, difficulté et priorité pour chacune. Aucune mise en œuvre sans accord.
6. Inclure les captures et documents. Contrôler `git status`, `git diff`, `git diff --cached` et `git diff --cached --check`. Exclure secrets, mots de passe, jetons et données privées. Commit explicite avec feat:, fix:, docs:, perf:, test: ou refactor: (si autorisé). Pousser si permis, respecter protections et procédure de PR. Jamais de force push, suppression de branche ou écrasement. Vérifier la référence distante. En cas d’échec, conserver localement et expliquer le blocage exact.
7. Rapport dans le chat avec fonctionnalités, fichiers créés et modifiés, choix techniques, avantages, limites, présentation visuelle, ressources et état de validation, compilation, tests, compatibilité Forge, risques, performances, état GitHub et propositions détaillées. Fournir fichiers ou liens si intégration impossible.
