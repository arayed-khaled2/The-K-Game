package thek.model;

/** Le Chef, soigneur. */
public final class Chef extends Hero {

    /** Crée le héros avec ses compétences. */
    public Chef() {
        super("Chef", 20, 20);
        addSkill(new SauceCascadeSkill());
        addSkill(new BurghealSkill());
        addSkill(new CelestialReviveSkill());
    }
}