package thek.ai;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** Une phase du Troll de Voralf (pattern State) : chaque phase choisit ses coups à sa façon. */
public interface TrollPhase {

    /**
     * Choisit le coup du Troll pendant cette phase.
     * @param lastMove le coup joué au tour d'avant, ou null au premier tour
     * @param aliveFiglins le nombre de Figlins encore en vie
     * @param random le générateur aléatoire
     * @return le coup choisi
     */
    EnemyMove chooseMove(EnemyMove lastMove, int aliveFiglins, Random random);

    /**
     * Indique si la Prison de flammes peut enfermer le Troll pendant cette phase.
     * @return true si la Prison fonctionne
     */
    boolean canBeImprisoned();

    /**
     * Bloque l'Attaque 2 ou 3 si elle a été jouée au tour d'avant.
     * On compare les noms pour garder le blocage quand le Troll change de phase.
     * @param lastMove le coup du tour d'avant, ou null au premier tour
     * @param attack2 l'Attaque 2 de la phase en cours
     * @param attack3 l'Attaque 3 de la phase en cours
     * @return les coups interdits pour ce tour
     */
    static Set<EnemyMove> blockedMoves(EnemyMove lastMove, EnemyMove attack2, EnemyMove attack3) {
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
}
