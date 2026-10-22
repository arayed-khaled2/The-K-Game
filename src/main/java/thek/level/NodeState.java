package thek.level;

/** L'état d'un nœud de la carte. */
public enum NodeState {

    /** Verrouillé, pas encore accessible. */
    LOCKED,

    /** Disponible, on peut le jouer. */
    AVAILABLE,

    /** Terminé, combat gagné. */
    COMPLETED
}
