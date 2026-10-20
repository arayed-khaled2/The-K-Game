package thek.model;

import java.util.List;

/** Prison de flammes : l'ennemi ne joue pas pendant un tour. */
public class FlamePrisonSkill extends Skill {

    /** Crée la compétence. */
    public FlamePrisonSkill() {
        super("Prison de flammes", 10, 0, true, TargetType.ENEMY);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        targets.get(0).addEffect(new FlamePrison(1));
    }
}