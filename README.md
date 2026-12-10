# EpiMon - Survival of the Git-test

Projet 2D Game (T-JAV-501) de l'équipe ShadowForge.

EpiMon est un petit RPG en vue de dessus, écrit en Java avec LibGDX. Après un
`git push --force` raté, les bugs ont pris vie sur le campus : ce sont les
EpiMons. Le joueur est un étudiant. Il choisit un premier EpiMon, explore cinq
salles, ramasse des objets et capture d'autres EpiMons pour monter son équipe.
Ses EpiMons combattent au tour par tour, gagnent des niveaux, puis affrontent
le boss final, Le Pédago de ouf, en salle serveur.

Le projet est volontairement petit. Le but est de montrer une conception
orientée objet claire, testée et que toute l'équipe sait expliquer.

## Lancer le jeu

Il faut Java 17 ou plus récent (nous développons avec Java 25). Gradle n'a pas
besoin d'être installé : le wrapper fourni dans le dépôt le télécharge au
premier lancement. Le jeu se lance de la même façon sous Windows, macOS et
Linux.

Windows (PowerShell) :

```powershell
.\gradlew.bat lwjgl3:run
```

macOS / Linux :

```bash
./gradlew lwjgl3:run
```

Si le terminal répond « permission denied » : `chmod +x gradlew`, puis relancer.

## Commandes

| Touche | Action |
|---|---|
| Flèches ou ZQSD | Se déplacer, choisir dans un menu |
| Entrée ou Espace | Valider, passer au message suivant |
| E | Parler à un personnage |
| T | Voir l'équipe et choisir l'EpiMon de tête |
| I | Ouvrir ou fermer le sac |
| Échap | Retour (menu de combat, sac), menu principal depuis la carte |
| M | Couper ou remettre la musique |
| F11 | Plein écran |

Marcher sur un objet le ramasse. Toucher un EpiMon lance le combat.

## Règles du jeu

- **Départ** : après une courte introduction, le joueur choisit un EpiMon
  parmi trois : Javabot (Backend, résistant mais lent), Pixelle (Frontend,
  rapide mais fragile) ou Gitou (Git / Réseau, équilibré).
- **Équipe** : jusqu'à 6 EpiMons. Celui de tête combat. S'il est K.O., le
  joueur en envoie un autre. Si toute l'équipe est K.O., la partie est perdue.
