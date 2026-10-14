package thek.ai;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import thek.model.Enemy;

/** Comportement du Mramen : trois attaques à 50 %, 25 % et 25 %. */
public class MramenBehavior implements EnemyBehavior {

    private static final EnemyMove ATTACK_1 = EnemyMove.attack("Attaque 1", 3);
    private static final EnemyMove ATTACK_2 = EnemyMove.attack("Attaque 2", 5);
    private static final EnemyMove ATTACK_3 = EnemyMove.attack("Attaque 3", 10);

    private final EnemyWheel<EnemyMove> wheel = new EnemyWheel<>();
    private EnemyMove lastMove;

    /** Crée le comportement d'un Mramen avec sa roue. */
    public MramenBehavior() {
        wheel.add(ATTACK_1, 50);
        wheel.add(ATTACK_2, 25);
        wheel.add(ATTACK_3, 25);
    }

    @Override
    public EnemyMove chooseMove(Enemy self, List<Enemy> allies, Random random) {
        Set<EnemyMove> blocked = new HashSet<>();
        // Les attaques de 5 et 10 dégâts sont bloquées pendant le tour qui suit leur utilisation
        if (ATTACK_2.equals(lastMove) || ATTACK_3.equals(lastMove)) {
            blocked.add(lastMove);
        }
        EnemyMove move = wheel.spin(random, blocked);
        lastMove = move;
        return move;
    }
}