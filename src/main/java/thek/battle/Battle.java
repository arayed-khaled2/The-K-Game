package thek.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import thek.ai.EnemyFactory;
import thek.ai.EnemyMove;
import thek.ai.EnemyUnit;
import thek.ai.MoveType;
import thek.ai.TrollBehavior;
import thek.ai.TrollPhase;
import thek.model.Enemy;
import thek.model.Hero;

/** Un combat entre les héros et les ennemis d'un nœud de la carte. */
public class Battle {

    private final List<Hero> heroes;
    private final List<EnemyUnit> enemies;
    private final Random random;
    private final List<BattleListener> listeners = new ArrayList<>();
    private final List<Potion> usedPotions = new ArrayList<>();
    private int turn = 1;

    /**
     * Prépare un combat.
     * @param heroes les héros de l'équipe
     * @param enemies les ennemis du nœud
     * @param random le générateur aléatoire (pièce et IA)
     * @throws IllegalArgumentException si un des deux camps est vide
     */
    public Battle(List<Hero> heroes, List<EnemyUnit> enemies, Random random) {
        Objects.requireNonNull(heroes, "heroes");
        Objects.requireNonNull(enemies, "enemies");
        if (heroes.isEmpty() || enemies.isEmpty()) {
            throw new IllegalArgumentException("Il faut au moins un héros et un ennemi");
        }
        this.heroes = new ArrayList<>(heroes);
        this.enemies = new ArrayList<>(enemies);
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Ajoute un objet à prévenir pendant le combat, par exemple le HUD.
     * @param listener l'objet à prévenir
     */
    public void addListener(BattleListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /**
     * Joue un tour complet : priorités, pièce, actions, puis fin de tour.
     * @param heroActions les actions choisies par le joueur pour ses héros
     * @return le côté de la pièce tiré ce tour-ci
     * @throws IllegalStateException si le combat est déjà terminé
     */
    public Side playTurn(List<Action> heroActions) {
        Objects.requireNonNull(heroActions, "heroActions");
        if (isOver()) {
            throw new IllegalStateException("Le combat est déjà terminé");
        }

        // 1. Les ennemis choisissent leur coup en même temps que le joueur
        List<Action> enemyActions = chooseEnemyActions();

        // 2. Les actions prioritaires passent avant la pièce
        runActions(heroActions, true);
        runActions(enemyActions, true);

        // 3. La pièce décide qui joue en premier
        Side side = flipCoin();
        if (side == Side.RED) {
            runActions(enemyActions, false);
            runActions(heroActions, false);
        } else {
            runActions(heroActions, false);
            runActions(enemyActions, false);
        }

        // 4. Fin de tour : effets, boucliers
        endTurn();

        if (isOver()) {
            for (BattleListener listener : listeners) {
                listener.onBattleEnded(isVictory());
            }
        }
        return side;
    }

    /** Ajoute un Figlin invoqué par le Troll. */
    public void summonFiglin() {
        enemies.add(EnemyFactory.createFiglin());
    }

    /**
     * Indique si un ennemi peut être enfermé par la Prison de flammes.
     * @param enemy l'ennemi visé
     * @return false pour le Troll en phase 2, true sinon
     */
    public boolean canBeImprisoned(Enemy enemy) {
        for (EnemyUnit unit : enemies) {
            if (unit.enemy() == enemy && unit.behavior() instanceof TrollBehavior troll) {
                return troll.getPhase(enemy) == TrollPhase.PHASE_1;
            }
        }
        return true;
    }

    /**
     * Indique si une potion peut encore être utilisée pendant ce combat.
     * @param potion la potion voulue
     * @return true si elle n'a pas encore servi
     */
    public boolean isPotionAvailable(Potion potion) {
        return !usedPotions.contains(potion);
    }

    /**
     * Marque une potion comme utilisée jusqu'à la fin du combat.
     * @param potion la potion utilisée
     * @throws IllegalStateException si elle a déjà servi pendant ce combat
     */
    public void usePotion(Potion potion) {
        Objects.requireNonNull(potion, "potion");
        if (!isPotionAvailable(potion)) {
            throw new IllegalStateException("Potion déjà utilisée : " + potion.getDisplayName());
        }
        usedPotions.add(potion);
    }

    /** {@return true si tous les ennemis sont K.O.} */
    public boolean isVictory() {
        for (EnemyUnit unit : enemies) {
            if (unit.enemy().isAlive()) {
                return false;
            }
        }
        return true;
    }

    /** {@return true si tous les héros sont K.O.} */
    public boolean isDefeat() {
        for (Hero hero : heroes) {
            if (hero.isAlive()) {
                return false;
            }
        }
        return true;
    }

    /** {@return true si un des deux camps est entièrement K.O.} */
    public boolean isOver() {
        return isVictory() || isDefeat();
    }

    /** {@return le numéro du tour en cours, en commençant à 1} */
    public int getTurn() {
        return turn;
    }

    /** {@return une copie de la liste des héros} */
    public List<Hero> getHeroes() {
        return List.copyOf(heroes);
    }

    /** {@return une copie de la liste des ennemis, Figlins compris} */
    public List<EnemyUnit> getEnemies() {
        return List.copyOf(enemies);
    }

    // Chaque ennemi vivant demande son coup à son IA
    private List<Action> chooseEnemyActions() {
        List<Action> actions = new ArrayList<>();
        for (EnemyUnit unit : enemies) {
            if (!unit.enemy().isAlive()) {
                continue;
            }
            EnemyMove move = unit.behavior().chooseMove(unit.enemy(), aliveAlliesOf(unit), random);
            Hero target = null;
            if (move.type() == MoveType.ATTACK) {
                target = unit.behavior().chooseTarget(heroes, random);
            }
            actions.add(new EnemyAction(unit, move, target));
        }
        return actions;
    }

    // Les autres ennemis encore en vie (le Troll s'en sert pour compter ses Figlins)
    private List<Enemy> aliveAlliesOf(EnemyUnit unit) {
        List<Enemy> allies = new ArrayList<>();
        for (EnemyUnit other : enemies) {
            if (other != unit && other.enemy().isAlive()) {
                allies.add(other.enemy());
            }
        }
        return allies;
    }

    // Joue les actions prioritaires, ou les autres, dans l'ordre de la liste
    private void runActions(List<Action> actions, boolean priority) {
        for (Action action : actions) {
            if (action.isPriority() != priority) {
                continue;
            }
            // Un combattant K.O. ou en prison ne joue pas son action
            if (!action.getActor().canAct()) {
                continue;
            }
            // Une action dont la cible est morte est annulée, et personne n'est prévenu
            if (action.isCancelled()) {
                continue;
            }
            action.execute(this);
            for (BattleListener listener : listeners) {
                listener.onActionExecuted(action);
            }
        }
    }

    // Pile ou face : moins de 0,5 donne Rouge, sinon Bleu
    private Side flipCoin() {
        if (random.nextDouble() < 0.5) {
            return Side.RED;
        }
        return Side.BLUE;
    }

    // Fin de tour pour tout le monde : effets puis boucliers
    private void endTurn() {
        for (Hero hero : heroes) {
            hero.endTurn();
        }
        for (EnemyUnit unit : enemies) {
            unit.enemy().endTurn();
        }
        turn++;
    }
}