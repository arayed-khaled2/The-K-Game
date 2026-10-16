# Game Design Document : The K

> Projet EPITECH « 2D Game » : RPG au tour par tour en Java (POO)
> Version 0.2, document préparé avant le début du développement

---

## 1. Présentation

### 1.1 Pitch

**The K** est un RPG au tour par tour qui se déroule dans un univers aussi gourmand qu'absurde. Le joueur contrôle une équipe assez improbable composée d'un Chef, d'un Sorcier fou et d'un Dragon ridicule.

Leur mission est de traverser la Forêt sombre de réglisse afin de récupérer **le K**, un livre de recettes légendaire qui a été volé par le Troll de Voralf.

### 1.2 Histoire

Tout commence lorsque le roi du royaume de GatoGato décide de goûter au plat le plus délicieux jamais créé. Le problème, c'est que sa recette se trouve dans **le K**, un livre de recettes légendaire écrit par **Kareedo**, considéré comme le plus grand chef cuisinier de tous les temps.

Alors que les cuisiniers du roi s'apprêtent à préparer le fameux plat, le **Troll de Voralf, surnommé « The F »**, fait irruption dans le château. Il vole le livre avant de prendre la fuite et de se cacher dans la **Forêt sombre de réglisse**.

Le roi n'a donc pas d'autre choix que d'envoyer une équipe récupérer le livre. Trois héros sont désignés pour cette mission : **le Chef, le Sorcier et le Dragon**.

Même si cette équipe semble plutôt étrange au premier abord, elle devra traverser la forêt, affronter plusieurs ennemis et finalement faire face au Troll de Voralf pour récupérer le K.

### 1.3 Inspirations

Plusieurs jeux nous ont servi de référence pour construire les différentes parties du gameplay :

* **Combats (Mario & Luigi: Paper Jam Bros)** : nous reprenons notamment la vue de côté, le menu en roue et le système de ciblage avec une flèche.
* **Carte du monde (Super Mario Bros. 3)** : la progression se fait sur une carte en pixel art composée de chemins et de différents nœuds.
* **Déroulement des tours (Pokémon)** : les actions sont choisies avant leur exécution et chaque personnage dispose d'une seule action par tour. Certaines compétences peuvent également être prioritaires.

### 1.4 Boucle de jeu

La progression générale du jeu est assez simple :

**Menu principal → Carte du monde → Combat → Retour à la carte → Combat suivant → … → Boss → Écran de victoire**

Chaque combat remporté permet de débloquer la suite du chemin jusqu'au combat final contre le boss.

---

## 2. Univers et direction artistique

L'univers de **The K** repose principalement sur l'humour et la nourriture. Les différents lieux, personnages et ennemis sont volontairement décalés afin de donner au jeu une identité légère et amusante.

* **Style graphique** : pixel art dessiné à la main avec Pixilart.
* **Ambiance** : absurde, colorée et centrée autour de la nourriture.
* **Lieux prévus** :

  * **Château-Gâteau**, dans le royaume de GatoGato, où commence l'aventure.
  * **Forêt sombre de réglisse**, qui constitue la zone principale du MVP.
  * **Plaine des Nachos** et **Marais de gelée verte**, prévus comme contenu bonus.

### 2.1 Conventions des sprites

Afin de garder une certaine cohérence entre les différents personnages et leurs animations, les sprites suivent quelques règles communes :

* Tous les personnages utilisent une toile de **100 × 100 pixels**.
* Les pieds doivent toujours être alignés sur la dernière ligne de la toile. Cela permet d'avoir une ligne de sol identique pour toutes les animations.
* Les sprites sont exportés en **PNG avec transparence**, avec une image par frame. Les fichiers sources restent conservés au format `.pixil`.
* Les sprites sont agrandis en jeu avec un facteur entier et sans lissage afin de conserver l'aspect pixel art.
* Les tuiles utilisées pour la carte font **16 × 16 pixels**.

### 2.2 Animations

Chaque personnage possède plusieurs animations de base :

* repos ;
* attaque, avec une phase de préparation, la frappe puis le retour ;
* dégâts ;
* KO.

Les animations restent centrées sur le personnage. Les déplacements, comme avancer vers un ennemi puis revenir à sa position de départ, sont gérés directement par le code.

De la même manière, certains effets communs comme le **flash blanc** ou le **tremblement lors d'un impact** sont gérés par le jeu plutôt que dessinés directement dans chaque sprite.

La durée de chaque frame est définie dans le code.

