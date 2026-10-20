package thek.battle;

import thek.model.Combatant;

/** Une action choisie au début du tour et exécutée plus tard (pattern Command). */
public interface Action {

    /** {@return le combattant qui fait l'action} */
    Combatant getActor();

    /** {@return true si l'action passe avant le lancer de pièce} */
    boolean isPriority();

    /**
     * Exécute l'action.
     * @param battle le combat en cours
     */
    void execute(Battle battle);
}