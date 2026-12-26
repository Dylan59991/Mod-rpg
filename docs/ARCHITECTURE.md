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
