package thek.ai;

import java.util.Random;
import java.util.Set;

/** Phase 2 du Troll : dégâts ×1,5, Invocation de Figlins, immunisé à la Prison. */
public class PhaseTwo implements TrollPhase {

    // Nombre maximum de Figlins sur le terrain en même temps
    private static final int MAX_FIGLINS = 2;

    // Dégâts de la phase 1 × 1,5, arrondis à l'inférieur
    private static final EnemyMove ATTACK_1 = EnemyMove.attack("Attaque 1", 7);
    private static final EnemyMove ATTACK_2 = EnemyMove.attack("Attaque 2", 10);
    private static final EnemyMove ATTACK_3 = EnemyMove.attack("Attaque 3", 22);
    private static final EnemyMove SUMMON = EnemyMove.summon("Invocation");

    private final EnemyWheel<EnemyMove> wheel = new EnemyWheel<>();
    private boolean hasSummoned;

    /** Crée la phase 2 avec sa roue 30 / 30 / 20 / 20. */
    public PhaseTwo() {
        wheel.add(ATTACK_1, 30);
        wheel.add(ATTACK_2, 30);
        wheel.add(ATTACK_3, 20);
        wheel.add(SUMMON, 20);
    }

    @Override
    public EnemyMove chooseMove(EnemyMove lastMove, int aliveFiglins, Random random) {
        EnemyMove move;
        boolean canSummon = aliveFiglins < MAX_FIGLINS;
        if (!hasSummoned && canSummon) {
            // Début de la phase 2 : il invoque forcément son premier Figlin
            move = SUMMON;
        } else {
            Set<EnemyMove> blocked = TrollPhase.blockedMoves(lastMove, ATTACK_2, ATTACK_3);
            // Plus d'Invocation tant que 2 Figlins sont en vie
            if (!canSummon) {
                blocked.add(SUMMON);
            }
            move = wheel.spin(random, blocked);
        }
        if (move.equals(SUMMON)) {
            hasSummoned = true;
        }
        return move;
    }

    @Override
    public boolean canBeImprisoned() {
        return false;
    }
}
