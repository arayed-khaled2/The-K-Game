# Game Design Document : The K

## 1. Présentation

### 1.1 Pitch

**The K** est un RPG au tour par tour qui se déroule dans un univers aussi gourmand qu'absurde. Le joueur contrôle une équipe assez improbable composée d'un Chef, d'un Sorcier fou et d'un Dragon ridicule.

Leur mission est de traverser la Forêt sombre de réglisse afin de récupérer **le K**, un livre de recettes légendaire qui a été volé par le Troll de Voralf.

### 1.2 Histoire

Tout commence lorsque le roi du royaume de GatoGato décide de goûter au plat le plus délicieux jamais créé. Le problème, c'est que sa recette se trouve dans **le K**, un livre de recettes légendaire écrit par **Kareedo**, considéré comme le plus grand chef cuisinier de tous les temps.

Alors que les cuisiniers du roi s'apprêtent à préparer le fameux plat, le **Troll de Voralf, surnommé « The F »**, fait irruption dans le château. Il vole le livre avant de prendre la fuite et de se cacher dans la **Forêt sombre de réglisse**.

Le roi envoie alors trois héros récupérer le livre : **le Chef, le Sorcier fou et le Dragon**. Même si cette équipe semble étrange, elle devra traverser la forêt, affronter plusieurs ennemis et finalement battre le Troll de Voralf.

### 1.3 Inspirations

* **Combats (Mario & Luigi: Paper Jam Bros)** : vue de côté, équipe de trois héros face aux ennemis, flèche de ciblage.
* **Carte du monde (Super Mario Bros. 3)** : une carte en pixel art avec un chemin et des nœuds à débloquer.
* **Déroulement des tours (Pokémon)** : les actions sont choisies avant d'être jouées, une seule action par personnage et par tour, et certaines compétences sont prioritaires.

### 1.4 Boucle de jeu

**Menu principal → Carte du monde → Combat → Écran « Victoire ! » → Carte → Combat suivant → … → Boss → Écran de victoire finale**

Chaque combat gagné débloque le nœud suivant, jusqu'au combat final contre le boss.

### 1.5 Périmètre (POC)

Comme le permet le sujet, The K est une preuve de concept centrée sur **la brique de base du RPG : le combat au tour par tour**, avec une carte de trois niveaux. La progression des héros (expérience, niveaux) et un vrai inventaire sont prévus comme évolutions (section 12).

---

## 2. Univers et direction artistique

L'univers repose sur l'humour et la nourriture. Les lieux, les personnages et les ennemis sont volontairement décalés pour donner au jeu une identité légère.

* **Style graphique** : pixel art dessiné à la main avec Pixilart.
* **Ambiance** : absurde, colorée, centrée sur la nourriture.
* **Police** : Press Start 2P (police pixel, licence SIL Open Font License), pour que le texte ait le même style que les sprites.
* **Lieux** :
  * **Château-Gâteau**, dans le royaume de GatoGato, où commence l'aventure (visible sur le menu et la carte) ;
  * **Forêt sombre de réglisse**, la carte du jeu ;
  * **Plaine des Nachos** et **Marais de gelée verte**, prévus en évolution.
* **Arènes** : chaque combat a son décor : le désert des Dritos, le temple ramen des Mramen et le donjon du Troll.

### 2.1 Conventions des sprites

* Chaque image d'animation fait **100 × 100 pixels** (sauf l'apparition du Dragon, en 250 × 250, car sa flamme dépasse).
* Les pieds sont toujours sur la dernière ligne de l'image, pour que tous les personnages aient la même ligne de sol.
* Une animation est une **bande horizontale** de PNG transparents : l'image n commence à x = n × 100.
* Le fichier `animations.txt` décrit chaque animation : son image, sa taille, son nombre d'images et la durée de chacune.
* Les images sont agrandies **sans lissage** avec un facteur entier : ×4 en combat (400 × 225 → 1600 × 900), ×5 pour le menu et la carte (320 × 180 → 1600 × 900).

### 2.2 Animations

Chaque personnage possède :

