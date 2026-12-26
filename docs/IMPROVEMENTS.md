# Évolutions possibles de l’onglet Starling

Aucune proposition autorisée ou implémentée. Priorités indicatives, à réexaminer avec le volume de contenu. Mesurer les coûts avant toute optimisation.

| Groupe | Proposition | Intérêt | Difficulté | Priorité |
|---|---|---|---|---|
| Fonction 1 | Recherche locale | Retrouver un objet parmi les seuls contenus Starling | Faible | Haute |
| Fonction 2 | Tri par rareté | Comparer les paliers d’équipement | Moyenne | Moyenne |
| Fonction 3 | Filtre par métier | Isoler les ingrédients utiles à un artisan | Haute | Moyenne |
| Fonction 4 | Favoris locaux | Accéder rapidement aux outils fréquents | Haute | Basse |
| Fonction 5 | Retour à la dernière sélection | Reprendre une construction après fermeture | Moyenne | Moyenne |
| Technique 1 | Préclasser les entrées statiques | Éviter les tris répétés lors des reconstructions | Faible | Moyenne |
| Technique 2 | Indexer les variantes par famille | Éviter les parcours complets du registre | Moyenne | Moyenne |
| Technique 3 | Générer les variantes actives seules | Réduire les piles inutilisées pour les options désactivées | Moyenne | Haute |
| Technique 4 | Dédupliquer les identifiants à la génération | Éviter les vérifications répétées à l’ouverture | Faible | Haute |
| Technique 5 | Mutualiser les métadonnées immuables | Limiter la mémoire sans partager d’ItemStack mutable | Moyenne | Basse |
| Extension 1 | Catalogue des ensembles | Visualiser les équipements assortis | Moyenne | Moyenne |
| Extension 2 | Guide de recettes lié | Passer d’un objet à sa fabrication | Haute | Haute |
| Extension 3 | Galerie des variantes de blocs | Aider à préparer une palette de construction | Moyenne | Moyenne |
| Extension 4 | Vitrine des nouveautés | Repérer les ajouts de la dernière version | Faible | Basse |
| Extension 5 | Sélection de kits de test | Accélérer les essais de builds en créatif | Haute | Basse |
| Visuel 1 | Icône Starling dédiée | Distinguer le mod des ressources vanilla | Faible | Haute |
| Visuel 2 | Repères de catégories | Faciliter le balayage de la grille | Moyenne | Moyenne |
| Visuel 3 | Infobulles à deux niveaux | Réserver les détails à la touche Maj | Faible | Haute |
| Visuel 4 | Symboles de rareté | Éviter une dépendance à la perception des couleurs | Faible | Haute |
| Visuel 5 | Indicateur de page lisible | Aider à se situer avec beaucoup de mods | Moyenne | Moyenne |

## Série 2 — BattlePass, propositions sans autorisation

| Groupe | Proposition | Intérêt | Difficulté | Priorité |
|---|---|---|---|---|
| Fonction 1 | Épingler trois objectifs | Préparer une sortie | Faible | Haute |
| Fonction 2 | Calendrier local des rotations | Anticiper les changements de jour | Faible | Moyenne |
| Fonction 3 | Comparer deux parcours de nœuds | Évaluer les coûts avant dépense | Moyenne | Haute |
| Fonction 4 | Journal personnel filtrable par source | Comprendre les variations de solde | Moyenne | Haute |
| Fonction 5 | Préférences de notification | Limiter les interruptions | Faible | Moyenne |
| Technique 1 | Cache de classement invalidé au gain | Réduire les tris serveur | Moyenne | Haute |
| Technique 2 | Index des objectifs par événement | Réduire le travail par action | Moyenne | Haute |
| Technique 3 | Synchronisation différentielle | Réduire les octets transmis | Haute | Moyenne |
| Technique 4 | Seuils cumulés précompilés | Accélérer la recherche du niveau | Faible | Moyenne |
| Technique 5 | Profilage des sauvegardes volumineuses | Identifier les ralentissements | Moyenne | Haute |
| Extension 1 | Saisons de guilde | Encourager les objectifs communs | Haute | Moyenne |
| Extension 2 | Mode découverte des archives | Présenter les anciennes saisons aux nouveaux | Moyenne | Basse |
| Extension 3 | Exposition de parcours terminés | Partager ses choix de progression | Moyenne | Basse |
| Extension 4 | Défis en binôme | Favoriser les styles complémentaires | Haute | Moyenne |
| Extension 5 | Contrats de bâtisseur saisonniers | Inclure les spécialistes du décor | Haute | Moyenne |
| Visuel 1 | Mode de mouvement réduit | Limiter l’inconfort des animations | Faible | Haute |
| Visuel 2 | Navigation intégrale au clavier | Faciliter l’accessibilité | Moyenne | Haute |
| Visuel 3 | Taille de texte indépendante | Améliorer la lecture sur petit écran | Moyenne | Haute |
| Visuel 4 | Aperçu des teintures en situation | Comparer les palettes portées | Haute | Basse |
| Visuel 5 | Retour sonore différencié | Distinguer une validation d’un refus | Faible | Moyenne |

## Série 3 — détection des structures, sans autorisation

| Groupe | Proposition | Intérêt | Difficulté | Priorité |
|---|---|---|---|---|
| Fonction 1 | Historique des lieux visités | Retrouver les étapes d’une exploration | Moyenne | Haute |
| Fonction 2 | Objectif de première visite | Distinguer découverte et retour | Faible | Haute |
| Fonction 3 | Filtre par dimension | Lire les objectifs locaux | Faible | Moyenne |
| Fonction 4 | Décompte de variantes | Encourager la diversité des visites | Moyenne | Moyenne |
| Fonction 5 | Indices de biome | Guider sans révéler de coordonnées | Moyenne | Moyenne |
| Technique 1 | Inclure la dimension dans le suivi des chunks | Détecter un changement à coordonnées égales | Faible | Haute |
| Technique 2 | Contrôle d’entrée à l’intérieur d’un chunk | Détecter les petites structures | Moyenne | Haute |
| Technique 3 | Test Forge sur une structure connue | Détecter une régression de registre | Moyenne | Haute |
| Technique 4 | Identifiants avec espace de noms | Éviter les collisions entre mods | Moyenne | Haute |
| Technique 5 | Mesure des requêtes de structure | Quantifier leur coût serveur | Faible | Moyenne |
| Extension 1 | Objectifs par groupe de structures | Accepter plusieurs destinations | Moyenne | Haute |
| Extension 2 | Parcours interdimensionnel | Combiner plusieurs mondes | Moyenne | Moyenne |
| Extension 3 | Visites synchronisées | Encourager l’exploration en groupe | Haute | Basse |
| Extension 4 | Objectif de salle spécifique | Explorer en détail un monument | Haute | Moyenne |
| Extension 5 | Série de visites sans mort | Offrir un défi de survie | Moyenne | Basse |
| Visuel 1 | Icône de structure découverte | Identifier le lieu d’un coup d’œil | Faible | Moyenne |
| Visuel 2 | Mention du biome en infobulle | Situer les découvertes | Faible | Moyenne |
| Visuel 3 | État explicite de lieu inconnu | Préserver le mystère du Pass secret | Faible | Haute |
| Visuel 4 | Code visuel par dimension | Distinguer les mondes | Faible | Moyenne |
| Visuel 5 | Vue compacte du carnet | Améliorer la lisibilité à petite échelle | Moyenne | Moyenne |
