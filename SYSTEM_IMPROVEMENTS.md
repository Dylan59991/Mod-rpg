# Audit des systèmes existants

Ces recommandations ne sont pas développées. Les constats renvoient à la base Java sous `com.dylan59991.starling`. Un risque technique reste distinct d’un incident reproduit. Les numéros 1 à 5 portent sur les fonctions, 6 à 10 sur la technique, 11 à 15 sur les extensions et 16 à 20 sur l’ergonomie.

| Nº | Système et constat vérifié | Évolution | Objet éventuel | Interface | Intérêt | Anciennes sauvegardes | Difficulté | Priorité |
|---|---|---|---|---|---|---|---|---|
| 1 | Prestige, Account.Progress.prestige calcule déjà le rang | Ajouter des défis différents à chaque prestige | Écu de défi | Frise de défis | Varier les niveaux 101 à 350 | Déduire le rang existant | Moyenne | Moyenne |
| 2 | Choix, Rules.check autorise un choix par lot | Gérer plusieurs groupes indépendants | Aucun | Sélecteur par groupe | Composer une récompense utile | Conserver les clés historiques | Moyenne | Haute |
| 3 | Missions, Missions.Task possède déjà plusieurs étapes ordonnées | Permettre deux suites alternatives après une étape | Aucun | Aperçu des branches | S’adapter au style du joueur | Étapes existantes linéaires | Haute | Moyenne |
| 4 | Équipement, Citadel.makeItem utilise les tiers vanilla | Faire progresser la maîtrise par famille | Marque de maîtrise | Jauge sur fiche | Récompenser la pratique | Maîtrise initialisée à zéro | Moyenne | Moyenne |
| 5 | Reliques, VoidEvents applique un bonus en main secondaire | Éveiller une relique par défi sans ajouter de slot | Cœur éveillé | Carnet des défis | Diversifier les bonus | État dormant par défaut | Moyenne | Moyenne |
| 6 | Reforge, Adventure.service modifie Solidité en main | Valider une empreinte de pile avant paiement | Aucun | Devis signé par le serveur | Éviter une modification de la mauvaise pile | Aucune migration | Faible | Haute |
| 7 | Fusion, Adventure.service traite une paire de matériaux | Indexer les couples admis à la lecture des recettes | Catalyseur | Aperçu du résultat | Étendre les recettes sans recherche répétée | Recette initiale conservée | Moyenne | Moyenne |
| 8 | Économie, BattleData conserve des soldes individuels | Agréger entrées et sorties par jour sans analyser les historiques à chaque requête | Aucun | Bilan opérateur | Mesurer les sources d’inflation | Démarrer les séries à la mise à jour | Moyenne | Haute |
| 9 | Classement, VoidWire trie toutes les fiches par requête | Entretenir un top dix invalidé lors des changements | Aucun | Même classement | Réduire le travail par ouverture | Recalcul au démarrage | Moyenne | Haute |
| 10 | Inventaire, VoidEvents.collect vérifie périodiquement les piles | Indexer les objets par identité et limiter les vérifications de secours | Aucun | Aucun changement | Réduire les comparaisons par joueur | Aucune migration | Faible | Moyenne |
| 11 | Recyclage, Malakar propose fusion et réparation | Convertir des doubles sans effacer les découvertes | Poudre de récupération | Confirmation de démontage | Valoriser les doublons | Exclure les objets inconnus | Moyenne | Moyenne |
| 12 | Armures, le premier ensemble requiert quatre pièces | Ajouter des paliers de deux et trois pièces | Aucun | Résumé de panoplie | Encourager les tenues mixtes | Lire les pièces portées | Moyenne | Moyenne |
| 13 | Gemmes, les armes utilisent des propriétés fixes | Porter une gemme liée à un équipement identifié | Gemme de garde | Atelier de sertissage | Personnaliser les armes | Aucun emplacement occupé par défaut | Haute | Moyenne |
| 14 | Coffres, Adventure.chest applique un délai personnel | Pondérer les trouvailles selon les découvertes manquantes | Aucun | Chances expliquées | Limiter les séries de doublons | Utiliser Journey.items | Moyenne | Haute |
| 15 | Familiers, Journey.pet stocke un rang de soin | Choisir une spécialité évolutive avec une compétence active | Médaille de dressage | Fiche du familier | Donner un rôle tactique | Conserver le rang de soin | Haute | Moyenne |
| 16 | Collections, Orak attribue déjà cinq paliers | Afficher le prochain palier directement sur les cases manquantes | Aucun | Indicateur de palier | Préparer le prochain échange | Calcul à la lecture | Faible | Haute |
| 17 | Encyclopédie, VoidScreen présente le texte par zone | Relier chaque fiche aux créatures observées | Aucun | Index croisé | Retrouver un adversaire | Masquer les entrées inconnues | Moyenne | Moyenne |
| 18 | Téléportation, la carte conserve un marqueur pendant l’ouverture | Mémoriser les trois dernières destinations autorisées | Aucun | Raccourcis de retour | Réduire les manipulations | Historique vide | Faible | Moyenne |
| 19 | Marchés, Adventure.offer applique une rotation de six heures | Montrer l’échéance et le calcul de la remise | Aucun | Horloge dans la boutique | Comprendre les changements de prix | Dérivé de l’heure serveur | Faible | Haute |
| 20 | HUD, VoidClient fixe la barre en haut à droite | Permettre l’ancrage et une échelle locale | Aucun | Aperçu des quatre coins | Éviter le chevauchement avec les barres de boss | Position actuelle par défaut | Faible | Haute |