* une **apparition** (spawn) au début du combat ;
* une animation de **repos** (idle) en boucle ;
* une **attaque de base** ;
* une animation de **dégâts** (hit) ;
* une animation par **compétence**.

Le Troll a une deuxième série d'animations pour sa phase 2. Certaines actions ont aussi :

* un **projectile** qui vole de l'attaquant vers la cible (jet du Sorcier, burger du Chef, onde du Dragon, boule du Mramen) ;
* un **effet** joué sur la cible (soin, sauce, réanimation, boucliers, Prison de flammes, éclair du Dritos).

La Prison de flammes reste affichée tant que l'ennemi est enfermé.

---

## 3. Carte du monde

### 3.1 Fonctionnement

La carte tient sur **un seul écran**, sans scrolling. L'équipe ne se déplace pas librement : elle progresse **de nœud en nœud** le long d'un chemin prédéfini.

Le pion de l'équipe est posé devant le nœud disponible. Pour lancer un combat, le joueur clique sur ce nœud.

### 3.2 États des nœuds

| État       | Couleur | Signification                       |
| ---------- | ------- | ----------------------------------- |
| Verrouillé | Gris    | Le nœud n'est pas encore accessible |
| Disponible | Rouge   | Le prochain combat à faire          |
| Terminé    | Bleu    | Le combat a été gagné               |

Quand un combat est gagné, son nœud devient bleu et le nœud suivant est débloqué. Seul un nœud disponible est cliquable.

### 3.3 Nœuds

| Nœud | Ennemis                | Arène        |
| ---- | ---------------------- | ------------ |
| 1    | 3 Dritos               | Désert       |
| 2    | 2 Mramen               | Temple ramen |
| 3    | Troll de Voralf (boss) | Donjon       |

---

## 4. Système de combat

### 4.1 Vue et interface

Le combat se joue en vue de côté. Les héros sont à gauche et les ennemis à droite, chacun en **triangle** : un personnage devant et deux derrière.

* **Panneau des héros** (en haut à gauche) : pour chaque héros, son nom, sa barre de PV, sa barre de PC, son bouclier (« +3 ») et ses effets actifs (« Cascade »). Le héros qui choisit son action a son nom en jaune ; un héros K.O. est grisé.
* **Ennemis** : leur nom et leur barre de PV au-dessus de la tête.
* **« Tour N »** en haut à droite.
* **Menu du héros** : à côté du héros qui choisit, avec une flèche jaune au-dessus de sa tête. Il propose **Attaque**, **Compétence** et **Objet**. La liste des compétences affiche leur coût en PC, et une compétence impossible à utiliser (PC insuffisants, recharge, aucune cible valable) est grisée.
* **Ciblage** : quand la souris passe sur une cible valable, une **flèche blanche** apparaît au-dessus de sa tête. Un clic gauche valide, un clic droit annule. Les compétences de groupe n'ont pas besoin de cible.
* **Pendant le tour** : chaque action est rejouée une par une avec son animation, et une phrase s'affiche en bas de l'écran (« Le Dritos 3 attaque le Chef »).

### 4.2 Déroulement d'un tour

1. Le joueur choisit une action pour chaque héros vivant. L'IA choisit celles des ennemis. Aucun camp ne voit les choix de l'autre.
2. Les **actions prioritaires** sont jouées en premier, quel que soit le résultat de la pièce : Réanimation céleste, Flamme ardente, Mur de flammes et Prison de flammes.
3. Une **pièce** décide de l'ordre des autres actions :
   * **Rouge** : les ennemis jouent avant les héros ;
   * **Bleu** : les héros jouent avant les ennemis.
4. **Fin de tour** : la Cascade de sauce soigne, les boucliers disparaissent, les effets temporaires perdent un tour et les temps de recharge diminuent.
5. Le tour suivant commence.

### 4.3 Règles générales

