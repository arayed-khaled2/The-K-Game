package thek.model;

import java.util.List;

/** Mégaphone : 15 dégâts à tous les ennemis, à partir du tour 3. */
public class MegaphoneSkill extends Skill {

    /** Crée la compétence. */
    public MegaphoneSkill() {
        super("Mégaphone", 10, 3, false, TargetType.ALL_ENEMIES);
    }

    @Override
    public boolean isReady(Hero user, int turn) {
        return turn >= 3 && super.isReady(user, turn);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        for (Combatant enemy : targets) {
            enemy.takeDamage(15);
        }
    }
}