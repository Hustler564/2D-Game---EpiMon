# Utilisation de l'IA dans le projet

Nous avons fait ce jeu à trois, et nous avons utilisé l'IA comme un outil de
travail : Claude (d'Anthropic) comme assistant de programmation, et Grok pour
générer certaines images. Ce document dit ce qui vient de nous, ce que l'IA
nous a aidés à faire, et comment nous l'avons utilisée.

## Ce qui vient de nous

- L'idée du jeu et l'univers (le campus, les bugs, Le Pédago de ouf).
- La conception : le découpage en classes, l'héritage, le choix des patterns.
- La base du code, écrite sur nos branches Git : les entités et les ennemis,
  les types et les compétences, les stratégies d'IA des ennemis, les
  collisions, le déplacement du joueur, le chargement des cartes, et les tests
  de ces classes.
- Les fonds des cartes, faits avec Blender, et leur mise en place dans Tiled
  (collisions, portes, objets).
- Les décisions : ce qu'on garde, ce qu'on retire, et le retour à une version
  plus simple.
- Les essais du jeu sur nos machines et le dépôt Git (branches, commits,
  fusion du travail de chacun).

## Ce que l'IA nous a aidés à faire

| Sujet | Aide apportée |
|---|---|
| Code Java | À partir de notre base et de nos demandes : écrire avec nous les parties ajoutées à la fin (objets et inventaire, capture, équipe d'EpiMons, tour de combat, écrans LibGDX), expliquer des notions, corriger des bugs. |
| Simplification | Retirer des fonctionnalités et raccourcir des classes quand nous avons réduit le projet. |
| Tests | Compléter nos tests JUnit et trouver des cas limites auxquels nous n'avions pas pensé. |
| Images et son | Sprites, police, logo et musique avec Claude. Certaines images avec Grok. |
| Documentation | Aide à la rédaction du README, du GDD, des diagrammes UML, de la Javadoc et du diaporama de soutenance. |

## Comment nous l'avons utilisée

1. On part de notre code et de nos idées, et on demande une chose précise à la
   fois.
2. On essaie chaque version sur nos machines. Quand quelque chose ne va pas, on
   le fait corriger. Exemples : le joueur pouvait marcher sur un arbre, le
   personnage qui soigne avait disparu, les trois EpiMons de départ se
   ressemblaient trop.
3. On refuse ce qui est trop compliqué. Nous avons fait retirer des
   fonctionnalités pour garder un code court.
4. On vérifie avec les tests unitaires, qui tournent à chaque push.
5. On ne garde pas de code qu'on ne sait pas expliquer.
