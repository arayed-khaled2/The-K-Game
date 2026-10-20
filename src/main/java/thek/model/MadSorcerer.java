package thek.model;

/** Le Sorcier fou, tank. */
public final class MadSorcerer extends Hero {

    /** Crée le héros avec ses compétences. */
    public MadSorcerer() {
        super("Sorcier fou", 20, 20);
        addSkill(new BurningFlameSkill());
        addSkill(new FlameWallSkill());
        addSkill(new FlamePrisonSkill());
    }
}