*Les illustrations des personnages seront intégrées ici.*

---

## 3. Carte du monde

### 3.1 Fonctionnement

La carte du monde est volontairement simple et tient sur **un seul écran**. Il n'y a donc pas de scrolling.

Le joueur ne se déplace pas librement sur la carte. L'équipe progresse **de nœud en nœud** en suivant un chemin prédéfini.

Pour avancer, il suffit de cliquer à la souris sur un nœud accessible. Le déplacement de l'équipe entraîne alors le lancement du combat associé.

### 3.2 États des nœuds

Chaque nœud peut avoir trois états différents :

| État       | Couleur | Signification                       |
| ---------- | ------- | ----------------------------------- |
| Verrouillé | Gris    | Le nœud n'est pas encore accessible |
| Disponible | Rouge   | Le prochain combat à effectuer      |
| Terminé    | Bleu    | Le combat a déjà été remporté       |

Lorsqu'un combat est gagné, le nœud correspondant devient bleu et le prochain nœud est débloqué.

### 3.3 Nœuds

Pour le MVP, la carte contient trois combats :

| Nœud | Ennemis                |
| ---- | ---------------------- |
| 1    | 3 Dritos               |
| 2    | 2 Mramen               |
| 3    | Troll de Voralf (boss) |

Le sprite de l'ennemi est affiché directement au-dessus de son nœud afin que le joueur puisse avoir une idée de ce qui l'attend.

Chaque nœud possède également son propre décor de combat.

### 3.4 Périmètre

Pour la première version du jeu, nous nous concentrons sur une seule carte : la **Forêt sombre de réglisse**, avec ses trois nœuds.

L'objectif bonus est d'ajouter trois cartes différentes, une pour chaque zone de l'univers.

Les cartes seront définies dans des fichiers de données à l'aide de **Tiled**, accompagnés de la liste des nœuds. L'idée est ainsi de pouvoir ajouter une nouvelle carte sans avoir à modifier le code du jeu.

---

## 4. Système de combat

### 4.1 Vue et interface

Les combats se déroulent avec une vue de côté. Les trois héros sont placés à gauche de l'écran tandis que les ennemis se trouvent en face, à droite.

Pour choisir une action, le joueur utilise une **roue de commandes** contenant les différentes possibilités du personnage : attaque, compétences et objets.

Une fois l'action choisie, une **flèche indique la cible** lorsque cela est nécessaire.

L'ensemble des actions des trois héros est contrôlé à la souris.

### 4.2 Déroulement d'un tour

Chaque tour suit plusieurs étapes :

1. Le joueur choisit une action pour chacun de ses héros encore en vie. En parallèle, l'IA choisit les actions des ennemis. Les deux camps ne connaissent pas les choix de l'autre.
2. Les **actions prioritaires** sont exécutées en premier, indépendamment du résultat de la pièce. Il s'agit de Réanimation céleste, Flamme ardente, Mur de flammes et Prison de flammes.
3. Une **pièce** est ensuite lancée pour déterminer l'ordre d'action :

   * **Rouge** : les ennemis jouent avant les héros.
   * **Bleu** : les héros jouent avant les ennemis.
4. Les effets de fin de tour sont appliqués. Cela comprend notamment la Cascade de sauce, la disparition des boucliers et des effets temporaires, ainsi que la diminution des temps de recharge.
5. Le tour suivant commence.

### 4.3 Règles générales

Quelques règles s'appliquent à tous les combats :

* Chaque personnage ne peut effectuer **qu'une seule action par tour**.
* Si une cible meurt avant que l'action prévue contre elle ne soit exécutée, cette action est annulée.
* Un personnage qui meurt avant son tour ne peut évidemment plus effectuer son action.
* Les soins ne peuvent jamais dépasser le maximum de **20 PV**. Soigner un personnage qui a déjà tous ses PV ne produit aucun effet.
* Les boucliers prennent les dégâts avant les PV. Ils durent **un tour** et ne peuvent pas se cumuler. Si plusieurs boucliers sont appliqués sur la même cible, seul le plus puissant est conservé.
* Les dégâts ne peuvent jamais faire descendre les PV sous 0.

### 4.4 Ressources

Chaque héros dispose de :

* **20 PV** ;
* **20 PC**, utilisés pour les compétences.

Les PC ne se régénèrent pas automatiquement pendant un combat. En revanche, les PV et les PC sont entièrement restaurés à la fin de chaque combat.

Le joueur dispose également de deux types de potions, utilisables une fois chacune par combat :