* Chaque personnage ne fait **qu'une seule action par tour**.
* Si une cible meurt avant qu'une action contre elle soit jouée, cette action est **annulée** et n'est pas affichée.
* Un personnage mort ne joue plus son action.
* Les soins ne dépassent jamais les PV maximum.
* Les **boucliers** prennent les dégâts avant les PV et durent **un tour**. Ils ne s'additionnent pas : si une cible reçoit plusieurs boucliers, seul le plus grand est gardé.
* Les PV ne descendent jamais sous 0.
* Un ennemi vaincu disparaît de l'écran. Un héros K.O. reste visible pour pouvoir être réanimé.

### 4.4 Ressources

Chaque héros a **20 PV** et **20 PC**. Les PC servent aux compétences et ne se régénèrent pas pendant un combat.

À la fin de chaque combat gagné, l'équipe est entièrement restaurée : PV, PC, temps de recharge, et les héros K.O. sont relevés.

L'équipe dispose de deux potions, chacune **utilisable une fois par combat** :

| Objet          | Effet                   | Cible           |
| -------------- | ----------------------- | --------------- |
| Potion de soin | Remet les PV au maximum | Un héros vivant |
| Potion de PC   | Remet les PC au maximum | Un héros vivant |

Boire une potion compte comme l'action du héros pour ce tour. Une potion déjà choisie par un autre héros pendant le même tour est grisée.

### 4.5 Victoire et défaite

Le combat est gagné quand tous les ennemis sont vaincus. Un écran **« VICTOIRE ! Prochain niveau débloqué »** s'affiche par-dessus l'arène, puis le bouton **Continuer** ramène à la carte. Après le boss, l'écran de **victoire finale** annonce que le K est récupéré, avec les boutons **Nouvelle partie** et **Menu**.

Si les trois héros sont K.O., c'est le **Game Over**. Le bouton **Réessayer** ramène sur la carte avec l'équipe soignée : le nœud perdu reste rouge et peut être recommencé. Le bouton **Menu** ramène au menu principal.

---

## 5. Les héros

Les trois héros ont **20 PV**, **20 PC** et une attaque de base gratuite de **3 dégâts**.

**(prioritaire)** : la compétence est jouée avant les autres actions, quel que soit le résultat de la pièce.
**Recharge** : nombre de tours à attendre avant de pouvoir la relancer.

### 5.1 Le Chef (soigneur)

Le Chef maintient l'équipe en vie.

| Compétence                        | PC | Effet                                         | Cible                       | Recharge |
| --------------------------------- | -- | --------------------------------------------- | --------------------------- | -------- |
| Cascade de sauce                  | 3  | +3 PV à la fin de chaque tour pendant 2 tours | Toute l'équipe, lui compris | Aucune   |
| Burgheal                          | 7  | +15 PV                                        | Un allié ou lui-même        | 1 tour   |
| Réanimation céleste (prioritaire) | 10 | Ramène un allié K.O. avec tous ses PV         | Un allié K.O.               | 3 tours  |

La Cascade de sauce ne peut pas être relancée tant qu'elle est active. Les soins se cumulent, sans jamais dépasser 20 PV.

### 5.2 Le Sorcier fou (tank)

Le Sorcier fou protège l'équipe et neutralise les ennemis avec ses flammes.

| Compétence                      | PC | Effet                                   | Cible                       | Recharge |
| ------------------------------- | -- | --------------------------------------- | --------------------------- | -------- |
| Flamme ardente (prioritaire)    | 3  | Bouclier de 3 PV pendant un tour        | Toute l'équipe, lui compris | Aucune   |
| Mur de flammes (prioritaire)    | 7  | Bouclier de 10 PV pendant un tour       | Un allié ou lui-même        | Aucune   |
| Prison de flammes (prioritaire) | 10 | Empêche l'ennemi d'agir pendant un tour | Un ennemi                   | Aucune   |

Exemple : un héros protégé par Flamme ardente qui reçoit 5 dégâts perd seulement 2 PV.

La Prison de flammes ne fonctionne pas sur le Troll de Voralf en phase 2 : l'action est annulée et ne coûte pas de PC.

### 5.3 Le Dragon (dégâts)

Le Dragon inflige les dégâts, surtout avec des attaques sonores.

