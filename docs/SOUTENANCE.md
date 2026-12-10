# Notes pour la soutenance

Ce fichier nous sert à préparer la présentation : le déroulé, la démo, où
trouver chaque notion dans le code, et les questions auxquelles on s'attend.

## 1. Déroulé proposé

| Partie | Contenu |
|---|---|
| 1. Le jeu | L'idée, la boucle de jeu, les règles en deux minutes. |
| 2. Démo | Une partie courte (voir plus bas). |
| 3. Conception | Les quatre piliers de l'objet dans notre code, l'héritage, les trois patterns, la séparation logique / affichage. |
| 4. Tests | Ce qui est testé, comment on teste le hasard, le lancement automatique et la couverture. |
| 5. Bilan | Ce qu'on a retiré et pourquoi, ce qu'on ferait ensuite, l'usage de l'IA. |

## 2. La démo

1. Lancer `.\gradlew.bat lwjgl3:run`. Montrer le menu.
2. Nouvelle partie. Lire l'introduction, puis choisir Javabot. Sur l'écran de
   choix, montrer les statistiques, « Fort contre » et « Faible contre ».
3. Se déplacer, montrer qu'on ne traverse ni les murs ni les arbres. Parler à
   l'étudiant (E). Ramasser le café, la clé USB et la Pull Request de la cour.
4. Toucher l'Erreur 404 (Frontend). Dans ATTAQUE, la case de droite indique
   que `Requête SQL` est « Super efficace » : 50 dégâts, K.O. en un coup.
   Montrer l'XP de Javabot.
5. Toucher le Port 8080 (Git / Réseau). `Requête SQL` est « Peu efficace » :
   10 dégâts seulement. Utiliser `Stack Overflow` (neutre) deux fois, puis
   CAPTURER : la chance affichée a monté. Ouvrir l'équipe (T) : le Port 8080
   y est.
6. Passer la porte de la cafétéria, parler au barista : toute l'équipe est
   soignée.
7. Si on a le temps : aller voir Le Pédago de ouf, montrer que FUITE et CAPTURER sont
   refusées, changer d'EpiMon avec EPIMONS, et montrer qu'il « change de
   stratégie » à la moitié de ses PV.
8. Dans un terminal : `.\gradlew.bat test`, puis ouvrir le rapport JaCoCo.

Avec Javabot, la cour montre les trois cas du triangle : l'Erreur 404 (facile),
le Segfault (même type, neutre) et le Port 8080 (difficile).

## 3. Où trouver chaque notion Java

