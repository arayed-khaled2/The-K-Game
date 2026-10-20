package thek.model;

import java.util.List;

/** Sonicboom : 10 dégâts à un ennemi. */
public class SonicboomSkill extends Skill {

    /** Crée la compétence. */
    public SonicboomSkill() {
        super("Sonicboom", 5, 2, false, TargetType.ENEMY);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        targets.get(0).takeDamage(10);
    }
}