# The K

RPG au tour par tour en Java, réalisé pour le projet EPITECH **2D Game**.

Le Chef, le Sorcier fou et le Dragon traversent la Forêt sombre de réglisse pour reprendre
**le K**, le livre de recettes légendaire volé par le Troll de Voralf.

    ## Le jeu

- **3 héros** aux rôles différents : soigneur, tank à boucliers, dégâts.
- **Combats au tour par tour** : actions prioritaires, puis une pièce décide qui joue en premier.
- **3 niveaux** sur une carte : 3 Dritos, 2 Mramen, puis le boss.
- **Une IA par ennemi** avec une roue de probabilités ; le Troll change de comportement
  à la moitié de ses PV et invoque des Figlins.
- **Pixel art** dessiné à la main, animations, projectiles et effets.

## Lancer le jeu

Prérequis : **Java 21** et **Maven**.

    mvn javafx:run

Le jeu se joue entièrement à la souris.

## Tests et couverture

    mvn clean test

Le rapport de couverture JaCoCo est dans `target/site/jacoco/index.html`.
La logique du jeu (`model`, `ai`, `battle`, `level`, `core`) est couverte à plus de 98 %.

## Documentation

    mvn javadoc:javadoc

La Javadoc est générée dans `target/reports/apidocs/index.html`.

- [Game Design Document](docs/GDD.md)
- [Diagrammes UML](docs/uml/)

## Architecture

| Package       | Rôle                                                        |
| ------------- | ----------------------------------------------------------- |
| `thek.model`  | héros, ennemis, compétences, effets                         |
| `thek.ai`     | roues pondérées et comportement de chaque ennemi            |
| `thek.battle` | un combat : tours, pièce, actions, potions                  |
| `thek.level`  | la carte : nœuds et progression                             |
| `thek.core`   | l'état du jeu : écran en cours, équipe, carte, combat       |
| `thek.view`   | l'affichage JavaFX : menu, carte, combat, fin               |

Design patterns : **Command** (les actions), **Strategy** (l'IA de chaque ennemi),
**State** (les phases du Troll), **Factory** (la création des ennemis),
**Observer** (la view écoute le combat et l'état du jeu),
**Template Method** (les compétences et les effets).

## Équipe

- Khaled Arayed
- Younes Abouri

## Crédits

- Police : **Press Start 2P** (Google Fonts), sous licence SIL Open Font License 1.1,
  voir `src/main/resources/thek/fonts/OFL.txt`.
- Sprites, décors et animations : dessinés par l'équipe avec Pixilart.