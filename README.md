# ROS Voies Ninjas (Forge 1.20.1)

Mod des spécialisations secondaires des ninjas pour ROS : cinq voies (Genjutsu, Fuinjutsu, Médical, Sensoriel,
Infiltration) dans lesquelles chaque joueur investit des points, et les sceaux du Fuinjutsu.

Les points, les menus, les sceaux du Fuinjutsu, l'Infiltration et le Sensoriel fonctionnent. Le Genjutsu et le Médical
restent à faire, voir [Limites connues](#limites-connues).

Tout est fait avec Forge. Chaque sceau et chaque technique peut être remplacé par un sort [MagicSpells](#magicspells),
et les valeurs se règlent dans un [fichier de config](#équilibrage).

## Points et niveaux

Un joueur a au plus **8 points** (réglable), investis ou non. Chaque point investi dans une voie la fait monter d'un
niveau, jusqu'au niveau 5.

Les points sont enregistrés avec le joueur : il les garde après une mort, un retour de l'End ou une reconnexion. Ils
sont envoyés au client à la connexion et à chaque changement.

## Menus

| Touche | Menu |
|---|---|
| **M** | Voies ninjas : niveau de chaque voie et points disponibles. Un clic sur une voie propose d'y investir un point |
| **N** | Fuinjutsu : choix des types de sceaux, puis création d'un sceau |
| **J** | Techniques d'infiltration et de sensoriel : un clic utilise la technique, ou l'arrête |

Les touches se règlent dans les contrôles, catégorie « ROS Voies Ninjas ». Chaque technique peut aussi y recevoir sa
propre touche, pour s'en servir sans ouvrir le menu.

## Sceaux

Cinq types de sceaux (explosif, stockage de chakra, barrière, fumigène, mine chakraïque), chacun du rang D au rang S.
Un fuin, c'est-à-dire un joueur avec au moins 1 point en Fuinjutsu, les crée depuis le menu **N**. On les trouve aussi
dans l'onglet créatif « ROS Voies Ninjas », ou avec `/give`.

Les valeurs ci-dessous sont celles par défaut.

### Créer un sceau

1. **Choisir ses types :** un fuin choisit les 2 types de sceaux qu'il saura créer. C'est définitif, sauf si un
   opérateur lui rend son choix (`/voies_ninjas sceaux reset`). Tous les fuin savent en plus créer le fumigène.
2. **Choisir le rang :** un clic sur un type, puis sur un rang débloqué par son niveau (1 = D, 2 = C, 3 = B, 4 = A,
   5 = S), colle un sceau vierge sur le bloc qu'il regarde et ouvre l'écran de dessin.
3. **Dessiner :** 10 s au rang D, puis 5 s de plus par rang, jusqu'à 30 s au rang S. Tout autre fuin peut aider d'un
   clic droit sur le sceau, même s'il n'a pas choisi ce type : à deux, c'est deux fois plus rapide.

Fermer l'écran met le dessin en pause, un clic droit sur le sceau le reprend. Il s'efface après 30 s sans personne, et
il est perdu si on le casse. Terminé, il va dans l'inventaire de celui qui l'a commencé, ou tombe au sol si ce joueur
est parti ou porte déjà trop de sceaux.

### Qui peut les utiliser

- **Niveau :** le rang D est ouvert à tous. Les autres demandent le niveau de Fuinjutsu qui leur correspond : 2 pour C,
  3 pour B, 4 pour A, 5 pour S. Le sceau explosif est réservé aux fuin, même au rang D (niveau 1).
- **Nombre :** un joueur ne porte pas plus de 3 sceaux, tous types confondus. Ceux en trop tombent au sol.
- En créatif, rien de tout cela ne s'applique.

### Les utiliser

| Sceau | Clic droit | Clic gauche |
|---|---|---|
| Mine chakraïque | La pose sur un bloc | |
| Explosif | Le pose sur un bloc : il explose après 1 s d'incantation | Règle une minuterie, jusqu'à 300 s |
| Fumigène | Le pose sur un bloc, comme un piège | L'active dans la main |
| Stockage de chakra | Rend du chakra | |
| Barrière | Lève un dôme autour de soi | |

### Mine chakraïque

Elle explose dès qu'un joueur ou une créature entre dans sa zone de déclenchement, à partir d'une seconde après la
pose. Elle n'abîme pas le terrain, et un mur protège de l'explosion. Les dégâts ignorent l'armure.

| Rang | Déclenchement | Explosion | Dégâts | Effets |
|---|---|---|---|---|
| D | 2 × 2 | 3 × 3 | 5 cœurs | Nausée, 15 s |
| C | 2 × 2 | 5 × 5 | 8 cœurs | Nausée, 20 s |
| B | 3 × 3 | 5 × 5 | 15 cœurs | Nausée et lenteur, 15 s |
| A | 3 × 3 | 7 × 7 | 25 cœurs | Nausée et lenteur, 25 s |
| S | 5 × 5 | 15 × 15 | 25 cœurs | Nausée et lenteur, 50 s |

Celui qui l'a posée ne la déclenche pas, n'est pas touché, et la reprend en la frappant. Frappée par quelqu'un d'autre,
prise dans une explosion ou privée du bloc qui la porte, elle explose.

### Les autres sceaux

| Rang | Explosif | Fumigène | Chakra rendu | Barrière |
|---|---|---|---|---|
| D | rayon 3, 6 cœurs | 5 × 5, 30 s | 25 | rayon 3, 10 s |
| C | rayon 4, 10 cœurs | 7 × 7, 30 s | 50 | rayon 4, 15 s |
| B | rayon 5, 16 cœurs | 9 × 9, 30 s | 75 | rayon 5, 20 s |
| A | rayon 6, 24 cœurs | 11 × 11, 30 s | 100 | rayon 6, 30 s |
| S | rayon 8, 35 cœurs | 15 × 15, 60 s | 200 | rayon 8, 45 s |

- **Explosif :** il touche tout le monde, y compris celui qui l'a posé. Les dégâts sont ceux du tableau au centre et
  diminuent jusqu'au bord. Ils ignorent l'armure, un mur en protège, et ceux de plusieurs sceaux s'additionnent. Il
  casse le terrain. Frappé, ou pris dans une autre explosion, il explose aussitôt.
- **Fumigène :** son nuage aveugle ceux qui s'y trouvent. Posé, il s'active quand quelqu'un d'autre que son poseur passe
  à 2 blocs, et son poseur le reprend en le frappant. Activé en main, il rend aussi invisible pendant 5 s. Au rang D, il
  aveugle même son utilisateur.
- **Stockage de chakra :** le chakra est le mana de MagicSpells. Sans ce plugin, un message le dit et l'objet est gardé.
- **Barrière :** personne n'entre ni ne sort, même en creusant. Le dôme remplace ce qui est sur son passage, sauf les
  blocs qui ont un contenu comme les coffres, et remet tout en place à la fin. Un deuxième sceau le prolonge. Voir
  [Dôme de la barrière](#dôme-de-la-barrière).

### Dôme de la barrière

Le dôme est une sphère lisse de la couleur du rang, avec des emblèmes 結界 et un cercle de glyphes au sol. Il sort de
terre en 0,6 s et se dissout pendant la dernière 1,5 s. Ce qui arrête les joueurs et les projectiles, ce sont des
blocs : tous ceux que la sphère traverse. Ils sont invisibles dans l'air et dans l'eau, et gardent ailleurs l'aspect de
ce qu'ils remplacent : le terrain ne change pas.

Chaque joueur règle son affichage dans `config/rosvoiesninjas/rosvoiesninjas-client.toml`. Après une modification,
appuyer sur F3 + T, ou relancer le jeu.

| `rendu` | Affichage |
|---|---|
| `AUTO` | La sphère avec tous ses effets. Quand un pack de shaders d'Oculus est actif, la version `SIMPLE` la remplace |
| `SIMPLE` | La sphère sans shader, pour une carte graphique faible : ni éclairs, ni disparition par plaques |
| `BLOCS` | Les blocs du mur, pour le débogage |

Dans le même fichier, `opacite_interieure` règle ce qui reste du dôme quand on est dedans, de 0 (rien) à 1 (aussi opaque
que de dehors), et la section `couleurs` donne la couleur de chaque rang.

Un impact fait onduler le dôme et jaillir des étincelles. Tout passe par `DomeImpacts.hit(level, position)`, côté
serveur : les projectiles du jeu l'appellent déjà, pas encore les sorts à particules de MagicSpells (voir
[Limites connues](#limites-connues)). Un projectile du jeu disparaît juste après son impact, sauf le trident, que son
lanceur perdrait. Un sort MagicSpells qui tire un vrai projectile lance donc toujours son sort au sol.

## Infiltration

Un joueur caché l'est entièrement pour les autres : corps, ombre, armure, objets en main et pseudo. Un message lui dit
quand il disparaît et quand il réapparaît.

| Rang | Technique | Chakra | Recharge |
|---|---|---|---|
| D | Accroupi et immobile pendant 3 s, il se camoufle jusqu'à ce qu'il bouge. Des particules restent à ses pieds | 30 par seconde | |
| C | Une fois camouflé, il le reste en marchant accroupi | 40 par seconde de marche | |
| B | **Fuite invisible :** il disparaît 10 s et court plus vite (vitesse 3) | | 1 h |
| A | Accroupi et immobile pendant 5 s, il disparaît sans particules | Aucun | |
| S | **Disparition :** il disparaît 5 min et se déplace librement | | 2 h |

- Les rangs D, C et A se déclenchent tout seuls. Le menu permet de couper ce camouflage.
- Il réapparaît s'il prend un coup (sauf au rang B), s'il frappe quelqu'un ou s'il lance un sort MagicSpells. Pour les
  sorts, il faut Magic Bridge sur le serveur.
- Même visible, il peut échapper au sensoriel, voir plus bas.

## Sensoriel

À chaque niveau, une technique. Aux niveaux 1, 2 et 4, le joueur choisit pour de bon entre deux branches. Aux niveaux 3
et 5, la technique du niveau 1 évolue.

| Niveau | Grosse zone | Petite zone |
|---|---|---|
| 1 | **Sonar :** compte les joueurs à 230 blocs et donne leur distance | **Marque :** marque au contact, pour 3 min. **Repérage :** montre la personne marquée pendant 7 s, toutes les 37 s, à 150 blocs |
| 2 | **Onde :** les joueurs à 25 blocs brillent 5 s | **Analyse :** vie, chakra et voies de la personne touchée |
| 3 | Sonar 2 : 550 blocs | Marque 2 : 4 min, toutes les 32 s, à 250 blocs, et un projectile qui porte à 40 blocs |
| 4 | **Domaine :** zone fixe de 80 blocs pendant 5 min, où les joueurs brillent. Elle prend du chakra pour chacun | **Traque :** voit la personne touchée pendant 1 min, à 100 blocs |
| 5 | Sonar 3 : 1200 blocs | Marque 3 : 5 min, toutes les 27 s, à 350 blocs |

- Tout ce que ces techniques montrent n'est visible que par celui qui les utilise.
- Dans le chat, une personne apparaît sous un code-barres, toujours le même, avec sa distance et son chakra (faible,
  moyen, grand ou immense). Au niveau 5, un clic sur ce code lui donne un nom, qui le remplace ensuite.
- **Contre l'infiltration :** le sonar et la marque ont une chance de toucher, selon le tableau du cahier des charges.
  Les autres techniques demandent un niveau de sensoriel au moins égal au niveau d'infiltration de la cible. Le code
  d'un joueur en infiltration change à chaque fois : on ne peut pas le reconnaître.

## Équilibrage

Les valeurs sont dans `config/rosvoiesninjas/rosvoiesninjas-common.toml`, créé au premier lancement et commenté en
français. Seul le fichier du serveur compte. Après une modification, lancer `/voies_ninjas reload` : pas besoin de
redémarrer.

Les valeurs que le cahier des charges ne donne pas y sont signalées par « ABSENT DU CAHIER DES CHARGES », avec une
valeur par défaut.

## MagicSpells

Le chakra est le mana de MagicSpells. Sans ce plugin, les techniques sont gratuites.

Pour remplacer un sceau ou une technique par un sort, écrire le nom interne du sort dans `sort_magicspells` :

```toml
[sceaux.mine_chakra.rang_s]
    sort_magicspells = "mine_rang_s"
```

| Sceau ou technique | Le sort est lancé |
|---|---|
| Mine, explosif, fumigène posé | À l'endroit du sceau : il faut un sort qui vise un lieu (*targeted location*) |
| Barrière, chakra | Par le joueur, sans coût ni temps de recharge |
| Fumigène en main | Par le joueur aussi, mais le sort est dans `sort_magicspells_en_main` |
| Techniques d'infiltration et de sensoriel | Par le joueur. Le chakra et la recharge restent ceux de la config du mod |

Le mod passe par les commandes `ms` de MagicSpells, lancées par la console. Elles sont dans la section `[magicspells]`
de la config, pour s'adapter à une autre version du plugin (testées avec la 4.0-Beta-14, sur Mohist 1.20.1). Si
MagicSpells n'est pas là, l'effet du mod est joué.

## Commandes

Elles demandent le niveau de permission 2 (opérateur).

| Commande | Effet |
|---|---|
| `/voies_ninjas info <joueur>` | Affiche les points disponibles, le niveau de chaque voie et ce que le joueur y a choisi |
| `/voies_ninjas points add <joueur> <points>` | Donne des points à investir |
| `/voies_ninjas points remove <joueur> <points>` | Retire des points disponibles |
| `/voies_ninjas voie <joueur> <voie> <niveau>` | Fixe le niveau d'une voie : `genjutsu`, `fuinjutsu`, `medical`, `sensoriel` ou `infiltration` |
| `/voies_ninjas sceaux reset <joueur>` | Laisse le joueur choisir de nouveau ses types de sceaux |
| `/voies_ninjas sensoriel reset <joueur>` | Laisse le joueur choisir de nouveau ses techniques sensorielles |
| `/voies_ninjas recharge <joueur>` | Rend toutes ses techniques utilisables tout de suite |
| `/voies_ninjas reset <joueur>` | Retire tous les points du joueur |
| `/voies_ninjas reload` | Relit le fichier de config |

## Limites connues

- **Gain de points :** seule la commande en donne, aucune règle de jeu n'est encore codée.
- **Sceaux à faire :** stockage d'objets et de ninjas, détection, « sceau d'explosion », sceaux sur kunai et shuriken.
- **Évolutions du sensoriel :** le cahier des charges prévoit un prix en jetons et un palier, sans donner de valeurs. Un
  point suffit pour l'instant.
- **Genjutsu, Médical :** on peut y investir des points, mais ils n'ont pas encore d'effet.
- **Barrière et sorts MagicSpells :** un sort à particules ne fait pas onduler le dôme, parce que Magic Bridge ne
  transmet pas ses impacts. S'il avance de plus d'un bloc par pas (`projectile-velocity` × `tick-interval` ÷ 20), il
  peut sauter par-dessus le mur.

## Ressources

Les textures, les modèles et les traductions (`src/main/resources/assets/rosvoiesninjas/`) ne sont pas dans git,
volontairement, comme pour les autres mods ROS : il faut les copier à cet endroit avant de compiler. Sinon, le jar se
construit quand même, mais les menus, les sceaux et le dôme s'affichent avec la texture manquante (damier violet et
noir) et les objets n'ont pas de nom.

Le reste de `src/main/resources/` est versionné, y compris les shaders (`assets/rosvoiesninjas/shaders/`), qui sont du
code.

| Dossier | Contenu |
|---|---|
| `textures/gui/` | Images des menus, en 1920 × 1080. Elles pèsent environ 160 Mo, d'où la taille du jar |
| `textures/item/` | Sceaux dans l'inventaire |
| `textures/entity/` | Sceaux posés. Ne pas les mettre dans `textures/block/` : le jeu charge tout ce dossier dans l'image commune des blocs, qui deviendrait quatre fois plus grande |
| `textures/barriere/` | Emblème du dôme et cercle au sol, blancs : le jeu les teinte |
| `blockstates/`, `models/` | Blocs du dôme, et objets |
| `lang/` | Traductions en français (`fr_fr.json`) et en anglais (`en_us.json`) |

## ROS Evolution en développement

Le code n'utilise pas encore ROS Evolution. Pour l'avoir quand même en lançant le jeu depuis Gradle ou IntelliJ,
copier son jar dans `libs/` (dossier ignoré par git) : `ROS-Evolution-1.20.1/build/libs/ROS-Evolution-<version>.jar`.
La version attendue est `evolution_version` dans `gradle.properties`. Sans ce jar, le mod compile et se lance seul.

## Compilation

```bash
./gradlew.bat build
```

Le jar est dans `build/libs/ROS-Voies-Ninjas-<version>.jar`. Les tests de `src/test/java` sont lancés au passage.

La version est calculée à chaque build, comme pour les autres mods ROS (Evolution, HUD, Extras, pont) :
`0.2.<nombre de commits>`, par exemple `0.2.12`. Elle se retrouve dans le nom du jar et dans `mods.toml`. Le dernier
chiffre n'augmente qu'à chaque commit : deux builds sans commit entre eux portent la même version. Pour changer le
début (`0.2`), modifier `base_version` dans `gradle.properties`. Sans git, la version se termine par `.0`.

## Déployer pour tester

```bash
./gradlew.bat deploy
```

Compile, copie le mod dans l'instance locale du launcher, puis l'envoie sur le serveur de dev avec WinSCP. Les
versions précédentes sont supprimées au passage, pour qu'un seul exemplaire soit chargé : `ROS-Voies-Ninjas-*.jar`,
ainsi que l'ancien nom `rosvoiesninjas-*.jar`.

Les réglages sont dans `deploy.properties` à la racine, un fichier personnel ignoré par git (modèle commenté :
`deploy.properties.example`). Ce sont les mêmes que pour les autres mods ROS : le dossier `mods` de l'instance du
launcher, le site WinSCP du serveur de dev et le dossier `mods` du serveur.

- `deployLocal` : launcher local seulement. `deployServer` : serveur seulement.
- `deployServer -Pdeploy.dryRun` affiche le script WinSCP sans rien envoyer.
- Le serveur doit redémarrer pour charger le nouveau jar : `server.afterUpload` peut lancer une commande sur le
  serveur après l'envoi, par exemple `sudo systemctl restart minecraft`.
- Le serveur et les joueurs doivent avoir la même version du mod.
- Dans IntelliJ, ces tâches sont dans la fenêtre Gradle, groupe `deploy`.

## Licence

Tous droits réservés (`mod_license` dans `gradle.properties`).
