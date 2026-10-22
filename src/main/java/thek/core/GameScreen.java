package thek.core;

/** L'écran affiché par le jeu. */
public enum GameScreen {

    /** Le menu principal. */
    MENU,

    /** La carte, pour choisir le prochain combat. */
    MAP,

    /** Un combat en cours. */
    BATTLE,

    /** La fin de partie gagnée : le Troll est vaincu. */
    VICTORY,

    /** La fin de partie perdue : l'équipe est K.O. */
    GAME_OVER
}