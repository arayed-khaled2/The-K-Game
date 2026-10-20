package thek.model;

/** Le Dragon, attaquant. */
public final class Dragon extends Hero {

    /** Crée le héros avec ses compétences. */
    public Dragon() {
        super("Dragon", 20, 20);
        addSkill(new SuperAttackSkill());
        addSkill(new ShrillCrySkill());
        addSkill(new SonicboomSkill());
        addSkill(new MegaphoneSkill());
    }
}