| Compétence    | PC | Effet                                                 | Cible            | Recharge |
| ------------- | -- | ----------------------------------------------------- | ---------------- | -------- |
| Super attaque | 0  | 5 dégâts                                              | Un ennemi        | 1 tour   |
| Cri strident  | 3  | Réduit de 3 les dégâts des ennemis pendant deux tours | Tous les ennemis | Aucune   |
| Sonicboom     | 5  | 10 dégâts                                             | Un ennemi        | 2 tours  |
| Mégaphone     | 10 | 15 dégâts                                             | Tous les ennemis | 3 tours  |

Le Mégaphone n'est disponible qu'**à partir du tour 3**.

Le Cri strident n'est pas prioritaire : le joueur doit anticiper les attaques ennemies. Il touche aussi un Figlin invoqué pendant le tour.

Contre le Troll en phase 2, le bonus ×1,5 s'applique d'abord, puis la réduction du Cri strident : 15 dégâts → 22 → 19.

---

## 6. Les ennemis

### 6.1 Règles communes de l'IA

Chaque ennemi choisit son action avec une **roue pondérée invisible** : chaque action a un poids. Quand une action est impossible, inutile ou bloquée, elle est retirée de la roue et les probabilités des autres sont recalculées.

Pour attaquer, l'ennemi vise un héros vivant au hasard.

Les statistiques des ennemis sont des constantes dans le code (`EnemyFactory` et les classes de comportement), ce qui les rend faciles à retrouver et à tester.

### 6.2 Dritos (nœud 1)

**20 PV.**

| Action  | Effet    | Cible    | Poids |
| ------- | -------- | -------- | ----- |
| Soin    | +3 PV    | Lui-même | 1/3   |
| Attaque | 3 dégâts | Un héros | 1/3   |
| Laser   | 5 dégâts | Un héros | 1/3   |

* Le Soin est retiré de la roue quand le Dritos a tous ses PV. Au premier tour, l'Attaque et le Laser ont donc chacun 50 %.
* Après un Laser, le Laser est bloqué au tour suivant.

### 6.3 Mramen (nœud 2)

Ninjas en bol de ramen. **45 PV.**

| Action    | Dégâts | Probabilité |
| --------- | ------ | ----------- |
| Attaque 1 | 3      | 50 %        |
| Attaque 2 | 5      | 25 %        |
| Attaque 3 | 10     | 25 %        |

Après l'Attaque 2 ou l'Attaque 3, cette attaque est bloquée au tour suivant.

### 6.4 Le Troll de Voralf, « The F » (boss)

**70 PV.** Son comportement change quand il descend à la moitié de ses PV. Dans le code, chaque phase est un objet (`PhaseOne`, `PhaseTwo`) : quand le Troll passe sous 35 PV, sa phase 1 est remplacée par une phase 2, et il ne revient jamais en arrière (pattern State, voir 9.3).

#### Phase 1 : plus de 35 PV

| Action    | Dégâts | Probabilité |
| --------- | ------ | ----------- |
| Attaque 1 | 5      | 50 %        |
| Attaque 2 | 7      | 25 %        |
| Attaque 3 | 15     | 25 %        |

* L'Attaque 2 ou l'Attaque 3 est bloquée au tour suivant (le blocage est gardé au passage en phase 2).
* Le Troll est vulnérable à la Prison de flammes.

#### Phase 2 : 35 PV ou moins

