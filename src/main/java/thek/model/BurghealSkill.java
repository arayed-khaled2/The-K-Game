package thek.model;

import java.util.List;

/** Burgheal : +15 PV à un allié. */
public class BurghealSkill extends Skill {

    /** Crée la compétence. */
    public BurghealSkill() {
        super("Burgheal", 7, 1, false, TargetType.ALLY);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        targets.get(0).heal(15);
    }
}