| Notion | Exemple dans notre code |
|---|---|
| Classe et objet | `Skill` est une classe. `new Skill("git commit", 40, 100, TechType.GIT_NETWORK)` crée un objet. |
| Constructeur | Celui de `Fighter` vérifie ses paramètres et refuse un nom vide ou une statistique négative. |
| Encapsulation | `LivingEntity` : `hp` ne change que par `takeDamage` et `heal`, qui vérifient les valeurs. `Inventory` : la `Map` est privée. |
| Héritage | `Entity` > `LivingEntity` > `Fighter` > `EpiMon` et `Enemy` > `WildBug` et `PedagoBoss`. `Player` hérite de `Entity`. |
| Classe abstraite | `Fighter`, `Enemy`, `Item` : du code commun, mais on n'en crée jamais directement. |
| Interface | `AIStrategy` : une seule méthode, `selectSkill`. |
| Polymorphisme | L'équipe est une `List<Fighter>` : un `EpiMon` de départ et un `WildBug` capturé y sont traités pareil. `Inventory.use` appelle `item.use(target)` sans savoir si c'est un soin ou un bonus. |
| Redéfinition (`@Override`) | `PedagoBoss.takeDamage` appelle `super.takeDamage` puis déclenche la phase 2. |
| Surcharge | Les deux constructeurs de `RandomVibeAI` (avec ou sans `Random`). |
| Composition | Un `Player` a une équipe de `Fighter` et un `Inventory`. Un `Fighter` a une liste de `Skill`. Un `Enemy` a une `AIStrategy`. |
| Conteneurs (collections) | `List` (équipe, compétences, messages), `Map` (`LinkedHashMap` de l'inventaire, qui garde l'ordre), `Set` (`HashSet` des ennemis battus), `Deque` (file des messages à l'écran). |
| Enum | `TechType` (qui contient le triangle des types dans `getMultiplierAgainst`), `BattleResult`, `CharacterDirection`. |
| Record | `BattleMessage` : trois données qui ne changent pas. |
| Exceptions | `IllegalArgumentException` pour un paramètre invalide, `IllegalStateException` pour une action impossible (attaquer quand le combat est fini). |
| `static` et `final` | Constantes (`Fighter.XP_PER_LEVEL`), fabriques avec constructeur privé et méthodes statiques. |
| Injection de dépendance | `Battle` reçoit son `Random` par le constructeur : les tests en donnent un faux. |

## 4. Questions auxquelles on s'attend

**C'est quoi la programmation orientée objet, en une phrase ?**
On regroupe les données et le code qui les manipule dans des objets. Chez nous,
un `Fighter` contient ses points de vie et sait recevoir des dégâts : personne
d'autre ne modifie ses PV directement.

**Quels sont les quatre piliers, avec un exemple chez vous ?**
Encapsulation : les PV sont protégés, on passe par `takeDamage`. Héritage :
`EpiMon` et `Enemy` héritent de `Fighter`. Polymorphisme : l'équipe est une
liste de `Fighter`, le combat ne sait pas si c'est un EpiMon de départ ou un
EpiMon capturé. Abstraction : `AIStrategy` dit quoi faire (choisir une
compétence) sans dire comment.

**Pourquoi ce jeu se prête à l'objet ?**
Beaucoup d'entités ont des points communs (position, points de vie, attaque)
et des comportements différents (joueur, EpiMon, boss). C'est exactement ce que
l'héritage et le polymorphisme savent décrire.

**Classe abstraite ou interface, comment vous avez choisi ?**
Classe abstraite quand il y a des attributs et du code à partager (`Fighter` a
les statistiques, `Item` a le nom et la description). Interface quand il n'y a
qu'un contrat : `AIStrategy` dit seulement « choisis une compétence ».

**Expliquez le pattern Strategy chez vous.**
Un `Enemy` ne sait pas choisir son attaque. Il garde une `AIStrategy` et lui
délègue le choix dans `chooseMove`. Il existe trois stratégies. Pour en ajouter
une, on écrit une classe, sans toucher à `Enemy`. Le boss change la sienne en
cours de combat avec `setAIStrategy`.

**Et le pattern Factory ?**
Dans Tiled, un EpiMon est juste un rectangle avec la propriété
`enemy = "segfault"`. `EntityFactory.createEnemy` transforme ce texte en objet
avec ses statistiques et ses compétences. Pareil pour `ItemFactory`. Les
valeurs du jeu sont donc à un seul endroit.

**Où est le pattern State ?**
LibGDX le fournit : `Game` garde un seul `Screen` actif et lui délègue
`render`. `EpiMonGame` change d'écran avec `setScreen` : menu, introduction,
choix de l'EpiMon, exploration, combat, fin. Dans `BattleScreen`, il y a aussi
un petit `enum Mode` (messages, menu, compétences, objets, équipe).

**Comment sont calculés les dégâts ?**
`puissance x attaque / (défense x 4) x efficacité`, arrondi, minimum 1. C'est
la méthode statique `Battle.computeDamage`. Exemple à connaître : Javabot
(attaque 20) utilise `Requête SQL` (puissance 40) sur une Erreur 404
(défense 8) : 40 x 20 / 32 = 25, x2 car Backend bat Frontend = 50.

**Comment marchent les types ?**
C'est un triangle, comme feu / eau / plante : Backend bat Frontend, Frontend
bat Git / Réseau, Git / Réseau bat Backend. Tout est dans l'enum `TechType` :
`getMultiplierAgainst` renvoie 2 si le type est fort, 0,5 s'il est faible et 1
sinon. Les trois règles sont dans la méthode privée `beats`. Vibe Code
n'apparaît dans aucune règle : il est neutre.

**Quelle différence entre les trois EpiMons de départ ?**
Le type, un par coin du triangle, et le profil. Javabot a beaucoup de PV et de
défense mais il est lent. Pixelle frappe fort et joue en premier, mais elle est
fragile. Gitou est équilibré. Chacun a aussi une compétence neutre, pour ne pas
être bloqué face au type qui le bat.

**Pourquoi le boss est de type neutre ?**
Pour que le choix du départ ne décide pas du combat final : aucun des trois
EpiMons n'est avantagé. Par contre le boss a une attaque de chaque type, donc
toujours une attaque super efficace : il faut changer d'EpiMon ou se soigner.

**Comment marche la capture ?**
`Battle.capture()` retire une Pull Request du sac, puis tire un nombre entre 0
et 99. Si ce nombre est inférieur à `captureChance(enemy)`, l'EpiMon est
soigné, ajouté à l'équipe avec `player.addToTeam(enemy)`, et le combat se
termine avec le résultat `CAPTURED`. Sinon l'ennemi attaque. La chance vaut
30 + 60 x PV perdus / PV max.

**Pourquoi `CaptureItem` ne s'utilise pas comme les autres objets ?**
Un soin ou un bonus agit sur un combattant, donc `use(target)` suffit. La
capture, elle, dépend du hasard et peut terminer le combat : c'est le rôle de
`Battle`. La Pull Request est donc un objet du sac que seul le combat dépense.

**Comment un ennemi capturé peut-il combattre pour le joueur ?**
C'est le même objet. Un `WildBug` est un `Fighter`, et l'équipe du joueur est
une `List<Fighter>`. Une fois dans l'équipe, sa stratégie d'IA ne sert plus :
c'est le joueur qui choisit ses compétences.

**Pourquoi `Player` n'est pas un `Fighter` ?**
Le joueur ne se bat pas, il n'a ni points de vie ni attaque. Il a une position
sur la carte (`Entity`), une équipe et un sac. C'est de la composition : il
possède des combattants, il n'en est pas un.

**Pourquoi `EpiMon` et `WildBug` n'ont-ils chacun qu'un constructeur ?**
Ces classes précisent le rôle des combattants : `EpiMon` représente une créature
contrôlée par le joueur, tandis que `WildBug` représente un ennemi sauvage.
Les différences de comportement sont portées par `Enemy` (IA et récompense
d'XP) et `PedagoBoss` (comportement spécifique du boss). Un seul constructeur
suffit donc pour créer chacun de ces rôles avec leurs paramètres.
**Comment marche le changement d'EpiMon ?**
`Player` garde la position de l'EpiMon actif dans l'équipe. `Battle.switchTo`
la change. Si le joueur change de lui-même, l'ennemi attaque ensuite. Si
l'EpiMon actif était K.O. (`mustSwitch()` vaut vrai), le changement est
gratuit.

**Comment marchent les niveaux ?**
`Fighter.gainXp` ajoute l'XP. Tous les 60 XP, `levelUp` augmente les PV,
l'attaque et la défense. Un ennemi de niveau 3 est créé au niveau 1 puis
`EntityFactory` appelle deux fois `levelUp`.

**Qui joue en premier ?**
Le plus rapide (`isFasterThan`). En cas d'égalité, le joueur.

**Comment vous testez un combat alors qu'il y a du hasard ?**
Le `Random` est passé au constructeur de `Battle`. Dans les tests on passe un
`FixedRandom` qui renvoie les valeurs qu'on veut : 0 pour toucher, 99 pour rater.

**Que couvrent vos tests ?**
La logique : dégâts, types, ordre des tours, attaque ratée, capture, changement
d'EpiMon, victoire, défaite, fuite, objets, inventaire, niveaux, IA,
collisions, déplacement. JaCoCo fait échouer le build sous 80 % de lignes
couvertes.

**Comment les tests sont-ils lancés automatiquement ?**
Par un hook Git, le fichier `.githooks/pre-push`. Avant chaque push, Git lance
`gradlew check` (tests + couverture). Si un test échoue, le push est annulé.
On l'active une fois avec `git config core.hooksPath .githooks`.

**Pourquoi l'affichage n'est pas testé ?**
Il a besoin d'une fenêtre OpenGL. C'est pour cela que toutes les règles sont
dans `model` et `application`, qui n'importent pas LibGDX. Le test
`ArchitectureTest` vérifie cette règle.

**C'est quoi la boucle de jeu ?**
LibGDX appelle `render(delta)` environ 60 fois par seconde. À chaque appel on
met à jour (clavier, déplacement, portes, objets, ennemis) puis on dessine.
`delta` est le temps écoulé depuis l'image précédente : le joueur avance de
`vitesse x delta`, donc à la même vitesse sur tous les ordinateurs.

**Comment marchent les collisions ?**
Tout est rectangle. `Entity.collidesWith` compare deux rectangles. Le calque
`Collision` de la carte devient une liste d'obstacles dans `CollisionService`.
Avant de bouger, `PlayerMovementController` demande `canMoveTo`. Si la
diagonale est bloquée, il essaie l'axe horizontal puis l'axe vertical, ce qui
permet de glisser le long d'un mur. Les personnages sont aussi des obstacles.

**Comment le barista soigne ?**
`Npc.talkTo(player)` renvoie la phrase du personnage. Si le personnage est un
soigneur, il appelle d'abord `player.healTeam()`, qui rend ses PV à chaque
EpiMon de l'équipe. Être soigneur est une propriété `heal` dans la carte :
l'étudiante de la salle de soutenance l'a aussi.

**Pourquoi un ennemi battu ne revient pas ?**
La carte est rechargée à chaque passage de porte. `GameSession` garde donc un
`Set` de clés comme `"cour.tmx:enemy_segfault"`, et l'écran ne remet pas les
ennemis dont la clé est dans ce `Set`.

**Pourquoi `LinkedHashMap` pour l'inventaire ?**
Une `Map` pour associer un objet à une quantité. `LinkedHashMap` garde l'ordre
d'ajout, donc le sac s'affiche toujours dans le même ordre.

**Comment est gérée la musique ?**
`MusicPlayer` joue une piste à la fois, en boucle. `EpiMonGame` lui demande la
piste d'exploration ou celle de combat quand il change d'écran. Si un fichier
manque, le jeu continue sans musique.

**Pourquoi avoir retiré des fonctionnalités ?**
Nous avions une version plus grosse (évolutions, tutoriel, effets sonores).
Nous avons préféré une base plus petite, terminée et que chacun sait
expliquer.

**Que feriez-vous avec plus de temps ?**
Une sauvegarde, des évolutions, des effets sonores. Ajouter un EpiMon ou un
objet est simple : une méthode dans une fabrique et une image.

**Comment avez-vous utilisé l'IA ?**
Comme un outil de travail. La base du code vient de nous : entités, types,
stratégies d'IA, collisions, cartes. L'IA nous a aidés à la compléter (objets,
capture, équipe, tour de combat, écrans), à écrire des tests, les images et la
documentation. On a essayé chaque version, fait corriger ce qui n'allait pas et
retiré ce qui était trop compliqué. Le détail est dans
`docs/UTILISATION_IA.md`. Notre règle : ne rien garder qu'on ne sait pas
expliquer.