| Objet          | Effet                   | Cible           |
| -------------- | ----------------------- | --------------- |
| Potion de soin | Remet les PV au maximum | Un héros vivant |
| Potion de PC   | Remet les PC au maximum | Un héros vivant |

Utiliser une potion compte comme l'action du personnage pour le tour.

### 4.5 Victoire et défaite

Le combat est gagné lorsque tous les ennemis sont vaincus.

Le nœud passe alors en bleu et le joueur peut continuer son chemin. Après avoir vaincu le boss, un écran de victoire apparaît et le **K est récupéré**.

À l'inverse, si les trois héros meurent, le joueur perd le combat. Un écran de **Game Over** apparaît avant de ramener le joueur sur la carte, devant le nœud perdu. Celui-ci reste rouge afin que le combat puisse être recommencé.

---

## 5. Les héros

Les trois héros commencent avec les mêmes statistiques de base :

* **20 PV** ;
* **20 PC** ;
* une attaque normale infligeant **3 dégâts** gratuitement.

La mention **(prioritaire)** indique qu'une compétence est exécutée avant les autres actions, quel que soit le résultat de la pièce.

### 5.1 Le Chef (soigneur)

Le Chef est principalement là pour maintenir l'équipe en vie. Il dispose de plusieurs compétences orientées vers les soins et la réanimation.

| Compétence                        | PC | Effet                                         | Cible                            | Recharge |
| --------------------------------- | -- | --------------------------------------------- | -------------------------------- | -------- |
| Cascade de sauce                  | 3  | +2 PV à la fin de chaque tour pendant 2 tours | Toute l'équipe, lui compris      | Aucune   |
| Burgheal                          | 7  | +15 PV                                        | Un allié ou lui-même             | 1 tour   |
| Réanimation céleste (prioritaire) | 10 | Ramène un allié à la vie avec tous ses PV     | Un allié mort, mais pas lui-même | 3 tours  |

La **Cascade de sauce** ne peut pas être relancée tant qu'elle est déjà active.

Les différents soins peuvent se cumuler. Par exemple, un héros qui reçoit 1 PV grâce à un effet, 2 PV grâce à la Cascade et 15 PV grâce à Burgheal récupère 18 PV au total, sans jamais dépasser la limite de 20 PV.

Le Chef ne peut pas utiliser Réanimation céleste sur lui-même.

### 5.2 Le Sorcier fou (tank)

Le Sorcier fou est le personnage défensif de l'équipe. Il utilise principalement ses pouvoirs liés aux flammes pour protéger ses alliés ou empêcher les ennemis d'agir.

| Compétence                      | PC | Effet                                   | Cible                       | Recharge |
| ------------------------------- | -- | --------------------------------------- | --------------------------- | -------- |
| Flamme ardente (prioritaire)    | 3  | Bouclier de 3 PV pendant un tour        | Toute l'équipe, lui compris | Aucune   |
| Mur de flammes (prioritaire)    | 7  | Bouclier de 10 PV pendant un tour       | Un allié ou lui-même        | Aucune   |
| Prison de flammes (prioritaire) | 10 | Empêche l'ennemi d'agir pendant un tour | Un ennemi                   | Aucune   |

Par exemple, si un héros protégé par **Flamme ardente** reçoit une attaque de 5 dégâts, le bouclier absorbe 3 dégâts et le héros ne perd finalement que 2 PV.

La **Prison de flammes** ne fonctionne cependant pas contre le Troll de Voralf lorsqu'il est en phase 2.

### 5.3 Le Dragon (dégâts)

Le Dragon est le personnage spécialisé dans les dégâts. Ses attaques sont volontairement exagérées et son style repose beaucoup sur les attaques sonores.

| Compétence    | PC | Effet                                              | Cible            | Recharge |
| ------------- | -- | -------------------------------------------------- | ---------------- | -------- |
| Super attaque | 0  | 5 dégâts                                           | Un ennemi        | 1 tour   |
| Cri strident  | 3  | Réduit de 3 les dégâts des ennemis pendant un tour | Tous les ennemis | Aucune   |
| Sonicboom     | 5  | 10 dégâts                                          | Un ennemi        | 2 tours  |
| Mégaphone     | 10 | 15 dégâts                                          | Tous les ennemis | 3 tours  |

Le **Mégaphone** commence chaque combat en recharge. Il devient donc disponible à partir du tour 3.

Le **Cri strident** n'est pas une compétence prioritaire. Le joueur doit donc anticiper les attaques ennemies pour l'utiliser au bon moment.

