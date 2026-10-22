package thek.core;

/** Reçoit les changements d'écran du jeu, par exemple la view (pattern Observer). */
public interface GameListener {

    /**
     * Appelée à chaque changement d'écran.
     * @param screen le nouvel écran
     */
    void onScreenChanged(GameScreen screen);
}