- **Tour de combat** : le joueur choisit ATTAQUE, OBJETS, CAPTURER, EPIMONS
  (changer d'EpiMon) ou FUITE. Le plus rapide des deux combattants joue en
  premier.
- **Dégâts** : `puissance x attaque / (défense x 4)`, multiplié par
  l'efficacité du type. Une attaque fait au moins 1 dégât et peut rater selon
  sa précision.
- **Types** : trois types forment un triangle, comme feu / eau / plante.
  Backend bat Frontend, Frontend bat Git / Réseau, Git / Réseau bat Backend.
  Fort : dégâts x2. Faible : dégâts x0,5. Le quatrième type, Vibe Code, est
  neutre.
- **Capture** : une Pull Request capture un EpiMon. La chance va de 30 % (EpiMon
  en pleine forme) à 90 % (EpiMon presque K.O.). L'EpiMon capturé est soigné
  et rejoint l'équipe. Le boss ne se capture pas.
- **Objets** : Café (+30 PV), Super Café (+80 PV), Clé USB (+3 attaque),
  Câble RJ45 (+3 défense), Pull Request (capture).
- **Soin** : le barista de la cafétéria et l'étudiante de la salle de
  soutenance soignent toute l'équipe, même les EpiMons K.O. (touche E).
- **Progression** : l'EpiMon qui gagne un combat reçoit l'XP. Tous les 60 XP,
  il gagne un niveau (+8 PV max, +2 attaque, +2 défense). Les EpiMons sauvages
  ont aussi un niveau, de 1 dans la cour à 5 en salle serveur.
- **Fuite** : toujours possible contre un EpiMon sauvage, jamais contre le boss.
- **Victoire** : battre Le Pédago de ouf. **Défaite** : toute l'équipe est K.O.

Le détail (les 3 EpiMons de départ, les 11 sauvages, les cartes, le boss) est dans
[docs/GDD.md](docs/GDD.md).

## Architecture

```text
core/src/main/java/com/shadowforge/
  EpiMonGame.java        choisit l'écran affiché
  model/                 règles du jeu, en Java pur (aucun import LibGDX)
    entities/            Entity, LivingEntity, Fighter, EpiMon, Enemy, WildBug, PedagoBoss, Player, EntityFactory
    battle/              Battle, Skill, TechType, BattleResult, BattleMessage
    ai/                  AIStrategy, AggressiveAI, RandomVibeAI, SaboteurAI
    items/               Item, HealingItem, BoostItem, CaptureItem, Inventory, ItemFactory
    map/                 Door, ItemPickup, Npc
    game/                GameSession
  application/           déplacement et collisions, en Java pur
  infrastructure/        lecture des cartes Tiled (.tmx)
  view/                  écrans LibGDX (menu, introduction, choix de l'EpiMon, exploration, combat, fin), images, musique
lwjgl3/                  lanceur de la fenêtre de bureau
assets/                  cartes, sprites, police, logo, musique
```

La logique (`model` et `application`) ne connaît pas LibGDX. Elle se teste
donc sans ouvrir de fenêtre, et un test (`ArchitectureTest`) vérifie que cette
règle reste respectée.

### Patterns de conception

| Pattern | Où | Pourquoi |
|---|---|---|
| Strategy | `AIStrategy` et ses trois implémentations, utilisées par `Enemy` | Changer le comportement d'un ennemi sans toucher à sa classe. Le boss change de stratégie en phase 2. |
| Factory | `EntityFactory`, `ItemFactory` | Les cartes ne contiennent qu'un identifiant texte (`"segfault"`, `"cafe"`). Un seul endroit sait quoi créer. |
| State | `Game` et `Screen` de LibGDX (`EpiMonGame` et les six écrans) | Un seul écran actif à la fois, chacun avec son propre comportement. |

Les diagrammes UML sont dans [docs/uml](docs/uml) : classes, séquence d'un tour
de combat, enchaînement des écrans.

## Tests

```powershell
.\gradlew.bat test      # lance les tests
.\gradlew.bat check     # tests + seuil de couverture
```

- 233 tests unitaires JUnit sur la logique : calcul des dégâts, types, ordre des tours,
  capture, changement d'EpiMon, effets des objets, inventaire, montée de
  niveau, IA, collisions, conditions de victoire et de défaite.
- Couverture mesurée avec JaCoCo sur `model` et `application`. Le build échoue
  sous 80 % de lignes couvertes. Rapport : `core/build/reports/jacoco/test/html/index.html`.
- Les tests se lancent tout seuls avant chaque push grâce à un hook Git
  (`.githooks/pre-push`) : si un test échoue, le push est annulé. À activer une
  fois par ordinateur :

  ```bash
  git config core.hooksPath .githooks
  ```


## Documentation

- [docs/GDD.md](docs/GDD.md) : Game Design Document.
- [docs/uml](docs/uml) : diagrammes UML (sources PlantUML et images).
- [docs/EpiMon-soutenance.pptx](docs/EpiMon-soutenance.pptx) : diaporama de la soutenance.
- [docs/UTILISATION_IA.md](docs/UTILISATION_IA.md) : ce qui vient de nous, et comment nous avons utilisé l'IA.
- Javadoc : `.\gradlew.bat core:javadoc`, puis ouvrir
  `core/build/docs/javadoc/index.html`.

## Équipe ShadowForge

Florian Chen, Ismail Bassit, Guillaume D.

Le travail a été réparti en trois parties : logique de combat, cartes et
exploration, personnages et interface.
