package thek.model;

/** Cri strident : réduit les dégâts infligés par le porteur. */
public final class ShrillCry extends StatusEffect {

    private final int reduction;

    /**
     * Crée l'effet.
     * @param reduction dégâts retirés à chaque attaque, positifs ou nuls
     * @param duration nombre de fins de tour, strictement positif
     */
    public ShrillCry(int reduction, int duration) {
        super("Cri strident", duration);
        if (reduction < 0) {
            throw new IllegalArgumentException("Réduction négative : " + reduction);
        }
        this.reduction = reduction;
    }

    @Override
    public int modifyOutgoingDamage(int damage) {
        // Les dégâts ne descendent jamais sous 0
        return Math.max(0, damage - reduction);
    }
}