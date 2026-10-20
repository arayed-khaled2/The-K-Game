package thek.model;

import java.util.List;

/** Mur de flammes : bouclier de 10 à un allié. */
public class FlameWallSkill extends Skill {

    /** Crée la compétence. */
    public FlameWallSkill() {
        super("Mur de flammes", 7, 0, true, TargetType.ALLY);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        targets.get(0).applyShield(10);
    }
}