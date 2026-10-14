package thek.ai;

import java.util.List;
import java.util.Random;

import thek.model.Enemy;

/** Comportement du Figlin : une seule action, donc pas de roue. */
public class FiglinBehavior implements EnemyBehavior {

    private static final EnemyMove ATTACK = EnemyMove.attack("Attaque", 3);

    /** Crée le comportement d'un Figlin. */
    public FiglinBehavior() {
    }

    @Override
    public EnemyMove chooseMove(Enemy self, List<Enemy> allies, Random random) {
        return ATTACK;
    }
}