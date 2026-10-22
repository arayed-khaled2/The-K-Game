package thek.model;

import java.util.List;

/** Cri strident : -3 aux dégâts des ennemis pendant deux tours. */
public class ShrillCrySkill extends Skill {

    /** Crée la compétence. */
    public ShrillCrySkill() {
        super("Cri strident", 3, 0, false, TargetType.ALL_ENEMIES);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        for (Combatant enemy : targets) {
            enemy.addEffect(new ShrillCry(3, 2));
        }
    }
}