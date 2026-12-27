# Citadelle du Néant — rapport de vérification

**Version de développement, validation partielle.** Base Git 06182fc, branche feature/void-citadel. Tests sur une copie de travail et des mondes locaux. Aucun monde ni script d’opérateur dans le JAR. Sauvegarder le monde avant essai. La création d’une dimension personnalisée peut provoquer un avertissement expérimental de Minecraft.

## Reproduire les contrôles

Depuis la racine, avec Java 17 et les dépendances Forge déjà en cache pour le mode hors ligne, exécuter les commandes suivantes. Le wrapper peut être utilisé sans l’option hors ligne lors de la préparation du cache.

```bash
./gradlew --version
./gradlew --offline build test
export GSON_JAR="$(find "${GRADLE_USER_HOME:-$HOME/.gradle}/caches/modules-2" -name gson-2.10.jar -print -quit)"
tools/check-battlepass.sh
python3 tools/check-battlepass-assets.py
tools/check-citadel.sh
python3 tools/check-citadel-assets.py
tools/export-citadel.sh /tmp/modules-citadelle 41
python3 tools/check-citadel-export.py /tmp/modules-citadelle
```

Gradle 8.8 et Temurin 17.0.18, Minecraft 1.20.1 et Forge 47.4.0. Construction finale réussie en 15 s, cinq tâches exécutées, quatre à jour. La tâche test ne fournit pas de cas JUnit. Les assertions sont exécutées séparément par les scripts ci-dessus. Compilation avec avertissements de dépréciation Forge et Gradle. Aucune nouvelle bibliothèque requise pour le mod.

JAR produit par reobfJar sous `build/libs/starling-0.1.0.jar`. SHA-256 de la livraison `359130a48e360c3ea7a2e5fe4497e1414d837a6531fa24eab82277b2cb9f2588`. Archive lue sans erreur CRC, ressources JSON, PNG et Ogg comparées aux sources. Essais de jeu sous ForgeGradle. Installation du binaire dans une distribution indépendante à vérifier.

## Couverture

