package thek.ai;

import java.util.List;
import java.util.Random;

import thek.model.Enemy;

/** Comportement du Troll de Voralf : sa phase en cours choisit le coup (pattern State). */
public class TrollBehavior implements EnemyBehavior {

    private TrollPhase phase = new PhaseOne();
    // Gardé ici pour que le blocage de l'Attaque 3 survive au passage en phase 2
    private EnemyMove lastMove;

    /** Crée le comportement du Troll, qui commence en phase 1. */
    public TrollBehavior() {
    }

    /**
     * Donne la phase du Troll, et le fait passer en phase 2 à la moitié de ses PV ou moins.
     * @param self le Troll
     * @return la phase en cours
     */
    public TrollPhase getPhase(Enemy self) {
        boolean halfHpOrLess = self.getHp() <= self.getMaxHp() / 2;
        // Une seule fois : on ne revient jamais en phase 1
        if (halfHpOrLess && phase instanceof PhaseOne) {
            phase = new PhaseTwo();
        }
        return phase;
    }

    @Override
    public EnemyMove chooseMove(Enemy self, List<Enemy> allies, Random random) {
        TrollPhase current = getPhase(self);
        int aliveFiglins = countAlive(allies);
        EnemyMove move = current.chooseMove(lastMove, aliveFiglins, random);
        lastMove = move;
        return move;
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
