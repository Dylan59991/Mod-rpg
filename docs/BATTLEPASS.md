# BattlePass — version de développement

Le code Forge a compilé et un parcours solo a été vérifié. Les résultats et les limites sont détaillés dans [la transmission](AI_HANDOVER.md). Utiliser un monde de test neuf avant tout déploiement. La demande reçue s’interrompt à la section 14 après « Une p ».

## Commandes et parcours

- Ouvrir `/battlepass`. La molette fait défiler les niveaux ou les listes. Le bouton ↻ redemande les données. Les achats Premium et Légendaire demandent confirmation et vérification du prix côté serveur. Un achat ne réclame pas automatiquement les niveaux antérieurs. Utiliser les cases ou « Tout récupérer hors choix ». Les paliers à choix se réclament individuellement. Courrier réessaie les livraisons.
- Missions propose recherche, filtre de durée et étapes. Les rotations ont lieu à minuit UTC, le lundi à minuit UTC et en fin de saison. Le joueur hors ligne est mis à jour à sa connexion. L’XP BattlePass est indépendante de l’XP vanilla.
- Dans Collections, les seuils à 50 % et 100 % donnent respectivement 100 et 200 StarTokens. Utiliser le sélecteur de la ligne intégrale pour consulter les cinq pages. Un niveau fournit un point d’arbre. Glisser pour déplacer l’arbre et utiliser la molette ou les boutons pour le zoom.
- Le passage au niveau 100 ouvre le premier prestige sans remettre les gains à zéro. Le parcours secret apparaît par défaut au niveau 50. Les mini-pass ont des progressions séparées et utilisent le même portefeuille.
- Ouvrir `/battlepass admin` en tant qu’opérateur. Sélectionner un joueur connecté puis saisir son nom suivi d’une valeur, par exemple `Alex 1000`. Choisir XP, niveau, jetons, Pass (1 Premium ou 2 Légendaire), bonus en pourcentage pendant une heure ou remplacement d’une mission par son rang dans la liste non filtrée, à partir de 1. Confirmer. Les opérations portant sur les comptes ne sont pas annulables dans l’interface.
- Dans Saisons, saisir un nouvel identifiant en minuscules sans espaces et dupliquer la saison courante en mini-pass. Dans Configuration, sélectionner une clé, remplacer la valeur au clavier, appliquer et confirmer. « Recharger » relit le JSON du monde. Les réglages complexes se font encore dans le fichier.

## Configuration et stockage

`serverconfig/starling-battlepass.toml` du monde porte enabled et adminLevel (2 à 4). Le fichier `starling-battlepass.json` à la racine du monde est initialisé au premier démarrage avec la date de départ Unix en secondes. Sauvegarder le monde et le JSON avant modification. Ne pas réutiliser un identifiant de saison. La configuration validée et les comptes sont conservés dans le SavedData de l’Overworld `data/starling_battlepass.dat`. Les éditions depuis le jeu écrivent le JSON par remplacement atomique. Un échec de lecture ou de validation laisse les règles précédentes actives. Une pause bloque les actions sans décaler automatiquement la date de fin.

| Clés JSON | Sens |
|---|---|
| id, start, days, name, texture | Identité, début UTC, durée (90 jours), titre, chemin d’illustration côté client |
| levels, prestiges, extra | 100 + 5 × 50 par défaut, plafond technique 2 000 |
| mode, minXp, maxXp, custom | FIXED, LINEAR, PROGRESSIVE quadratique ou CUSTOM avec un entier par niveau, prestiges compris |
| daily, weekly, seasonal, shared | 5, 10, 25, tirage individuel ou graine commune. Au plus 80 missions simultanées |
| goals, disabled, disabledCategories | Quantités par identifiant de mission, listes d’exclusions |
| difficultyWeights, xpByRank | Cinq poids et cinq montants d’XP de première étape |
| premium, legendary, includesPremium, premiumBonus | 1 000, 2 500, inclusion et bonus de 50 % |
| stacking, boostLimit, offlineExpiry | MAX, ADD ou LATEST, durée maximale en secondes, expiration hors ligne |
| potionSeconds, potionPower, cooldown | Durée, amplificateur à partir de 0 et délai en secondes |
| potionDurations, potionPowers, potionCooldowns | Tableaux facultatifs de dix valeurs dans l’ordre du catalogue |
| masterEffects, armorBonuses | Indices d’effets de la potion Maître et trois amplificateurs d’ensemble |
| rarities, colors | Indices pour les 50 objets et huit couleurs RGB décimales |
| secret, conditionAny | Conditions cumulées ou alternatives. Clés level, prestige, boss, mission, item:seasonal_heart, set:complete ou structure:fortress |
| events | Jusqu’à huit objets de même format sans imbrication. minimumLevel concerne le niveau principal |
| nodes | Identifiant, branche, x, y, coût, prérequis déclarés avant le nœud, récompense |
| rewards | Remplacements par parcours et niveau. Une seule alternative par lot |

Exemple de fragment à intégrer dans le fichier complet avant rechargement.

