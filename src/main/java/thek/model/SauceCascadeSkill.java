package thek.model;

import java.util.List;

/** Cascade de sauce : +2 PV à l'équipe en fin de tour pendant 2 tours. */
public class SauceCascadeSkill extends Skill {

    /** Crée la compétence. */
    public SauceCascadeSkill() {
        super("Cascade de sauce", 3, 0, false, TargetType.ALL_ALLIES);
    }

    @Override
    public boolean canUse(Hero user, List<Combatant> targets, int turn) {
        for (Combatant ally : targets) {
            if (ally.hasEffect(SauceCascade.class)) {
                return false;
            }
        }
        return super.canUse(user, targets, turn);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        for (Combatant ally : targets) {
            ally.addEffect(new SauceCascade(2, 2));
        }
    }
}