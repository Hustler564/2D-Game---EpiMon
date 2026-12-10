# EpiMon - Game Design Document

Équipe ShadowForge - projet 2D Game (T-JAV-501)

## 1. Le jeu en une phrase

Un petit RPG en vue de dessus où un étudiant monte une équipe d'EpiMons, les
fait combattre et progresser, puis affronte son pédago en soutenance.

## 2. Intentions

- Un jeu court qui se comprend sans explication.
- Un genre qui se prête à l'objet : des entités qui partagent des points
  communs (points de vie, attaque, compétences) et qui se comportent
  différemment (EpiMons de l'équipe, EpiMons sauvages, boss).
- Un périmètre réduit. Nous avons préféré peu de mécaniques, mais terminées,
  testées et que nous savons expliquer.

## 3. Univers

Un `git push --force` a corrompu le serveur ShadowForge. Les bugs ont pris
forme : ce sont les EpiMons, et ils se promènent sur le campus. Le joueur doit
les corriger ou les capturer, puis aller en salle serveur où l'attend
Le Pédago de ouf. Tous les noms viennent du quotidien d'un développeur : Segfault,
Erreur 404, Heisenbug, Kernel Panic...

## 4. Boucle de jeu

1. Lire l'introduction, puis choisir son premier EpiMon.
2. Explorer une salle, parler aux personnages, ramasser les objets.
3. Toucher un EpiMon sauvage pour le combattre : le battre donne de
   l'expérience, le capturer agrandit l'équipe.
4. Soigner l'équipe auprès du barista (cafétéria) ou de l'étudiante (salle de
   soutenance), puis passer à la salle suivante.
5. Quand l'équipe est assez forte, battre Le Pédago de ouf.

## 5. Les cartes

Cinq cartes de 1536 x 1024 pixels, faites avec Tiled. Chaque carte a une image
de fond, un calque `Collision` (murs, meubles, arbres) et un calque `Objects`
(portes, EpiMons, objets, personnages).

| Carte | EpiMons sauvages (niveau) | Objets | Personnage |
|---|---|---|---|
| Cour centrale (départ) | Segfault (1), Port 8080 Occupied (1), Erreur 404 (1) | Café, Clé USB, Pull Request | Étudiant (raconte l'histoire) |
| Cafétéria | CSS Cassé (2), Memory Leak (2) | Café, Câble RJ45, Pull Request | Barista (soigne) |
| Salle Marie Curie | Boucle Infinie (2), Vibe-Coder Sauvage (3), Heisenbug (3) | Café, Super Café, Pull Request | |
| Salle de soutenance | Attaque DDoS (4), Erreur 500 (4) | Café, Super Café, Clé USB, Pull Request | Étudiante (soigne, conseil sur le boss) |
| Salle serveur | Kernel Panic (5), Le Pédago de ouf (boss) | Café, Super Café, Câble RJ45 | |

La cour contient un EpiMon de chaque type du triangle. Quel que soit l'EpiMon
choisi au départ, le joueur y trouve un adversaire facile, un adversaire neutre
et un adversaire difficile : il comprend les types dès la première salle.

Un EpiMon battu ou capturé et un objet ramassé ne reviennent pas quand on
repasse dans la salle.

## 6. Le joueur et son équipe

Le joueur ne se bat pas lui-même. Il a une équipe de 6 EpiMons au maximum.

**Les trois EpiMons de départ** (niveau 1) :

| EpiMon | Type | PV | Att. | Déf. | Vit. | Profil | Compétences |
|---|---|---|---|---|---|---|---|
| Javabot | Backend | 125 | 20 | 18 | 9 | Résistant mais lent | Requête SQL, Exception, Stack Overflow |
| Pixelle | Frontend | 100 | 25 | 14 | 18 | Rapide mais fragile | Flexbox, Animation CSS, Tuto vidéo |
| Gitou | Git / Réseau | 110 | 21 | 15 | 13 | Équilibré | git commit, git rebase, Script copié |

Leurs types forment un triangle, comme feu / eau / plante : Javabot bat
Pixelle, Pixelle bat Gitou, Gitou bat Javabot. Chacun a deux compétences de son
type et une compétence neutre (type Vibe Code), utile quand son type est
désavantagé.

**L'EpiMon de tête** est celui qui combat. On le change avec la touche T sur
la carte, ou avec l'action EPIMONS pendant un combat.

**Niveaux** : l'EpiMon qui gagne un combat (ou qui est au combat lors d'une
capture) reçoit l'XP. Tous les 60 XP il monte d'un niveau : +8 PV maximum,
+2 en attaque, +2 en défense. La règle est la même pour tous les EpiMons, y
compris les sauvages : un Segfault de niveau 3 a monté deux fois de niveau.

## 7. Les EpiMons sauvages

Statistiques au niveau 1 :

| EpiMon | Type | PV | Att. | Déf. | Vit. | XP | Comportement |
|---|---|---|---|---|---|---|---|
| Segfault | Backend | 50 | 13 | 8 | 12 | 20 | Agressif |
| Memory Leak | Backend | 80 | 11 | 14 | 5 | 25 | Agressif |
| Kernel Panic | Backend | 90 | 16 | 13 | 13 | 40 | Agressif |
| Erreur 404 | Frontend | 45 | 12 | 8 | 18 | 20 | Aléatoire |
| CSS Cassé | Frontend | 40 | 12 | 6 | 22 | 20 | Saboteur |
| Heisenbug | Frontend | 50 | 13 | 7 | 20 | 30 | Aléatoire |
| Port 8080 Occupied | Git / Réseau | 55 | 13 | 10 | 14 | 25 | Saboteur |
| Attaque DDoS | Git / Réseau | 60 | 14 | 10 | 15 | 30 | Saboteur |
| Erreur 500 | Git / Réseau | 70 | 15 | 11 | 11 | 35 | Agressif |
| Vibe-Coder Sauvage | Vibe Code | 50 | 14 | 6 | 16 | 30 | Aléatoire |
| Boucle Infinie | Vibe Code | 65 | 12 | 11 | 9 | 30 | Aléatoire |

Il y a trois EpiMons de chaque type du triangle et deux EpiMons neutres.

Chaque EpiMon a deux ou trois compétences à son image : `while (true)` pour la
Boucle Infinie, « Ça marche sur ma machine » pour le Heisenbug, `sudo rm -rf /`
pour le Kernel Panic.

Les trois comportements :

- **Agressif** : utilise toujours sa compétence la plus puissante.
- **Saboteur** : utilise la compétence la plus efficace contre le type de
  l'EpiMon en face.
- **Aléatoire** : choisit une compétence au hasard.

Un EpiMon capturé garde ses statistiques, son niveau et ses compétences, et
c'est maintenant le joueur qui choisit ses attaques.

## 8. Le boss

| | Type | PV | Att. | Déf. | Vit. |
|---|---|---|---|---|---|
| Le Pédago de ouf | Vibe Code (neutre) | 300 | 24 | 20 | 10 |

Son type est neutre : aucun EpiMon de départ n'est avantagé ou désavantagé
contre lui. Il a quatre compétences : Question UML (Backend), Explique ton git
log (Git / Réseau), Ta page n'est pas responsive (Frontend) et « De ouf »
(Vibe Code, la plus puissante). Il a donc une attaque super efficace contre chaque
type du triangle.

Il a deux phases. Au début il est saboteur : il choisit l'attaque la plus
efficace contre l'EpiMon en face. Quand il tombe à la moitié de ses PV, il
gagne 15 points d'attaque et devient agressif : il utilise toujours sa plus
grosse attaque, « De ouf ». On ne peut ni le fuir ni le capturer.

## 9. Le combat

Le combat est au tour par tour : l'EpiMon de tête du joueur contre un ennemi.

- Le joueur choisit **ATTAQUE** (une compétence de son EpiMon), **OBJETS**,
  **CAPTURER**, **EPIMONS** (changer d'EpiMon) ou **FUITE**.
- Le combattant qui a la plus grande vitesse joue en premier. En cas d'égalité,
  c'est celui du joueur.
- Une compétence touche si un tirage entre 0 et 99 est inférieur à sa précision.
- Utiliser un objet, rater une capture ou changer d'EpiMon prend le tour :
  l'ennemi attaque juste après.
- Quand l'EpiMon du joueur est K.O., le joueur en envoie un autre sans perdre
  de tour. S'il n'en reste aucun, le combat est perdu.

**Calcul des dégâts**

```text
dégâts = puissance x attaque / (défense x 4) x efficacité du type
```

Le résultat est arrondi, avec un minimum de 1.

Exemple : Javabot (attaque 20) utilise `Requête SQL` (puissance 40) sur une
Erreur 404 (défense 8, type Frontend). 40 x 20 / (8 x 4) = 25. Backend est fort
contre Frontend, donc 25 x 2 = 50 dégâts : l'Erreur 404 (45 PV) est K.O. en un
coup.

La même attaque sur un Port 8080 Occupied (défense 10, type Git / Réseau) :
40 x 20 / (10 x 4) = 20. Backend est faible contre Git / Réseau, donc
20 / 2 = 10 dégâts.

**Les types**

Trois types forment un triangle, sur le même principe que feu / eau / plante.
Le quatrième, Vibe Code, est neutre.

| Le type... | est fort contre (x2) | est faible contre (x0,5) |
|---|---|---|
| Backend | Frontend | Git / Réseau |
| Frontend | Git / Réseau | Backend |
| Git / Réseau | Backend | Frontend |
| Vibe Code | aucun | aucun |

## 10. La capture

L'action CAPTURER dépense une Pull Request, que la capture réussisse ou non.

```text
chance (%) = 30 + 60 x PV perdus / PV maximum
```

Un EpiMon en pleine forme se capture donc 3 fois sur 10, un EpiMon presque K.O.
9 fois sur 10. Il vaut mieux l'affaiblir d'abord.

- Réussite : le combat s'arrête, l'EpiMon du joueur gagne l'XP, et l'EpiMon
  capturé est soigné et rejoint l'équipe.
- Échec : l'EpiMon sauvage attaque.

Il y a 11 EpiMons sauvages et 4 Pull Requests sur les cartes : il faut choisir
lesquels on prend dans son équipe. Les types comptent : avec un EpiMon de
chaque type, on a toujours une attaque super efficace.

## 11. Les objets

| Objet | Effet | Nombre sur les cartes |
|---|---|---|
| Café | Rend 30 PV | 5 |
| Super Café | Rend 80 PV | 3 |
| Clé USB | +3 en attaque pour toute la partie | 2 |
| Câble RJ45 | +3 en défense pour toute la partie | 2 |
| Pull Request | Sert à l'action CAPTURER | 4 |

Les objets vont dans le sac (touche I). Les soins et les bonus s'appliquent à
l'EpiMon de tête, sur la carte ou pendant un combat. Un soin ne peut pas être
utilisé si les PV sont déjà au maximum, ni sur un EpiMon K.O.

## 12. Les personnages

On leur parle avec la touche E.

- **L'étudiant** (cour) raconte ce qui s'est passé sur le campus et donne les
  premiers conseils.
- **Le barista** (cafétéria) soigne toute l'équipe, même les EpiMons K.O.,
  autant de fois qu'on veut.
- **L'étudiante** (salle de soutenance) soigne aussi l'équipe et prévient que
  le boss change de stratégie.

## 13. Victoire et défaite

- **Victoire** : Le Pédago de ouf est battu.
- **Défaite** : toute l'équipe est K.O. Le joueur peut rejouer depuis le début.

## 14. Interface et son

- **Menu principal** : nouvelle partie, quitter, rappel des commandes.
- **Introduction** : l'histoire du jeu en quelques lignes.
- **Choix de l'EpiMon** : les trois EpiMons de départ avec leurs statistiques,
  leur profil, le type qu'ils battent et celui qui les bat.
- **Exploration** : la carte, avec en haut à gauche l'EpiMon de tête (niveau,
  PV, XP), le nombre d'EpiMons debout et d'objets. Le nom de la salle est en
  haut à droite.
- **Combat** : l'ennemi en haut à droite, l'EpiMon du joueur en bas à gauche,
  une fiche avec la barre de vie pour chacun, et en bas la boîte de messages
  et le menu.
- **Fin** : victoire ou défaite, avec l'équipe finale et le choix de rejouer.
- **Musique** : une piste pour l'exploration, une pour les combats (touche M
  pour couper le son).

## 15. Ce que nous avons laissé de côté

Nous avions prévu plus de choses au départ (évolutions des EpiMons, tutoriel,
sauvegarde). Nous les avons retirées pour garder un projet que toute l'équipe
maîtrise. L'architecture permet de les ajouter plus tard : par exemple, un
nouvel EpiMon demande seulement une méthode dans la fabrique et une image.
