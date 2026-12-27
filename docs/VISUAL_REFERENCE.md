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

## BattlePass — aperçus hors jeu

Le propriétaire a fourni les trois visuels de référence dans le chat. Les originaux ne sont pas disponibles sous forme de fichiers dans le dépôt. L’en-tête est une nouvelle illustration générée de château et de dragon. Les textes et les commandes sont séparés. Les cadres, glyphes, silhouettes, effets lumineux, bannières, polices et illustrations des offres sont simplifiés. Le panneau d’administration privilégie une liste de joueurs et des actions directes.

- [Récompenses](previews/battlepass/rewards.png) — composition illustrative hors jeu avec les objets du dépôt, un compte de test au niveau 12 et les trois parcours publics.
- [Administration](previews/battlepass/admin.png) — composition hors jeu des commandes avec un compte fictif.
- [Catalogue](previews/battlepass/items.png) — planche des PNG dans l’ordre de la référence. Les blocs présentent la face latérale.
- [Bannière](../src/main/resources/assets/starling/textures/gui/battlepass.png) — illustration générée sans texte.

Aucune de ces images ne provient de Minecraft. Vérifier les proportions et la lisibilité à chaque échelle, tous les états des parcours et les menus de gestion. Consulter le [protocole](BATTLEPASS.md).

## Vérification en solo après correction du registre

Captures F2 réelles, sans retouche, Forge 47.4.0, Minecraft 1.20.1 en français, échelle 2. Elles complètent les aperçus précédents. Monde créatif de test avec le compte local Dev.

- [Survol de l’étoile](screenshots/creative-tab/starling-survol.png) et [onglet Starling ouvert](screenshots/creative-tab/starling-ouvert.png) sur la page 2 de l’inventaire.
- [Catalogue Starling BattlePass](screenshots/creative-tab/battlepass.png) et [fin du catalogue](screenshots/creative-tab/battlepass-fin.png) avec l’infobulle du Cœur de Saison, objet 50/50.
- [Parcours au niveau 0](screenshots/interfaces/battlepass-depart.png) et [missions actives](screenshots/interfaces/battlepass-missions.png).
- [Administration](screenshots/interfaces/battlepass-admin.png) après attribution de 12 650 XP au compte de test.
- [Niveau 12 après récupération](screenshots/interfaces/battlepass-niveau-12.png) puis [après reconnexion](screenshots/interfaces/battlepass-reconnexion.png). Les cases 11 et 12 restent cochées et le solde reste de 120 StarTokens.

L’affichage français conserve quelques identifiants techniques dans les missions. Le bonus total et le bonus individuel affichent tous deux +25 % pour le seul bonus actif. Pas de validation exhaustive des résolutions, des autres langues, des sons ou des armures portées.

## Refonte illustrée — véritables captures F2

Minecraft 1.20.1, Forge 47.4.0, monde solo de développement, compte Dev, langue française, échelle 2. Images PNG originales prises dans le jeu, sans retouche. Le tutoriel Minecraft a été masqué pour la séance. Comparer aux [récompenses précédentes](screenshots/interfaces/battlepass-niveau-12.png) et à [l’ancien panneau](screenshots/interfaces/battlepass-admin.png). Les anciennes captures restent des archives de leur version.

| Vue | Observation |
|---|---|
| [Récompenses](screenshots/interfaces/starling-parcours.png) | Niveau 17 centré, 150 / 1 000 XP, 135 StarTokens. Les trois parcours publics et les deux offres sont visibles. |
| [Page précédente](screenshots/interfaces/starling-reclamations.png) | Niveaux 9 à 14. Les coches vertes signalent les récompenses gratuites obtenues jusqu’au niveau 12. |
| [Administration](screenshots/interfaces/starling-administration.png) | Actions rapides, saison, liste des joueurs et statistiques du monde de test. |
| [Catalogue 1 280 × 720](screenshots/interfaces/starling-catalogue-16-9.png) | Les 50 entrées restent visibles en format large. |
| [Catalogue 1 280 × 854](screenshots/interfaces/starling-catalogue.png) | Après redimensionnement de la même fenêtre. Les icônes grandissent et les noms longs sont répartis sur deux lignes. |

Les dessins du dragon, du roi, du chevalier, de la marque, des écussons et des objets sont recréés. Les caractères, les ornements, les proportions et les illustrations diffèrent des originaux. Les références du propriétaire restent la cible. Collections et Catalogue donnent accès à des systèmes existants. Des raccourcis remplacent certaines entrées de la maquette. Les montants, lots, statistiques et états correspondent aux données réelles disponibles. Les boutons d’import/export, de remise à zéro et de fin de saison ne figurent pas dans cet écran. La validation artistique du propriétaire demeure ouverte.
