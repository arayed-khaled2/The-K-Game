package thek.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import thek.battle.Action;
import thek.battle.Battle;
import thek.battle.Side;
import thek.level.MapNode;
import thek.level.WorldMap;
import thek.model.Chef;
import thek.model.Dragon;
import thek.model.Hero;
import thek.model.MadSorcerer;

/** La machine à états du jeu : chaque écran autorise certaines actions (pattern State). */
public class GameState {

    private final Random random;
    private List<Hero> heroes;
    private final WorldMap map;
    private Battle battle;
    private MapNode currentNode;
    private GameScreen screen;
    private final List<GameListener> listeners = new ArrayList<>();

    /**
     * Crée une partie sur le menu, avec une équipe neuve et une carte au départ.
     * @param random le générateur aléatoire, transmis aux combats
     */
    public GameState(Random random) {
        this.random = Objects.requireNonNull(random, "random");
        this.heroes = createTeam();
        this.map = new WorldMap();
        this.battle = null;
        this.currentNode = null;
        this.screen = GameScreen.MENU;
    }

    /** Crée une partie avec un générateur aléatoire quelconque. */
    public GameState() {
        this(new Random());
    }

    /**
     * Ajoute un objet à prévenir à chaque changement d'écran, par exemple la view.
     * @param listener l'objet à prévenir
     */
    public void addListener(GameListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /**
     * Lance une nouvelle partie : équipe neuve, carte remise à zéro, puis la carte.
     * @throws IllegalStateException si on n'est pas sur le menu ou une fin de partie
     */
    public void startNewGame() {
        requireScreen(GameScreen.MENU, GameScreen.VICTORY, GameScreen.GAME_OVER);
        heroes = createTeam();
        map.reset();
        battle = null;
        currentNode = null;
        changeScreen(GameScreen.MAP);
    }

    /**
     * Lance le combat d'un nœud de la carte.
     * @param nodeId le numéro du nœud, de 1 à 3
     * @throws IllegalArgumentException si le nœud n'existe pas
     * @throws IllegalStateException si on n'est pas sur la carte ou si le nœud est verrouillé
     */
    public void startBattle(int nodeId) {
        requireScreen(GameScreen.MAP);
        MapNode node = map.getNode(nodeId);
        if (!node.isAvailable()) {
            throw new IllegalStateException("Le nœud " + node.getName() + " n'est pas disponible");
        }
        currentNode = node;
        // De nouveaux ennemis à chaque combat, pour pouvoir réessayer
        battle = new Battle(heroes, currentNode.createEnemies(), random);
        changeScreen(GameScreen.BATTLE);
    }

    /**
     * Joue un tour du combat, puis change d'écran si le combat est fini.
     * @param heroActions les actions choisies par le joueur pour ses héros
     * @return le côté de la pièce tiré ce tour-ci
     * @throws IllegalStateException si on n'est pas en combat
     */
    public Side playTurn(List<Action> heroActions) {
        requireScreen(GameScreen.BATTLE);
        Side side = battle.playTurn(heroActions);
        if (battle.isVictory()) {
            map.complete(currentNode.getId());
            restoreTeam();
            if (map.isFinished()) {
                changeScreen(GameScreen.VICTORY);
            } else {
                changeScreen(GameScreen.MAP);
            }
        } else if (battle.isDefeat()) {
            changeScreen(GameScreen.GAME_OVER);
        }
        // On garde battle : la view peut encore afficher la dernière image du combat
        return side;
    }

    /**
     * Réessaie après une défaite : équipe soignée, la carte ne change pas.
     * @throws IllegalStateException si on n'est pas en game over
     */
    public void retry() {
        requireScreen(GameScreen.GAME_OVER);
        restoreTeam();
        battle = null;
        changeScreen(GameScreen.MAP);
    }

    /** Revient au menu, depuis n'importe quel écran. */
    public void backToMenu() {
        // Pas de requireScreen ici : tous les écrans sont autorisés
        changeScreen(GameScreen.MENU);
    }

    /** {@return l'écran en cours} */
    public GameScreen getScreen() {
        return screen;
    }

    /** {@return une copie non modifiable de l'équipe : Chef, Sorcier fou, Dragon} */
    public List<Hero> getHeroes() {
        return List.copyOf(heroes);
    }

    /** {@return la carte de la partie} */
    public WorldMap getMap() {
        return map;
    }

    /** {@return le combat en cours ou le dernier terminé, null si aucun combat n'est lancé} */
    public Battle getBattle() {
        return battle;
    }

    /** {@return le nœud du dernier combat lancé, null avant le premier combat} */
    public MapNode getCurrentNode() {
        return currentNode;
    }

    // Une équipe neuve avec les constructeurs du model
    private static List<Hero> createTeam() {
        List<Hero> team = new ArrayList<>();
        team.add(new Chef());
        team.add(new MadSorcerer());
        team.add(new Dragon());
        return team;
    }

    // Soin complet de chaque héros, K.O. compris
    private void restoreTeam() {
        for (Hero hero : heroes) {
            hero.restoreFully();
        }
    }

    // Change l'écran et prévient chaque listener
    private void changeScreen(GameScreen next) {
        screen = next;
        for (GameListener listener : listeners) {
            listener.onScreenChanged(next);
        }
    }

    // Lance une exception si l'écran en cours n'est pas dans la liste
    private void requireScreen(GameScreen... allowed) {
        for (GameScreen allowedScreen : allowed) {
            if (screen == allowedScreen) {
                return;
            }
        }
        throw new IllegalStateException("Action impossible sur l'écran " + screen);
    }
}