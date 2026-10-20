package thek.battle;

/** Les potions du joueur, utilisables une seule fois chacune par combat. */
public enum Potion {

    /** Remet les PV d'un héros vivant au maximum. */
    HEAL("Potion de soin"),

    /** Remet les PC d'un héros vivant au maximum. */
    PC("Potion de PC");

    private final String displayName;

    Potion(String displayName) {
        this.displayName = displayName;
    }

    /** {@return le nom affiché} */
    public String getDisplayName() {
        return displayName;
    }
}