# ROS Voies Ninjas (Forge 1.20.1)

Mod des spécialisations secondaires des ninjas pour ROS : cinq voies (Genjutsu, Fuinjutsu, Médical, Sensoriel,
Infiltration) dans lesquelles chaque joueur investit des points, et les sceaux du Fuinjutsu.

Le socle est en place : points, menus, sceaux à poser. Les effets propres à chaque voie restent à faire, voir
[Limites connues](#limites-connues).

## Points et niveaux

Un joueur a au plus **8 points**, investis ou non. Chaque point investi dans une voie la fait monter d'un niveau,
jusqu'au niveau 5.

Les points sont enregistrés avec le joueur : il les garde après une mort, un retour de l'End ou une reconnexion. Ils
sont envoyés au client à la connexion et à chaque changement.

## Menus

| Touche | Menu |
|---|---|
| **M** | Voies ninjas : niveau de chaque voie et points disponibles. Un clic sur une voie propose d'y investir un point |
| **N** | Fuinjutsu : choix d'un type de sceau, puis rangs débloqués par le niveau de Fuinjutsu (niveau 1 = rang D, niveau 5 = rang S) |

Les touches se règlent dans les contrôles, catégorie « ROS Voies Ninjas ».

## Sceaux

Cinq types de sceaux (explosif, stockage de chakra, barrière, fumigène, mine chakraïque), chacun du rang D au rang S.
On les trouve dans l'onglet créatif « ROS Voies Ninjas », ou avec `/give`.

Un clic droit colle le sceau sur n'importe quelle face d'un bloc et consomme l'objet. Cassé, ou privé du bloc qui le
porte, il rend cet objet. Le sceau **explosif** explose dès qu'il est touché, même par l'explosion d'un autre sceau :
le rayon va de 1 au rang D à 5 au rang S, et le terrain est détruit.

## Commandes

Elles demandent le niveau de permission 2 (opérateur).

| Commande | Effet |
|---|---|
| `/voies_ninjas info <joueur>` | Affiche les points disponibles et le niveau de chaque voie |
| `/voies_ninjas points add <joueur> <points>` | Donne des points à investir |
| `/voies_ninjas points remove <joueur> <points>` | Retire des points disponibles |
| `/voies_ninjas voie <joueur> <voie> <niveau>` | Fixe le niveau d'une voie : `genjutsu`, `fuinjutsu`, `medical`, `sensoriel` ou `infiltration` |
| `/voies_ninjas reset <joueur>` | Retire tous les points du joueur |

## Limites connues

- **Gain de points :** seule la commande en donne, aucune règle de jeu n'est encore codée.
- **Création de sceaux :** cliquer sur un rang dans le menu Fuinjutsu ne crée rien. Il faut d'abord que le serveur
  applique les règles prévues (deux types de sceaux par joueur, trois sceaux au plus sur soi).
- **Effets des sceaux :** seul l'explosif agit. Les autres se posent et se récupèrent.
- **Genjutsu, Médical, Sensoriel, Infiltration :** on peut y investir des points, mais ils n'ont pas encore d'effet.

## Ressources

Les textures, les modèles et les traductions (`src/main/resources/assets/rosvoiesninjas/`) ne sont pas dans git,
volontairement, comme pour les autres mods ROS : seuls `META-INF/mods.toml` et `pack.mcmeta` sont versionnés. Il faut
les copier à cet endroit avant de compiler. Sans elles, le jar se construit quand même, mais les menus et les sceaux
s'affichent avec la texture manquante (damier violet et noir) et les objets n'ont pas de nom.

| Dossier | Contenu |
|---|---|
| `textures/gui/` | Images des menus, en 1920 × 1080. Elles pèsent environ 160 Mo, d'où la taille du jar |
| `textures/item/` | Sceaux dans l'inventaire |
| `textures/entity/` | Sceaux posés. Ne pas les mettre dans `textures/block/` : le jeu charge tout ce dossier dans l'image commune des blocs, qui deviendrait quatre fois plus grande |
| `lang/` | Traductions en français (`fr_fr.json`) et en anglais (`en_us.json`) |

## ROS Evolution en développement

Le code n'utilise pas encore ROS Evolution. Pour l'avoir quand même en lançant le jeu depuis Gradle ou IntelliJ,
copier son jar dans `libs/` (dossier ignoré par git) : `ROS-Evolution-1.20.1/build/libs/ROS-Evolution-<version>.jar`.
La version attendue est `evolution_version` dans `gradle.properties`. Sans ce jar, le mod compile et se lance seul.

## Compilation

```bash
./gradlew.bat build
```

Le jar est dans `build/libs/ROS-Voies-Ninjas-<version>.jar`.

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
