# Protection de l’identité Starling

Protéger textures des objets, blocs, armes et armures, modèles 3D, interfaces, menus RPG, HUD, animations, icônes, polices, couleurs, sons, dimensions, positions et chemins. Ne jamais supprimer, remplacer, redimensionner, déplacer ou modifier une ressource existante sans accord explicite. Signaler les textures manquantes au propriétaire, sans substitut automatique.

Les captures antérieures sont des références officielles. Comparer toute nouvelle interface au style établi. Préserver les rendus et chemins historiques. Suivre [le protocole visuel](VISUAL_REFERENCE.md). Aucune texture Starling au démarrage du projet. L’icône temporaire utilise directement le rendu vanilla.

## BattlePass

Les trois images du propriétaire (récompenses, administration, catalogue) sont les références artistiques du BattlePass. Conserver argent, or et violet, ambiance de forteresse crépusculaire et hiérarchie. Les nouveaux PNG sont des créations pour cette version, sans validation visuelle du propriétaire à ce stade. Ne pas intégrer les maquettes comme écrans statiques.

## Refonte autorisée des visuels BattlePass

Le propriétaire a autorisé la reprise des interfaces et textures, icônes incluses, à partir de ses trois images. Les nouvelles illustrations sont des recréations. Distinguer les planches de travail et les captures F2. La marque Starling BattlePass fait partie de l’écusson illustré. Les autres libellés, montants, états et actions sont rendus séparément.

- Conserver les chemins existants des textures des objets (32 × 32), faces de blocs (16 × 16) et de la bannière de saison.
- Les miniatures dans `assets/starling/textures/gui/pass/catalog/` font 128 × 128 et portent les identifiants du catalogue. Vérifier les deux représentations lors de toute retouche autorisée.
- Les panneaux, bordures et pictogrammes sont des PNG individuels dans `textures/gui/pass/`. Le fichier `font/court.json` décrit les glyphes de `textures/font/court.png`. Conserver les accents et contrôler les langues française et anglaise.
- L’autorisation ne couvre aucun changement de gameplay. Les armures portées conservent leurs couches antérieures.

## Références de la Citadelle

Conserver la direction des six planches du propriétaire, forteresse, vue d’ensemble, dialogue, inventaire, personnages et matériaux. Les illustrations découpées de ces références sont des ressources graphiques. Les textes, états, boutons et valeurs sont produits par le jeu. Les captures F2 seules attestent du rendu du client. Ne pas confondre l’illustration d’accueil avec une photographie du terrain. Les indices i1 à i50, b1 à b52 et r1 à r30 servent à relier le catalogue aux textures. Préserver les canaux alpha et les métadonnées des textures animées. Les trois sons Ogg du module sont des créations originales.
