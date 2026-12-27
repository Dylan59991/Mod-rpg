# Architecture initiale

| Élément | Rôle |
|---|---|
| src/main/resources/META-INF/mods.toml | Déclare Starling, Forge et Minecraft sur les deux côtés |
| com.dylan59991.starling.Starling | Point d’entrée @Mod, fournit le bus du mod depuis FMLJavaModLoadingContext |
| com.dylan59991.starling.registry.ModCreativeTabs | Relie le DeferredRegister de Registries.CREATIVE_MODE_TAB au bus et expose le RegistryObject STARLING |
| assets/starling/lang/{fr_fr,en_us}.json | Associent itemGroup.starling.starling à Starling |

Le bus déclenche l’enregistrement différé de `starling:starling`. CreativeModeTab.builder() reçoit le titre traduisible, un fournisseur d’icône et le générateur displayItems. Le client Forge filtre les catégories via shouldDisplay. Une étoile du Nether vanilla sert donc aussi d’entrée provisoire dans la catégorie seule (PARENT_TAB_ONLY), sans ajout à la recherche globale.

Au premier contenu autorisé, demander l’accord pour remplacer cette entrée dans ModCreativeTabs. Dans displayItems, résoudre alors les objets enregistrés ou les formes objets des blocs. Ne pas résoudre les références de registre au chargement des classes.

Aucun registre d’objet ou de bloc, événement par tick, import client, paquet réseau, fichier de sauvegarde ou donnée persistante propre au mod. Aucun écran personnalisé.

## Module com.dylan59991.starling.battlepass

- Content s’abonne au bus MOD par annotation. RegisterEvent installe les blocs, objets et starling:battlepass. Le constructeur Starling et ModCreativeTabs restent intacts. Les traductions additionnelles résident sous assets/starling_battlepass/lang pour ne pas modifier les fichiers de la première mission.
- Gameplay écoute les événements serveur et les commandes. Échantillonnage de l’inventaire, des ensembles et du déplacement toutes les 40 ticks. Missions développe les modèles JSON et gère les rotations. Rules définit les paramètres et les lots. Account gère un portefeuille par UUID, une file et un état par saison.
- BattleData sérialise chaque compte en JSON UTF-8 dans des tableaux d’octets NBT avec SavedData. Un seul stockage par monde via l’Overworld. Voir [configuration et limites](BATTLEPASS.md).
- Packets utilise SimpleChannel starling:battlepass en protocole 1. Actions de 180 caractères maximum traitées sur le fil serveur avec émetteur de la connexion. Le serveur vérifie permissions, prix, parcours, conditions et historique. La vue est bornée à 100 000 caractères. Les entrées administratives sont filtrées côté serveur. PassScreen et ClientEvents ne servent qu’au rendu et à l’interaction.

### Registre des structures en 1.20.1

Gameplay utilise le ServerLevel du joueur pour le registre des structures et le gestionnaire qui les dénombre lors du changement de chunk. ServerPlayer n’expose pas directement registryAccess() sur cette version.

## Rendu du BattlePass après refonte

Le client seul connaît `PassArt`. Il résout les fragments PNG par nom, conserve les identifiants de texture et compose le texte à partir de la police bitmap `starling:court`. Les dessins de glyphes sont issus de Liberation Serif Bold. La [licence SIL OFL 1.1](../src/main/resources/assets/starling/font/court-license.txt) accompagne le sous-ensemble bitmap dans le JAR. Aucune police système à installer côté joueur. Les traductions et les valeurs du serveur restent distinctes des illustrations.

`PassScreen` place les composants dans un espace logique de 600 × 338. La hauteur du catalogue monte à 400 selon le rapport d’écran. Le rendu et les zones de clic utilisent la même transformation. Les cases consomment les `View.Cell`, les coches du catalogue utilisent `View.found` et les prix utilisent la projection serveur. Les huit cubes disposent d’un dessin de catalogue et de faces séparées pour les modèles en jeu. Le rendu des récompenses vanilla passe par le moteur Minecraft.

Le tableau de bord utilise les champs agrégés de `View`. Les commandes passent toujours par `Packets` et le serveur conserve ses validations. La pause demande la modification du champ existant `paused`. Le catalogue réutilise la liste ordonnée de `Rules.ITEMS` et renvoie à la page correspondante de la collection intégrale. Aucune modification du protocole, du stockage, des registres ou des mécaniques de gain.

## Citadelle et récupération individuelle

Consulter [l’architecture détaillée](../VOID_CITADEL_ARCHITECTURE.md) et [le protocole de lots](../BATTLEPASS_UPDATE.md). Le nouveau package citadel s’abonne aux bus Forge. Le générateur et les entités résident dans ce module. Le serveur stocke la progression dans un SavedData séparé. BattleData demeure responsable des gains de saison et du courrier. Le service de livraison avertit Adventure à réception d’un objet. L’écran client dépend de PassArt. Les clés des catalogues et les indices de récompense sont persistants.