```json
{
  "secret": {"level": 30, "item:seasonal_heart": 1},
  "rewards": {
    "FREE:1": [
      {"kind":"item","value":"minecraft:emerald","amount":2},
      {"kind":"tokens","value":"","amount":10}
    ],
    "PREMIUM:5": [
      {"kind":"choice","value":"starling:runic_pickaxe,starling:celestial_shovel","amount":1}
    ]
  }
}
```

Les autres types sont xp (vanilla), boost (value est le pourcentage, amount la durée en secondes), title, cosmetic, key, unlock et bundle. Les quatre droits virtuels sont des compteurs persistants sans écran d’équipement. L’API Rules.registerReward associe un nom à un lot immuable au démarrage, sans commandes arbitraires. Les tables des minerais résident sous data/starling/loot_tables/blocks. Aucun placement naturel de minerai n’est enregistré.

## Écarts et validation restante

- Les 1 500 variantes proviennent de 150 cibles × 5 difficultés × 2 parcours (simple ou seconde étape de fabrication). Les 14 catégories suivent des répartitions proches des suggestions. Les donjons comptent les éliminations en structure, les quêtes sont des commandes d’artisanat et les boss incluent des élites. Les parcours ne possèdent pas encore tous les prérequis individuels, objectifs narratifs, récompenses optionnelles ou contrôles de disponibilité par monde demandés. Le mode commun utilise une graine partagée, sans synchronisation des remplacements manuels.
- Les bonus de potion Mage et du bâton utilisent la vision nocturne. Les statistiques d’armes, les matériaux des armures et plusieurs effets ne sont pas intégralement paramétrables. Les familles d’armures utilisent la même géométrie vanilla. Les coffres sont des blocs consommés à l’ouverture. Aucun système de familiers préexistant.
- L’interface d’administration reste simplifiée. Pas de gestion graphique exhaustive du catalogue, d’import/export par écran, de remise à zéro destructive, de calendrier automatique des saisons suivantes ni d’édition graphique de toutes les récompenses. Textes techniques, traductions, contrôles et ornements restent à compléter. Le tri du classement parcourt les comptes à chaque vue. Aucune mesure de charge.
- La file et l’historique partagent une sauvegarde, mais l’inventaire Minecraft est enregistré séparément. Tester les coupures brutales, les cas d’inventaire plein, le spam, les reconnexions et les changements de configuration. Ne pas promettre une transaction atomique entre fichiers. Tester la cohérence du lancer de trident, du tir des arcs, de l’enchantement, des potions et de la pose des blocs.

## Vérification reproductible

Avec Java 17 et le JAR Gson 2.10 déjà distribué par Gradle, exécuter `GSON_JAR=/chemin/gson-2.10.jar tools/check-battlepass.sh` puis `python3 tools/check-battlepass-assets.py`. Le premier lance explicitement les assertions de PassTest, indépendamment de la découverte de tests Gradle. Le second contrôle le catalogue, les clés, les fichiers de modèles et de butin et les dimensions PNG.

Pour reproduire la vérification, lancer `./gradlew build test`, `./gradlew runClient` et le serveur dédié après acceptation de l’EULA par le propriétaire. Tester les deux onglets créatifs, les langues, les échelles, deux clients avec différents droits et les commandes ci-dessus. Comparer les soldes et les objets avant et après sauvegarde. Capturer F2 dans docs/screenshots/interfaces/ uniquement après vérification réelle.

## Navigation après refonte graphique

- Dans Récompenses, cliquer sur l’écusson de niveau pour recentrer le parcours, sur le nom de la saison pour choisir une saison, sur le signe plus pour ouvrir Missions et sur le solde pour consulter la boutique. « Tout prendre » exclut les choix. Les flèches changent de page de six niveaux. Les offres affichent leur prix avant la confirmation.
- Catalogue ouvre les 50 vignettes numérotées. Survoler pour lire nom, rareté et état de découverte. Cliquer sur un objet pour ouvrir sa page de la collection intégrale. La flèche de gauche revient aux récompenses, les épées ouvrent les collections.
- Les petites icônes sous le menu donnent accès à l’arbre, aux saisons, à l’actualisation et, avec les droits nécessaires, à l’administration.
- Administration propose une recherche et un accès aux commandes. Sélectionner le joueur puis compléter son nom par une espace et une valeur. Une action rapide présélectionne la commande. Valider avec le bouton correspondant et relire la confirmation. Le bouton de duplication mène à la saisie du nouvel identifiant de saison. Le rechargement et la pause demandent confirmation.
- Les opérations comptent les entrées d’historique de la saison. Les lignes des joueurs affichent le solde en StarTokens. Le serveur ne fournit ni leur Pass individuel ni la progression moyenne de la maquette. La liste transmise reste limitée à cent comptes.

## Extension Citadelle du Néant

La bibliothèque compte désormais 1 515 missions. Voir [la distribution par niveau, les lots, les choix et la compatibilité des clés de récupération](../BATTLEPASS_UPDATE.md). Cette extension ajoute 50 objets distincts du premier catalogue BattlePass. Les missions de la Citadelle prennent place dans les tirages existants. La courbe fixe et les quotas par défaut sont conservés.
