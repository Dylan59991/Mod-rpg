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

## Série 4 — interfaces du BattlePass, en attente d’accord

| Groupe | Proposition | Intérêt | Difficulté | Priorité |
|---|---|---|---|---|
| Fonction 1 | Saut au premier lot disponible | Raccourcir les recherches après un achat | Faible | Haute |
| Fonction 2 | Résumé avant récupération groupée | Anticiper la place nécessaire | Moyenne | Haute |
| Fonction 3 | Comparaison avec la pièce équipée | Évaluer un gain avant de choisir | Moyenne | Moyenne |
| Fonction 4 | Liens vers les niveaux d’obtention | Préparer une collection ciblée | Moyenne | Haute |
| Fonction 5 | Aperçu des changements administratifs | Contrôler les anciennes et nouvelles valeurs ensemble | Moyenne | Haute |
| Technique 1 | Regrouper les miniatures dans un atlas | Diminuer les changements de texture | Moyenne | Moyenne |
| Technique 2 | Mesurer le temps de rendu par écran | Isoler les ralentissements sur petit GPU | Faible | Haute |
| Technique 3 | Invalider les libellés à chaque changement de langue | Réutiliser les mesures de texte entre deux vues | Moyenne | Moyenne |
| Technique 4 | Préparer les zones de clic au changement de page | Réduire les allocations par image | Moyenne | Moyenne |
| Technique 5 | Vérifier les débordements sur une grille de résolutions | Détecter les régressions avant publication | Haute | Haute |
| Extension 1 | Cabine d’essayage du Pass | Prévisualiser les trois armures en rotation | Haute | Moyenne |
| Extension 2 | Planche d’insignes de prestige | Voir ses décorations par saison | Moyenne | Moyenne |
| Extension 3 | Registre de prêts de démonstration | Suivre les essais temporaires en arène | Haute | Basse |
| Extension 4 | Vue publique des trophées choisis | Partager ses exploits sans publier son solde | Haute | Basse |
| Extension 5 | Éditeur de thèmes locaux | Permettre une personnalisation par serveur | Haute | Basse |
| Visuel 1 | Mode de contraste renforcé | Faciliter la lecture des petites valeurs | Moyenne | Haute |
| Visuel 2 | Loupe de miniature au survol | Distinguer les gravures des armes | Faible | Moyenne |
| Visuel 3 | Position personnalisable des notifications | Éviter de couvrir les illustrations | Moyenne | Basse |
| Visuel 4 | Soulignement du prix insuffisant | Expliquer le refus avant confirmation | Faible | Haute |
| Visuel 5 | Repère de défilement dans la liste des joueurs | Rendre visibles les entrées hors cadre | Faible | Moyenne |

## Série 5 — Citadelle du Néant

[Étude détaillée](../SYSTEM_IMPROVEMENTS.md). Validation du propriétaire requise avant développement.

| Nº | Proposition et intérêt | Difficulté | Priorité |
|---|---|---|---|
| 1 | Fonction • Ajouter des défis différents à chaque prestige — Varier les niveaux 101 à 350 | Moyenne | Moyenne |
| 2 | Fonction • Gérer plusieurs groupes indépendants — Composer une récompense utile | Moyenne | Haute |
| 3 | Fonction • Permettre deux suites alternatives après une étape — S’adapter au style du joueur | Haute | Moyenne |
| 4 | Fonction • Faire progresser la maîtrise par famille — Récompenser la pratique | Moyenne | Moyenne |
| 5 | Fonction • Éveiller une relique par défi sans ajouter de slot — Diversifier les bonus | Moyenne | Moyenne |
| 6 | Technique • Valider une empreinte de pile avant paiement — Éviter une modification de la mauvaise pile | Faible | Haute |
| 7 | Technique • Indexer les couples admis à la lecture des recettes — Étendre les recettes sans recherche répétée | Moyenne | Moyenne |
| 8 | Technique • Agréger entrées et sorties par jour sans analyser les historiques à chaque requête — Mesurer les sources d’inflation | Moyenne | Haute |
| 9 | Technique • Entretenir un top dix invalidé lors des changements — Réduire le travail par ouverture | Moyenne | Haute |
| 10 | Technique • Indexer les objets par identité et limiter les vérifications de secours — Réduire les comparaisons par joueur | Faible | Moyenne |
| 11 | Extension • Convertir des doubles sans effacer les découvertes — Valoriser les doublons | Moyenne | Moyenne |
| 12 | Extension • Ajouter des paliers de deux et trois pièces — Encourager les tenues mixtes | Moyenne | Moyenne |
| 13 | Extension • Porter une gemme liée à un équipement identifié — Personnaliser les armes | Haute | Moyenne |
| 14 | Extension • Pondérer les trouvailles selon les découvertes manquantes — Limiter les séries de doublons | Moyenne | Haute |
| 15 | Extension • Choisir une spécialité évolutive avec une compétence active — Donner un rôle tactique | Haute | Moyenne |
| 16 | Ergonomie • Afficher le prochain palier directement sur les cases manquantes — Préparer le prochain échange | Faible | Haute |
| 17 | Ergonomie • Relier chaque fiche aux créatures observées — Retrouver un adversaire | Moyenne | Moyenne |
| 18 | Ergonomie • Mémoriser les trois dernières destinations autorisées — Réduire les manipulations | Faible | Moyenne |
| 19 | Ergonomie • Montrer l’échéance et le calcul de la remise — Comprendre les changements de prix | Faible | Haute |
| 20 | Ergonomie • Permettre l’ancrage et une échelle locale — Éviter le chevauchement avec les barres de boss | Faible | Haute |