* Ses dégâts sont multipliés par **1,5** (arrondi à l'inférieur) : **7, 10 et 22**. Avec le Cri strident : **4, 7 et 19**.
* Il est **immunisé contre la Prison de flammes**.
* **Invocation forcée** : au premier tour de la phase 2, il invoque obligatoirement un Figlin (si 2 Figlins sont déjà en vie, il attend qu'une place se libère).
* Ensuite, il peut invoquer avec sa roue :

| Action     | Dégâts | Probabilité |
| ---------- | ------ | ----------- |
| Attaque 1  | 7      | 30 %        |
| Attaque 2  | 10     | 30 %        |
| Attaque 3  | 22     | 20 %        |
| Invocation | —      | 20 %        |

* Il peut avoir au maximum **2 Figlins en vie**. Avec 2 Figlins, l'Invocation sort de la roue (Attaque 1 : 37,5 %, Attaque 2 : 37,5 %, Attaque 3 : 25 %). Dès qu'un Figlin meurt, elle revient.
* L'Invocation n'est jamais bloquée au tour suivant.

### 6.5 Figlin

Petits trolls invoqués par le boss. **10 PV.** Une seule action : **3 dégâts** à un héros vivant au hasard, donc pas de roue. Le bonus ×1,5 du Troll ne s'applique pas aux Figlins.

---

## 7. Écrans

| Écran           | Contenu                                                                                  |
| --------------- | ---------------------------------------------------------------------------------------- |
| Menu principal  | Titre, boutons dessinés **Jouer** et **Quitter**                                          |
| Carte du monde  | Carte, nœuds colorés selon leur état, pion de l'équipe                                   |
| Combat          | Arène, héros et ennemis, panneau des héros, menu du héros, flèches, phrase de l'action  |
| Victoire        | Entre deux combats : « VICTOIRE ! Prochain niveau débloqué » + **Continuer**              |
| Victoire finale | Après le boss : **Nouvelle partie**, **Menu**                                             |
| Game Over       | **Réessayer**, **Menu**                                                                   |

---

## 8. Contrôles

Le jeu se joue entièrement à la souris.

| Contexte       | Contrôle                                                                      |
| -------------- | ----------------------------------------------------------------------------- |
| Menus          | Cliquer sur un bouton                                                         |
| Carte du monde | Cliquer sur le nœud disponible                                                |
| Combat         | Cliquer sur une action, puis sur une cible ; clic droit pour annuler la cible |

---

## 9. Technique

### 9.1 Outils

* **Java 21** et **JavaFX 21** pour le jeu et l'affichage ;
* **Maven** pour la compilation et le lancement (`mvn javafx:run`) ;
* **JUnit 5** pour les tests et **JaCoCo** pour la couverture ;
* **Javadoc** pour la documentation (`mvn javadoc:javadoc`) ;
* **Pixilart** pour les sprites et les décors ;
* **Git / GitHub** pour le partage du code.

### 9.2 Architecture

La logique du jeu est séparée de son affichage : tout se teste sans ouvrir de fenêtre.

```text
src/main/java/thek/
├── Main      : lance la fenêtre
├── model/    : héros, ennemis, compétences, effets
├── ai/       : roues pondérées et comportement de chaque ennemi
├── battle/   : un combat : tours, pièce, actions, potions
├── level/    : la carte : nœuds et progression
├── core/     : l'état du jeu : écran en cours, équipe, carte, combat
└── view/     : l'affichage JavaFX : menu, carte, combat, fin

src/main/resources/thek/ : images, animations.txt, police, style.css
src/test/java/thek/      : tests JUnit, un fichier par classe
```

Le hasard (pièce, IA) passe par un générateur injecté. Dans les tests, il a une graine fixe ou un tirage imposé (`FixedRandom`) : les résultats sont reproductibles.

Dans la view, toute la logique est sortie dans des classes sans JavaFX (rejeu du tour, choix des cibles, positions, animations) pour pouvoir être testée.

### 9.3 Design patterns

| Pattern                      | Où dans le code                                                                                                      |
| ---------------------------- | -------------------------------------------------------------------------------------------------------------------- |
| **Command**                  | `Action` et ses implémentations `AttackAction`, `SkillAction`, `ItemAction`, `EnemyAction` : une action est un objet créé pendant le choix, puis exécuté plus tard |
| **Strategy**                 | `EnemyBehavior` : une IA par ennemi (`DritosBehavior`, `MramenBehavior`, `TrollBehavior`, `FiglinBehavior`)           |
| **State**                    | `TrollPhase` : chaque phase du Troll est un objet (`PhaseOne`, `PhaseTwo`) avec sa propre roue et ses propres règles ; `TrollBehavior` délègue à la phase en cours et la remplace sous 35 PV. `GameState` utilise aussi une machine à états simple avec l'enum `GameScreen` |
| **Factory**                  | `EnemyFactory` : crée les ennemis, les rencontres de chaque nœud et les Figlins invoqués                             |
| **Observer**                 | `BattleListener` (la view est prévenue de chaque action jouée) et `GameListener` (la view est prévenue des changements d'écran) |
| **Template Method**          | `Skill.use()` vérifie la cible, les PC et la recharge, puis appelle `apply()`, redéfinie par chaque compétence ; `StatusEffect.endTurn()` appelle `onTurnEnd()`, redéfinie par chaque effet |
| **Héritage / polymorphisme** | `Combatant` → `Hero` / `Enemy` ; `Hero` → `Chef`, `MadSorcerer`, `Dragon` ; `Skill` et `StatusEffect` avec une sous-classe par compétence et par effet |

Les diagrammes UML sont dans `docs/uml/`.

### 9.4 Tests et qualité

* Un fichier de test par classe, avec des `@Nested` par fonctionnalité et des noms de tests en français.
* Couverture JaCoCo : **98 à 100 %** sur la logique du jeu (`model`, `ai`, `battle`, `level`, `core`). Les classes qui dessinent avec JavaFX se testent en jouant.
* Javadoc complète, vérifiée avec `-Xdoclint:all`.

---

## 10. Équilibrage

Les valeurs ont été réglées en jouant des parties de test sur un prototype, puis en simulant des combats :

* **Combat 1 (Dritos)** : facile, pour apprendre les commandes.
* **Combat 2 (Mramen)** : tendu, il faut gérer les PC et les soins.
* **Combat 3 (Troll)** : difficile, il faut utiliser les boucliers, le Cri strident et la Prison au bon moment.

Avec seulement des attaques de base, l'équipe ne peut pas gagner : les compétences sont indispensables.

---

## 11. Écarts avec la version 0.2

| Version 0.2                                  | Jeu final                                         | Raison                                                 |
| -------------------------------------------- | ------------------------------------------------- | ------------------------------------------------------ |
| Mramen 35 PV                                 | 45 PV                                             | Le combat 2 était trop rapide                          |
| Troll 80 PV, phase 2 à 40 PV                 | 70 PV, phase 2 à 35 PV                            | Le boss était trop long à battre                       |
| Pas d'invocation forcée                      | Invocation forcée au début de la phase 2          | Le Troll pouvait finir le combat sans jamais invoquer  |
| Cascade de sauce : +2 PV                     | +3 PV                                             | Le soin était trop faible                              |
| Cri strident : un tour                       | Deux tours                                        | Il était rarement rentable                             |
| State prévu pour les écrans du jeu           | State pour les phases du Troll, machine à états simple pour les écrans | Le Troll change vraiment de comportement ; 5 écrans simples n'avaient pas besoin d'une classe chacun |
| Statistiques dans un fichier de configuration | Constantes dans le code                          | Plus simple à lire et à tester                         |
| Cartes faites avec Tiled                     | Une carte dessinée, nœuds en constantes           | Une seule carte dans le POC                            |
| Roue de commandes                            | Menu de boutons à côté du héros                   | Plus lisible et plus simple à utiliser à la souris     |
| Sprite de l'ennemi au-dessus de chaque nœud  | Retiré                                            | La carte était trop chargée                            |
| Animation de K.O., flash, tremblement, déplacement vers la cible | Projectiles et effets à la place, héros K.O. grisé | Priorité au gameplay, temps limité     |
| —                                            | Écran « VICTOIRE ! » après chaque combat          | Le retour direct à la carte était trop brutal          |

---

## 12. Évolutions prévues

* **Progression** : expérience et montée de niveau des héros après chaque combat.
* **Inventaire** : potions gagnées et achetées, au lieu d'une de chaque par combat.
* **Nouvelles cartes** : Plaine des Nachos et Marais de gelée verte, avec leurs ennemis.
* **HUD** : afficher le résultat de la pièce, les temps de recharge et les effets sur les ennemis.
* **Animations** : K.O., tremblement à l'impact.