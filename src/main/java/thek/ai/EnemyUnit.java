package thek.ai;

import java.util.Objects;

import thek.model.Enemy;

/**
 * Un ennemi prêt pour le combat : son corps (PV, effets) et son cerveau (comportement).
 * @param enemy l'ennemi, avec ses PV et ses effets
 * @param behavior sa façon de choisir ses coups
 */
public record EnemyUnit(Enemy enemy, EnemyBehavior behavior) {

    /** Vérifie que l'ennemi et son comportement sont bien présents. */
    public EnemyUnit {
        Objects.requireNonNull(enemy, "enemy");
        Objects.requireNonNull(behavior, "behavior");
    }
}