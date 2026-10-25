package thek.ai;

import java.util.Random;

/** Phase 1 du Troll : plus de la moitié de ses PV, trois attaques, sensible à la Prison. */
public class PhaseOne implements TrollPhase {

    private static final EnemyMove ATTACK_1 = EnemyMove.attack("Attaque 1", 5);
    private static final EnemyMove ATTACK_2 = EnemyMove.attack("Attaque 2", 7);
    private static final EnemyMove ATTACK_3 = EnemyMove.attack("Attaque 3", 15);

    private final EnemyWheel<EnemyMove> wheel = new EnemyWheel<>();

    /** Crée la phase 1 avec sa roue 50 / 25 / 25. */
    public PhaseOne() {
        wheel.add(ATTACK_1, 50);
        wheel.add(ATTACK_2, 25);
        wheel.add(ATTACK_3, 25);
    }

    @Override
    public EnemyMove chooseMove(EnemyMove lastMove, int aliveFiglins, Random random) {
        // En phase 1, le nombre de Figlins ne change rien
        return wheel.spin(random, TrollPhase.blockedMoves(lastMove, ATTACK_2, ATTACK_3));
    }

    @Override
    public boolean canBeImprisoned() {
        return true;
    }
}