Face au Troll de Voralf en phase 2, le bonus ×1,5 est appliqué en premier, puis la réduction du Cri strident. Par exemple, l'attaque de 15 dégâts passe à 22, puis à 19 avec le Cri strident.

---

## 6. Les ennemis

### 6.1 Règles communes de l'IA

Les ennemis utilisent un système de **roue pondérée invisible** pour choisir leur action.

Chaque action possède une probabilité. Lorsqu'une action devient impossible, inutile ou temporairement bloquée, elle est retirée de la roue et les probabilités restantes sont automatiquement recalculées.

Pour le ciblage, l'ennemi choisit au hasard un héros encore vivant.

Les statistiques des ennemis, comme leurs PV, leurs dégâts ou leurs probabilités d'action, sont stockées dans un fichier de configuration. Cela permettra de modifier facilement l'équilibrage du jeu sans avoir besoin de recompiler le programme.

> Les statistiques présentées ci-dessous sont des valeurs de départ. Elles pourront évoluer après les premiers tests.

### 6.2 Dritos (nœud 1)

Les Dritos sont les premiers ennemis rencontrés. Ils possèdent **20 PV**.

| Action  | Effet    | Cible    |
| ------- | -------- | -------- |
| Soin    | +3 PV    | Lui-même |
| Attaque | 3 dégâts | Un héros |
| Laser   | 5 dégâts | Un héros |

Normalement, les trois actions ont chacune **1 chance sur 3** d'être choisies.

Le Soin est retiré de la roue lorsque le Dritos possède déjà tous ses PV. Au premier tour, par exemple, seules l'Attaque et le Laser restent disponibles, avec une probabilité de 50 % chacune.

Après avoir utilisé son Laser, celui-ci est bloqué pendant le tour suivant.

### 6.3 Mramen (nœud 2)

Les Mramen sont des ennemis de type ninja avec **35 PV**. Ils disposent de trois attaques différentes.

| Action    | Dégâts | Probabilité |
| --------- | ------ | ----------- |
| Attaque 1 | 3      | 50 %        |
| Attaque 2 | 5      | 25 %        |
| Attaque 3 | 10     | 25 %        |

Lorsqu'une attaque de 5 ou de 10 dégâts est utilisée, elle est bloquée pendant le tour suivant. Les probabilités des autres attaques sont alors recalculées.

### 6.4 Le Troll de Voralf, « The F » (boss)

Le Troll de Voralf est le boss final du jeu. Il possède **80 PV** et son comportement change lorsqu'il passe sous la moitié de ses PV.

#### Phase 1 : plus de 40 PV

Pendant cette première phase, le Troll dispose de trois attaques :

| Action    | Dégâts | Probabilité |
| --------- | ------ | ----------- |
| Attaque 1 | 5      | 50 %        |
| Attaque 2 | 7      | 25 %        |
| Attaque 3 | 15     | 25 %        |

Les mêmes règles de blocage que pour le Mramen sont utilisées.

Durant cette phase, le Troll est vulnérable à la **Prison de flammes**.

#### Phase 2 : 40 PV ou moins

Une fois arrivé à 40 PV ou moins, le Troll devient beaucoup plus dangereux.

Ses dégâts sont multipliés par **1,5**, avec un arrondi à l'inférieur. Ses attaques infligent alors respectivement **7, 10 et 22 dégâts**.

Si le Dragon utilise le Cri strident, la réduction de 3 dégâts s'applique après le bonus ×1,5. Les attaques infligent alors **4, 7 et 19 dégâts**.

Il devient également immunisé contre la Prison de flammes et gagne une nouvelle capacité : **l'Invocation** d'un Figlin.

| Action     | Dégâts | Probabilité |
| ---------- | ------ | ----------- |
| Attaque 1  | 7      | 30 %        |
| Attaque 2  | 10     | 30 %        |
| Attaque 3  | 22     | 20 %        |
| Invocation | Aucun  | 20 %        |

Le Troll peut invoquer au maximum **2 Figlins en même temps**.

Lorsque deux Figlins sont déjà présents, l'Invocation est retirée de la roue. Les probabilités deviennent alors :

* Attaque 1 : 37,5 % ;
* Attaque 2 : 37,5 % ;
* Attaque 3 : 25 %.

Dès qu'un Figlin meurt, l'Invocation redevient disponible.

Contrairement aux autres compétences, l'Invocation n'est pas bloquée au tour suivant.

### 6.5 Figlin

