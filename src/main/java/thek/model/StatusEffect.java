package thek.model;

import java.util.Objects;

/**
 * Effet temporaire porté par un combattant, qui dure un nombre de fins de tour.
 * Les sous-classes redéfinissent seulement ce qui les concerne (Template Method).
 */
public abstract class StatusEffect {

    private final String name;
    private int remainingTurns;

    /**
     * Crée un effet.
     *
     * @param name     nom affiché
     * @param duration nombre de fins de tour avant expiration, strictement positif
     */
    protected StatusEffect(String name, int duration) {
        this.name = Objects.requireNonNull(name, "name");
        if (duration <= 0) {
            throw new IllegalArgumentException("duration must be positive: " + duration);
        }
        this.remainingTurns = duration;
    }

    /**
     * Fin de tour : déclenche {@link #onTurnEnd(Combatant)} puis décompte un tour.
     *
     * @param holder combattant qui porte l'effet
     */
    public final void endTurn(Combatant holder) {
        onTurnEnd(holder);
        remainingTurns--;
    }

    /**
     * Action propre à l'effet en fin de tour. Ne fait rien par défaut.
     *
     * @param holder combattant qui porte l'effet
     */
    protected void onTurnEnd(Combatant holder) {
    }

    /**
     * Modifie les dégâts infligés par le porteur. Ne change rien par défaut.
     *
     * @param damage dégâts avant cet effet
     * @return dégâts après cet effet
     */
    public int modifyOutgoingDamage(int damage) {
        return damage;
    }

    /** {@return {@code true} si l'effet empêche son porteur d'agir} */
    public boolean preventsAction() {
        return false;
    }

    /** {@return {@code true} si l'effet n'a plus de tour restant} */
    public boolean isExpired() {
        return remainingTurns <= 0;
    }

    /** {@return le nombre de fins de tour restantes} */
    public int getRemainingTurns() {
        return remainingTurns;
    }

    /** {@return le nom affiché} */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + remainingTurns + " tour(s))";
    }
}