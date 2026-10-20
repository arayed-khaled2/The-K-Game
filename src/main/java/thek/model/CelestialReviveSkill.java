package thek.model;

import java.util.List;

/** Réanimation céleste : ramène un allié mort avec tous ses PV. */
public class CelestialReviveSkill extends Skill {

    /** Crée la compétence. */
    public CelestialReviveSkill() {
        super("Réanimation céleste", 10, 3, true, TargetType.FALLEN_ALLY);
    }

    @Override
    protected void apply(Hero user, List<Combatant> targets) {
        Combatant ally = targets.get(0);
        ally.revive(ally.getMaxHp());
    }
}