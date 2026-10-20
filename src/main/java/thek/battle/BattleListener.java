package thek.battle;

/** Reçoit les nouvelles du combat, par exemple le HUD (pattern Observer). */
public interface BattleListener {

    /**
     * Appelée après chaque action réellement jouée.
     * @param action l'action qui vient d'être jouée
     */
    void onActionExecuted(Action action);

    /**
     * Appelée une fois, quand le combat se termine.
     * @param victory true si les héros ont gagné
     */
    void onBattleEnded(boolean victory);
}