Les Figlins sont de petits trolls invoqués par le boss. Ils possèdent seulement **10 PV**.

Ils n'ont qu'une seule action : attaquer un héros vivant au hasard et lui infliger **3 dégâts**.

Ils ne disposent donc pas de roue de sélection.

Le bonus de dégâts ×1,5 de la phase 2 du Troll ne s'applique pas aux Figlins.

---

## 7. Écrans et HUD

Le jeu comporte plusieurs écrans principaux :

| Écran          | Contenu                                                                   |
| -------------- | ------------------------------------------------------------------------- |
| Menu principal | Jouer, Quitter                                                            |
| Carte du monde | Carte, nœuds colorés et sprite des ennemis                                |
| Combat         | Héros, ennemis, roue d'actions, flèche de ciblage et résultat de la pièce |
| Victoire       | Fin du jeu après le boss et récupération du K                             |
| Game Over      | Défaite puis retour sur la carte                                          |

Pendant les combats, le **HUD** affiche les informations importantes pour permettre au joueur de suivre facilement la situation :

* PV de chaque héros ;
* PC de chaque héros ;
* boucliers actifs ;
* PV des ennemis ;
* temps de recharge des compétences ;
* effets actifs comme Cascade, Cri strident ou Prison ;
* objets encore disponibles.

---

## 8. Contrôles

Le jeu se joue entièrement à la souris.

| Contexte       | Contrôle                                                    |
| -------------- | ----------------------------------------------------------- |
| Carte du monde | Cliquer sur un nœud disponible                              |
| Combat         | Choisir une action dans la roue puis sélectionner une cible |
| Menus          | Utiliser la souris                                          |

---

## 9. Technique

### 9.1 Outils

Le projet sera développé avec plusieurs outils :

* **Java** pour le développement du jeu ;
* **JavaFX** pour l'interface et le rendu ;
* **Maven** pour la gestion du projet ;
* **JUnit 5** pour les tests ;
* **JaCoCo** pour suivre la couverture des tests ;
* **Javadoc** pour la documentation du code ;
* **Tiled** pour créer les cartes ;
* **Pixilart** pour les sprites et les tuiles ;
* **Git / GitHub** pour le suivi et le partage du code.

### 9.2 Architecture

Le projet sera organisé de manière à séparer au maximum la logique du jeu de son affichage.

```text
src/main/java/
├── core/      : boucle de jeu, gestion des états, inputs
├── battle/    : combat : Battle, actions, BattleListener
├── model/     : héros, ennemis, compétences, objets
│                (logique pure)
├── ai/        : roues pondérées et comportements des ennemis
├── level/     : carte du monde, nœuds et chargement des fichiers
└── view/      : rendu JavaFX, animations et HUD

src/test/java/ : tests JUnit
```

Cette séparation doit notamment permettre de tester la logique du jeu sans avoir besoin de lancer l'interface graphique.

Le générateur aléatoire sera également injecté dans les tests avec une graine fixe. Les résultats seront ainsi reproductibles, ce qui facilitera la recherche de bugs.

Une classe d'animation générique pourra être utilisée pour gérer les différentes frames de tous les personnages.

Enfin, l'équilibrage du jeu pourra être testé automatiquement en simulant un grand nombre de combats.

### 9.3 Design patterns prévus

Plusieurs design patterns seront utilisés pour garder une architecture claire et faciliter l'évolution du projet.

| Pattern                      | Utilisation                                                                                                                   |
| ---------------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| **State**                    | Gestion des différents états du jeu : menu, carte, combat, victoire, Game Over, mais aussi états des nœuds et phases du Troll |
| **Command**                  | Représentation des différentes actions disponibles dans la roue : attaque, compétence ou objet                                |
| **Strategy**                 | Gestion du comportement propre à chaque type d'ennemi                                                                         |
| **Factory**                  | Création des ennemis, des rencontres et des Figlins invoqués                                                                  |
| **Observer**                 | Mise à jour du HUD et validation des nœuds après une victoire                                                                 |
| **Héritage / polymorphisme** | Utilisation d'une classe abstraite `Hero` et de compétences propres à chaque héros                                            |

Les diagrammes UML correspondants sont disponibles dans `docs/uml/`.

---

## 10. Points encore à définir

Un seul élément reste à préciser pendant le développement :

* ajuster les PV des ennemis après les premiers tests afin d'obtenir un niveau de difficulté satisfaisant.

Ce point pourra donc évoluer pendant les phases de test et d'équilibrage du jeu.