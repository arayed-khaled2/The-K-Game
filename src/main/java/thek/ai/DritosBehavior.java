package thek.ai;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import thek.model.Enemy;

/** Comportement du Dritos : Soin, Attaque ou Laser, chacun à 1 chance sur 3. */
public class DritosBehavior implements EnemyBehavior {

    private static final EnemyMove HEAL = EnemyMove.healSelf("Soin", 3);
    private static final EnemyMove ATTACK = EnemyMove.attack("Attaque", 3);
    private static final EnemyMove LASER = EnemyMove.attack("Laser", 5);

    private final EnemyWheel<EnemyMove> wheel = new EnemyWheel<>();
    private EnemyMove lastMove;

    /** Crée le comportement d'un Dritos avec sa roue. */
    public DritosBehavior() {
        wheel.add(HEAL, 1);
        wheel.add(ATTACK, 1);
        wheel.add(LASER, 1);
    }

    @Override
    public EnemyMove chooseMove(Enemy self, List<Enemy> allies, Random random) {
        Set<EnemyMove> blocked = new HashSet<>();
        // Se soigner avec tous ses PV ne sert à rien
        if (self.isFullHealth()) {
            blocked.add(HEAL);
        }
        // Le Laser est bloqué pendant le tour qui suit son utilisation
        if (LASER.equals(lastMove)) {
            blocked.add(LASER);
        }
        EnemyMove move = wheel.spin(random, blocked);
        lastMove = move;
        return move;
    }
}