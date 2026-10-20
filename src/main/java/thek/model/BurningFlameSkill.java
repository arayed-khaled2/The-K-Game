package thek.model;

import java.util.List;

/** Flamme ardente : bouclier de 3 à toute l'équipe. */
public class BurningFlameSkill extends Skill {

    /** Crée la compétence. */
    public BurningFlameSkill() {
        super("Flamme ardente", 3, 0, true, TargetType.ALL_ALLIES);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        for (Combatant ally : targets) {
            ally.applyShield(3);
        }
    }
}