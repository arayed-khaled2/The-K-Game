package thek.model;

/** Cascade de sauce : soigne le porteur à chaque fin de tour. */
public final class SauceCascade extends StatusEffect {

    private final int healPerTurn;

    /**
     * Crée l'effet.
     * @param healPerTurn PV rendus à chaque fin de tour, positifs ou nuls
     * @param duration nombre de fins de tour, strictement positif
     */
    public SauceCascade(int healPerTurn, int duration) {
        super("Cascade de sauce", duration);
        if (healPerTurn < 0) {
            throw new IllegalArgumentException("Soin négatif : " + healPerTurn);
        }
        this.healPerTurn = healPerTurn;
    }

    @Override
    protected void onTurnEnd(Combatant holder) {
        holder.heal(healPerTurn);
    }
}