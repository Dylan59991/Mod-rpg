# BattlePass et Citadelle

Les 100 niveaux de base, cinq prestiges, multiplicateurs, achats, mini-pass, collections d’origine et arbre de récompenses restent en place. Courbe fixe vérifiée à 100 000 XP pour 100 niveaux. La bibliothèque passe de 1 500 à 1 515 missions. Les 15 objectifs `citadel_*` sont éligibles aux tirages journaliers et hebdomadaires selon leur difficulté. Ils partagent les places des cinq et dix missions, sans quota garanti. Les affectations existantes restent jusqu’à expiration. On peut exclure la catégorie `citadel` dans `disabledCategories`.

## Lots

Cliquer sur un niveau pour examiner les emplacements. Le bouton + récupère une entrée, le bouton inférieur le reste du lot. Les choix nécessitent une sélection. Le bouton global ignore les lots dont un choix reste à faire. Les filtres locaux montrent le lot entier, sa part Citadelle ou les éléments restants.

La clé historique `PARCOURS:niveau` clôt le lot, y compris pour un ancien compte. Une entrée isolée utilise `PARCOURS:niveau#index`, indexé à partir de zéro. La validation vérifie saison, niveau, possession, index, choix et capacité du courrier. Les requêtes passent sur le fil serveur. La boîte persistante accepte 8 192 entrées. Éviter de réordonner les lots ouverts pendant une saison. Donner un autre identifiant à une saison qui remplace son catalogue. Les historiques d’un compte et sa livraison ne constituent pas une transaction disque atomique en cas d’arrêt brutal.

Dans `starling-battlepass.json` du monde, chaque entrée de `rewards` remplace le lot du parcours et du niveau indiqués. Une à dix récompenses après expansion, un choix au maximum. Exemple à intégrer dans le JSON d’un monde de test.

```json
{"rewards":{"FREE:5":[{"kind":"item","value":"starling:void_fragment","amount":2},{"kind":"tokens","value":"","amount":10}]}}
```

Sans surcharge, les niveaux 25, 50, 75 et 100 contiennent respectivement 4, 5, 6 et 9 récompenses. Des ressources complètent les deux derniers lots. La table indique uniquement la nouvelle entrée principale de chaque palier. Les clés et les sceaux n’accordent aucune victoire. Les types pet et mount sont des droits enregistrés au compte.

| Niveau | Gratuit | Premium | Légendaire | Secret |
|---|---|---|---|---|
| 5 | Fragment du Néant | Cristal abyssal | Essence de corruption | Éclat dimensionnel |
| 10 | Cristal abyssal | Cristal abyssal | Essence de corruption | Éclat dimensionnel |
| 15 | Essence de corruption | Cristal abyssal | Essence de corruption | Éclat dimensionnel |
| 20 | Éclat dimensionnel | Cristal abyssal | Essence de corruption | Éclat dimensionnel |
| 25 | Poussière stellaire | Anneau des Abysses | Essence de corruption | Éclat dimensionnel |
| 30 | Lingot du Néant | Collier de résistance | Essence de corruption | Éclat dimensionnel |
| 35 | Potion de purification | Ceinture dimensionnelle | Essence de corruption | Éclat dimensionnel |
| 40 | Potion de corruption | Talisman de corruption | Essence de corruption | Éclat dimensionnel |
| 45 | Élixir de force | Boucle temporelle | Essence de corruption | Éclat dimensionnel |
| 50 | Élixir d'endurance | Lame du Néant | Essence de corruption | Éclat dimensionnel |
| 55 | Pioche abyssale | Épée spectrale | Marteau dimensionnel | Éclat dimensionnel |
| 60 | Hache dimensionnelle | Faux des Âmes | Hache de l'Oblivion | Éclat dimensionnel |
| 65 | Pelle spectrale | Arc abyssal | Bâton de l'Infini | Éclat dimensionnel |
| 70 | Clé de la Citadelle | Trident de corruption | Armure de l'Infini | Éclat dimensionnel |
| 75 | Clé des salles secrètes | Dagues des Ombres | Armure royale | Éclat dimensionnel |
| 80 | Casque du Néant | Lance astrale | Sceau de la Force | Éclat dimensionnel |
| 85 | Plastron abyssal | Armure du Gardien | Sceau de la Vie | Fragment de l'Infini |
| 90 | Jambières spectrales | Armure corrompue | Sceau de la Magie | Couronne du Néant |
| 95 | Bottes dimensionnelles | Cœur du Néant | Sceau de l'Espace | Trophée de Nékravos |
| 100 | Canne de téléportation | Orbe dimensionnel | Artefact d'invocation | Totem d'Oblivion |
