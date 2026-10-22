package thek.battle;

import java.util.Objects;

import thek.ai.EnemyMove;
import thek.ai.EnemyUnit;
import thek.ai.MoveType;
import thek.model.Combatant;
import thek.model.Enemy;
import thek.model.Hero;

/** L'action d'un ennemi : le coup choisi par son IA, prêt à être joué. */
public class EnemyAction implements Action {

    private final EnemyUnit unit;
    private final EnemyMove move;
    private final Hero target;

    /**
     * Crée l'action d'un ennemi.
     * @param unit l'ennemi et son comportement
     * @param move le coup choisi par l'IA
     * @param target le héros visé, ou null si le coup ne vise personne
     * @throws IllegalArgumentException si une attaque n'a pas de cible
     */
    public EnemyAction(EnemyUnit unit, EnemyMove move, Hero target) {
        this.unit = Objects.requireNonNull(unit, "unit");
        this.move = Objects.requireNonNull(move, "move");
        if (move.type() == MoveType.ATTACK && target == null) {
            throw new IllegalArgumentException("Une attaque doit avoir une cible");
        }
        this.target = target;
    }

    @Override
    public Combatant getActor() {
        return unit.enemy();
    }

    @Override
    public boolean isPriority() {
        return false;
    }

    @Override
    public boolean isCancelled() {
        // Une attaque sur un héros déjà mort est annulée
        return move.type() == MoveType.ATTACK && !target.isAlive();
    }

    @Override
    public void execute(Battle battle) {
        if (isCancelled()) {
            return;
        }
        Enemy enemy = unit.enemy();
        switch (move.type()) {
            case ATTACK -> target.takeDamage(enemy.modifyOutgoingDamage(move.value()));
            case HEAL_SELF -> enemy.heal(move.value());
            case SUMMON -> battle.summonFiglin();
        }
    }

    /** {@return le coup choisi par l'IA} */
    public EnemyMove getMove() {
        return move;
    }

    /** {@return le héros visé, ou null si le coup ne vise personne} */
    public Hero getTarget() {
        return target;
    }
}