| Point demandé | Résultat et portée |
|---|---|
| Compilation | Réussie. Le numéro 0.1.0 existant a été conservé. |
| Client | Démarrages réels sous ForgeGradle en français. Pilote logiciel llvmpipe. [Captures](docs/VISUAL_REFERENCE.md#citadelle-du-néant--captures-f2). Échec initial lié à une propriété de tronc, corrigé avant les essais. |
| Serveur dédié | Démarrage tenté avec runServer. Arrêt sur la demande d’acceptation de l’EULA, laissée intacte. Aucune validation dédiée. |
| Dimension | Entrée effective dans starlingrpg:void et retour. Vue des tours en spectateur. Fabrication manuelle du portail et de la clé à vérifier. |
| Génération complète | Plan généré deux fois pour chacun des 1 024 chunks avec la graine 41. Résultats identiques et 4 885 899 blocs non vides. Vérification de l’archive des 2 164 modules par comparaison avec l’export, lecture GZIP, version, tailles, palettes et comptage des entrées. Pas d’import manuel intégral ni de visite de chaque chunk. |
| Dimensions | Limites inclusives X et Z de −256 à 255, Y de 0 à 255. Soit 512 × 512 × 256 blocs. Les volumes des 40 pièces ne se croisent pas. |
| Zones | Les 15 zones figurent dans le registre du joueur après voyages assistés. Arrivées, ascenseurs et plateformes contrôlés par test de géométrie. La commande zone peut ajouter des prérequis, le parcours intégral sans privilèges reste à faire. |
| Salles secrètes | 25 centres praticables et coffres contrôlés dans le plan. Entrée par le menu dans la Crypte du premier roi. Voir aussi les essais d’intégration ci-dessous. |
| PNJ | 12 rencontres par interaction et ouverture des dialogues. Quête rendue à Zareth, lingot forgé chez Malakar, purification chez Elyssia et réponse à Noctis. Tous les services et toutes leurs variantes restent à couvrir. |
| Boss | Six invocations et six victoires observées avec dégâts de test attribués au joueur. Tharok est passé en phase 2 à 1 300 sur 2 500 PV. Aucun chronométrage en survie. |
| Mini-boss | Huit victoires assistées enregistrées. Les premières commandes de dégâts trop rapprochées ont été rejouées après chargement des entités. |
| Objets | 50 modèles, icônes et textures, huit couches d’armures, présence des 50 objets dans les parcours. En session manuelle, 20 découvertes sur 50 après forge. Effets de chaque équipement à essayer en survie. |
| Blocs | 52 identifiants distincts des 50 objets. Vérification des états de blocs, modèles, tables de butin, textures et animations déclarées. Pose et casse de toutes les variantes à vérifier. |
| Interfaces | Menu K, dialogue, confirmation de voyage, collection, secret, barre de boss, HUD, lot du niveau 25. 478 clés correspondantes FR et EN, 30 textures de personnages et trois conteneurs Ogg contrôlés. Affichage anglais et toutes les échelles à vérifier. Audio désactivé faute de périphérique. |
| Téléportations | Porte, cour, zones avec privilèges, secret par interface. L’arrivée de la Cour a été confirmée après interaction avec Vael’Thor. |
| Événements | Invasion déclenchée et réveil d’Oblivion observé. La rotation complète en temps réel reste à éprouver. |
| Corruption | Bornes 0 et 100 et maximum mémorisé par test. Passage de 53 à 3 après purification en jeu. La possession complète reste à vérifier. |
| Réputation | Gain de 40 chez Zareth. Valeur 835 à la relecture du parcours de test. |
| Quêtes | Activation de l’autel, trône, énigme et étape 7 après Oblivion avec commandes d’assistance. Les étapes finales de collection et toutes les quêtes périodiques ne sont pas validées manuellement. |
| Redémarrage | Fermeture, reprise des données dans une copie de monde avec nouvelle génération de la dimension pour tester la géométrie enrichie. 15 zones, 14 victoires distinctes et récupération partielle conservées. |
| BattlePass | Tests indépendants des 1 515 missions, du plafond 350, des 100 000 XP du niveau 100 en fixe, des lots de 4, 5, 6 et 9, des choix, refus d’index, possession et double demande. Au niveau 25 gratuit, le quatrième emplacement est passé à récupéré, compteur 1/4 maintenu après rechargement. |
| Inventaire plein | Test métier de saturation à 8 192 entrées sans marquage de récupération suivi d’une nouvelle tentative. Voir aussi les essais d’intégration. |
| Déconnexion pendant transaction | Non testée. La sérialisation intermédiaire d’une récupération partielle ne reproduit ni une coupure réseau ni un arrêt brutal. |
| Anciennes sauvegardes | Monde de développement avec BattlePass antérieur chargé. Clés historiques et reprise JSON couvertes. Pas de test sur un monde de production réel. |
| Multijoueur | Serveur intégré à un joueur uniquement. Concurrence et groupes de deux à huit à mesurer. |
| Permissions | Commandes utilisées par un opérateur local. Le niveau 2 est demandé par les sous-commandes, aucune connexion distante de joueur sans privilège testée. |

## Essais d’intégration sur copie jetable

Un contrôle local complémentaire utilise le serveur intégré avec un joueur créatif. Il appelle les services Java de la Citadelle côté serveur sur une copie du monde de développement. Les prérequis, le temps de recharge et les piles sont préparés pour isoler les transactions. Le code de préparation et les données de partie restent hors du mod.

- Lors du premier lancement de cette suite, la fenêtre graphique n’était pas accessible. Les essais suivants ont utilisé un écran virtuel avec rendu logiciel. Le premier essai en monde s’est interrompu au contrôle de proximité de Malakar. Une nouvelle exécution en laissant le temps aux entités d’apparaître a abouti.
- 123 assertions réussies dans la première suite complète. Accès refusé sans clé et accordé avec clé conservée, proximité de Morvanna et de Malakar, achat distant refusé, Tranchant de faille I à III, refus du rang suivant et du mauvais équipement sans coût, Égide du Néant I. Solidité I à V et conservation de Raccommodage dans deux entrées NBT distinctes.
- Inventaire de 36 cases pleines, quatre fragments mis en attente. Une pile de 63 en a accepté un, les trois restants ont rejoint la case libérée. Deux appels successifs à la livraison ont laissé 67 fragments au total. Contrôle Brigadier des sous-commandes avec sources de niveaux 0 et 2.
- Les 25 accès ont abouti après préparation des conditions de rang, de quête, de victoire, de rune et de clé. Double ouverture immédiate de chaque coffre sans nouveau gain. Attribution des 50 objets par le service de courrier, collection passée à 50/50. Cette procédure ne mesure pas leur fréquence d’obtention naturelle.
- Au lancement suivant, les 25 salles et les 50 objets ont été relus. La notification de refus d’entrée restée sur le dialogue de Morvanna a été corrigée et la [capture suivante](docs/screenshots/void-citadel/enchantements.png) vérifiée. Le serveur intégré a placé et détruit chacun des 52 états de bloc par défaut dans un emplacement libre, avec contrôle du bloc et du retour à l’air. Ce test direct ne couvre pas les outils, les protections ou le butin de chaque variante.
- Reprise du courrier après arrêt propre vérifiée. Le monde a été fermé après une livraison partielle avec 64 fragments en inventaire et trois en file. Au redémarrage, la file conservait une entrée et la pile contenait 64 fragments. Après libération d’une case et deux appels à la livraison, le joueur détenait 67 fragments et la file était vide. Les 25 salles et les 50 découvertes restaient enregistrées. Les trois exécutions complètes ont produit 123, 57 puis 3 assertions réussies, dont des contrôles répétés.

## Écarts et risques avant publication

- La forteresse est unique. Son plan ne propose pas de génération de copies espacées de 10 000 blocs, ni d’instance privée par groupe. Les salles suivent des gabarits réutilisés. Les liaisons reposent en partie sur les voyages. Le cheminement entièrement à pied, les proportions des illustrations, les ornements, les variantes de matériaux et l’éclairage dynamique ne sont pas reproduits intégralement.
- Les 25 secrets utilisent cinq familles de prérequis, avec des décors variables. Les leviers, combinaisons spécifiques et énigmes uniques par salle ne sont pas tous présents. Les six quêtes uniques et deux périodiques de Zareth, le récit et les services ne constituent pas douze campagnes de PNJ. La réputation est commune à la Citadelle.
- L’ossature humanoïde est partagée avec des détails par rôle. Les ennemis ont des phases, compétences et paramètres différenciés sur une base d’IA commune. Les animations, silhouettes et comportements propres à chaque personnage restent incomplets. Les butins personnels de combat sont pilotés par le serveur en Java. Les tables de blocs, elles, sont en JSON.
- Syl’Vera propose une progression de soin passif. Il manque la créature autonome et son arbre de compétences. Les droits de familier et monture du BattlePass restent des déblocages du compte. Les titres, avantages de collection et métiers restent plus limités que les planches. La magie et la progression utilisent les mécanismes disponibles.
- Les menus sont interactifs, avec des illustrations extraites des références. Les aperçus 3D, animations, sons spécifiques et la parité graphique exacte restent incomplets. Le terrain est visible dans la capture des tours. Les illustrations du menu ont une autre fonction.
- Certains paramètres restent en Java, dont la disposition, les récompenses principales des boss et certains délais. Les fichiers de sauvegarde sont distincts et sans journal transactionnel commun. Les clés des lots partiels dépendent de l’ordre des entrées. Ne pas réordonner les lots engagés en cours de saison.
- Des messages de retard du serveur intégré ont été relevés lors des changements de dimension et déplacements rapides sous rendu logiciel. Mesurer les temps de tick et de génération à froid puis à chaud avec huit joueurs. Ni la durée de deux à cinq heures ni la stabilité à cette charge ne sont établies.

## Suivi des seize phases

| Phase | État du périmètre |
|---|---|
| 1. Audit | Effectué sur la base de travail et les six planches |
| 2. Architecture et données | Registre séparé en place, reprise après incident à tester |
| 3. Dimension | Chargée en solo |
| 4. Blocs et ressources | Catalogues contrôlés, variantes et validation visuelle partielles |
| 5. Génération | Plan complet vérifié, performance et raccords à éprouver |
| 6. Zones et secrets | Implantés, diversité des mécaniques à compléter |
| 7. PNJ | Douze rencontres observées, métiers partiels |
| 8. Combats | Victoires assistées, IA et équilibrage en cours |
| 9. Objets | 50 enregistrés, essais de chaque usage à poursuivre |
| 10. Corruption et réputation | Variations et sauvegarde observées, seuils à éprouver en survie |
| 11. Quêtes | Progression assistée, campagne complète sans aide à vérifier |
| 12. Interfaces | Captures solo, validation artistique ouverte |
| 13. Événements et classements | Rotation et classements multijoueurs à vérifier |
| 14. BattlePass | Tests métier et récupération individuelle en jeu, coupures à tester |
| 15. Tests et optimisation | Serveur dédié bloqué par l’EULA, charge et concurrence à tester |
| 16. Documentation | Guide, architecture, catalogues, rapport, audit et propositions disponibles |

Pour la prochaine passe, installer le même JAR de développement sur deux clients et un serveur de test dont l’exploitant a accepté l’EULA. Comparer les inventaires et le courrier avant et après deux demandes concurrentes et une reconnexion. Vérifier les droits de commande depuis un compte standard. Parcourir ensuite la chaîne clé, gardiens, autel, Nékravos, Noctis et Oblivion sans commande d’assistance. Consigner les temps de tick et les éventuels blocages de trajet.
