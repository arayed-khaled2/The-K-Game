package thek.model;

import java.util.List;

/** Super attaque : 5 dégâts à un ennemi. */
public class SuperAttackSkill extends Skill {

    /** Crée la compétence. */
    public SuperAttackSkill() {
        super("Super attaque", 0, 1, false, TargetType.ENEMY);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        targets.get(0).takeDamage(5);
    }
}