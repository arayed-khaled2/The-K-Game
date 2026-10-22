package thek.level;

import java.util.List;
import java.util.Objects;

import thek.ai.EnemyFactory;
import thek.ai.EnemyUnit;

/** Un nœud de combat sur la carte. */
public class MapNode {

    private final int id;
    private final String name;
    private final boolean boss;
    private NodeState state;

    /**
     * Crée un nœud verrouillé.
     * @param id le numéro du nœud, à partir de 1
     * @param name le nom affiché du nœud
     * @param boss true si c'est le combat de boss
     * @throws IllegalArgumentException si le numéro est inférieur à 1
     */
    public MapNode(int id, String name, boolean boss) {
        if (id < 1) {
            throw new IllegalArgumentException("Numéro de nœud invalide : " + id);
        }
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.boss = boss;
        this.state = NodeState.LOCKED;
    }

    /** {@return le numéro du nœud} */
    public int getId() {
        return id;
    }

    /** {@return le nom affiché du nœud} */
    public String getName() {
        return name;
    }

    /** {@return true si c'est le combat de boss} */
    public boolean isBoss() {
        return boss;
    }

    /** {@return l'état actuel du nœud} */
    public NodeState getState() {
        return state;
    }

    /** {@return true si on peut jouer ce nœud} */
    public boolean isAvailable() {
        return state == NodeState.AVAILABLE;
    }

    /** {@return true si le combat de ce nœud a été gagné} */
    public boolean isCompleted() {
        return state == NodeState.COMPLETED;
    }

    /**
     * Crée les ennemis du nœud.
     * @return de nouveaux ennemis à chaque appel, pour pouvoir réessayer après une défaite
     */
    public List<EnemyUnit> createEnemies() {
        return EnemyFactory.createEncounter(id);
    }

    // Remet le nœud à LOCKED, pour une nouvelle partie
    void lock() {
        state = NodeState.LOCKED;
    }

    // Débloque le nœud seulement s'il est verrouillé
    void unlock() {
        if (state == NodeState.LOCKED) {
            state = NodeState.AVAILABLE;
        }
    }

    // Termine le nœud après une victoire
    void complete() {
        if (state != NodeState.AVAILABLE) {
            throw new IllegalStateException("Le nœud " + name + " n'est pas disponible");
        }
        state = NodeState.COMPLETED;
    }
}
