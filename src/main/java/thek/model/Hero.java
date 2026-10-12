package thek.model;

/**
 * Héros jouable : ajoute les PC (points de compétence).
 * Les PC ne se rechargent pas en combat, seulement par potion ou après le combat.
 */
public abstract class Hero extends Combatant {

    private final int maxPc;
    private int pc;

    /**
     * Crée un héros avec tous ses PV et PC.
     *
     * @param name  nom affiché
     * @param maxHp PV maximum, strictement positifs
     * @param maxPc PC maximum, strictement positifs
     */
    protected Hero(String name, int maxHp, int maxPc) {
        super(name, maxHp);
        if (maxPc <= 0) {
            throw new IllegalArgumentException("maxPc must be positive: " + maxPc);
        }
        this.maxPc = maxPc;
        this.pc = maxPc;
    }

    /**
     * Indique si le héros a assez de PC pour un coût donné.
     *
     * @param cost coût en PC, positif ou nul
     * @return {@code true} si les PC actuels couvrent le coût
     */
    public boolean canAfford(int cost) {
        requireNonNegative(cost, "cost");
        return pc >= cost;
    }

    /**
     * Dépense des PC. L'appelant vérifie {@link #canAfford(int)} avant.
     *
     * @param cost coût en PC, positif ou nul
     * @throws IllegalStateException si les PC sont insuffisants
     */
    public void spendPc(int cost) {
        if (!canAfford(cost)) {
            throw new IllegalStateException(getName() + " lacks PC: " + pc + " < " + cost);
        }
        pc -= cost;
    }

    /**
     * Rend des PC sans dépasser le maximum. Sans effet sur un K.O.
     *
     * @param amount PC à rendre, positifs ou nuls
     * @return les PC réellement rendus
     */
    public int restorePc(int amount) {
        requireNonNegative(amount, "amount");
        if (!isAlive()) {
            return 0;
        }
        int gained = Math.min(amount, maxPc - pc);
        pc += gained;
        return gained;
    }

    /** Remet PV, PC et bouclier à neuf (après chaque combat). */
    @Override
    public void restoreFully() {
        super.restoreFully();
        pc = maxPc;
    }

    /** {@return les PC actuels} */
    public int getPc() {
        return pc;
    }

    /** {@return les PC maximum} */
    public int getMaxPc() {
        return maxPc;
    }

    @Override
    public String toString() {
        return getName() + " (" + getHp() + "/" + getMaxHp() + " PV, "
                + pc + "/" + maxPc + " PC, bouclier " + getShield() + ")";
    }
}