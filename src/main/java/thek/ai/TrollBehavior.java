package thek.ai;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import thek.model.Enemy;

/** Comportement du Troll de Voralf : une roue par phase, avec Invocation en phase 2. */
public class TrollBehavior implements EnemyBehavior {

    // Nombre maximum de Figlins sur le terrain en même temps
    private static final int MAX_FIGLINS = 2;

    private static final EnemyMove ATTACK_1 = EnemyMove.attack("Attaque 1", 5);
    private static final EnemyMove ATTACK_2 = EnemyMove.attack("Attaque 2", 7);
    private static final EnemyMove ATTACK_3 = EnemyMove.attack("Attaque 3", 15);

    // Phase 2 : dégâts de la phase 1 × 1,5, arrondis à l'inférieur
    private static final EnemyMove ENRAGED_ATTACK_1 = EnemyMove.attack("Attaque 1", 7);
    private static final EnemyMove ENRAGED_ATTACK_2 = EnemyMove.attack("Attaque 2", 10);
    private static final EnemyMove ENRAGED_ATTACK_3 = EnemyMove.attack("Attaque 3", 22);
    private static final EnemyMove SUMMON = EnemyMove.summon("Invocation");

    private final EnemyWheel<EnemyMove> phaseOneWheel = new EnemyWheel<>();
    private final EnemyWheel<EnemyMove> phaseTwoWheel = new EnemyWheel<>();
    private EnemyMove lastMove;
    private boolean hasSummoned;

    /** Crée le comportement du Troll avec ses deux roues. */
    public TrollBehavior() {
        phaseOneWheel.add(ATTACK_1, 50);
        phaseOneWheel.add(ATTACK_2, 25);
        phaseOneWheel.add(ATTACK_3, 25);

        phaseTwoWheel.add(ENRAGED_ATTACK_1, 30);
        phaseTwoWheel.add(ENRAGED_ATTACK_2, 30);
        phaseTwoWheel.add(ENRAGED_ATTACK_3, 20);
        phaseTwoWheel.add(SUMMON, 20);
    }

    /**
     * Donne la phase du Troll selon ses PV.
     * @param self le Troll
     * @return PHASE_2 s'il a la moitié de ses PV ou moins, sinon PHASE_1
     */
    public TrollPhase getPhase(Enemy self) {
        if (self.getHp() <= self.getMaxHp() / 2) {
            return TrollPhase.PHASE_2;
        }
        return TrollPhase.PHASE_1;
    }

    @Override
    public EnemyMove chooseMove(Enemy self, List<Enemy> allies, Random random) {
        EnemyMove move;
        boolean canSummon = countAlive(allies) < MAX_FIGLINS;
        if (getPhase(self) == TrollPhase.PHASE_1) {
            move = phaseOneWheel.spin(random, blockedMoves(ATTACK_2, ATTACK_3));
        } else if (!hasSummoned && canSummon) {
            // Début de la phase 2 : il invoque forcément son premier Figlin
            move = SUMMON;
        } else {
            Set<EnemyMove> blocked = blockedMoves(ENRAGED_ATTACK_2, ENRAGED_ATTACK_3);
            // Plus d'Invocation tant que 2 Figlins sont en vie
            if (!canSummon) {
                blocked.add(SUMMON);
            }
            move = phaseTwoWheel.spin(random, blocked);
        }
        if (move.equals(SUMMON)) {
            hasSummoned = true;
        }
        lastMove = move;
        return move;
    }

    // Bloque l'attaque 2 ou 3 du tour d'avant (par nom, pour passer d'une phase à l'autre)
    private Set<EnemyMove> blockedMoves(EnemyMove attack2, EnemyMove attack3) {
        Set<EnemyMove> blocked = new HashSet<>();
        if (lastMove == null) {
            return blocked;
        }
        if (lastMove.name().equals(attack2.name())) {
            blocked.add(attack2);
        }
        if (lastMove.name().equals(attack3.name())) {
            blocked.add(attack3);
        }
        return blocked;
    }

    // Compte les alliés encore en vie (au combat du boss, ce sont ses Figlins)
    private int countAlive(List<Enemy> allies) {
        int count = 0;
        for (Enemy ally : allies) {
            if (ally.isAlive()) {
                count++;
            }
        }
        return count;
    }
}