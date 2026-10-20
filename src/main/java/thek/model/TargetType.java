package thek.model;

/** Cible d'une compétence. */
public enum TargetType {
    /** Un allié vivant. */
    ALLY,
    /** Un allié K.O. */
    FALLEN_ALLY,
    /** Un ennemi vivant. */
    ENEMY,
    /** Toute l'équipe. */
    ALL_ALLIES,
    /** Tous les ennemis. */
    ALL_ENEMIES
}