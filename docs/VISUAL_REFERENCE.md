# Références visuelles et historique

## 0.1.0 — onglet créatif

Aucune référence antérieure, capture réelle, interface personnalisée ni texture validée. Rendu attendu dans l’inventaire vanilla, avec l’étoile du Nether (minecraft:nether_star) et le libellé Starling en français et anglais. Position déterminée par Forge et les autres onglets. [Schéma non testé](previews/creative-tab.md). Validation visuelle en attente.

### Contrôle en jeu

1. Avec le JDK 17, lancer `./gradlew build test` puis `./gradlew runClient`. Créer un monde de test en créatif.
2. En français, ouvrir l’inventaire avec E, parcourir les pages Forge, survoler l’étoile et vérifier l’infobulle Starling. Capturer l’inventaire avec le survol.
3. Ouvrir l’onglet. Contrôler le titre Starling, l’icône et l’unique étoile temporaire. Vérifier la prise de l’objet et l’absence de doublon dans la recherche. Capturer la vue ouverte.
4. Refaire en English (US), vérifier les deux libellés, puis rouvrir l’inventaire. Conserver les captures F2 issues de run/screenshots dans [creative-tab](screenshots/creative-tab/) avec langue, état et version. Lier et légender ici puis dans le rapport.

## Protocole permanent

Pour chaque système, montrer dans le chat des captures réelles légendées de l’ensemble, des détails, du contexte en jeu, des états et interactions importants. Adapter le nombre au système. Ajouter avant/après pour les modifications autorisées. Respecter exactement tailles, positions, couleurs, textures, icônes, modèles et comportement. Archiver et publier les originaux avec le changement, en conservant l’historique.

Créer seulement les répertoires nécessaires dans screenshots/ parmi creative-tab, interfaces, items, blocks, weapons, armors, skills, magic, quests, dungeons, bosses et hud. En l’absence de jeu, expliquer le blocage, présenter les textures disponibles, fournir si possible un aperçu fidèle explicitement non testé dans previews/ et expliquer comment vérifier en jeu. Ne jamais fabriquer une capture ni conclure à une validation visuelle. Utiliser des liens si affichage impossible. Pour un système technique, fournir un schéma si utile.
