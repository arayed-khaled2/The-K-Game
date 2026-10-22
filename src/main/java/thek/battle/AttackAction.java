package thek.battle;

import java.util.Objects;

import thek.model.Combatant;
import thek.model.Hero;

/** Une attaque simple qui inflige des dégâts à une cible. */
public class AttackAction implements Action {

    /** Dégâts de l'attaque normale d'un héros, gratuite. */
    public static final int BASIC_DAMAGE = 3;

    private final Combatant attacker;
    private final Combatant target;
    private final int damage;

    /**
     * Crée une attaque.
     * @param attacker le combattant qui attaque
     * @param target le combattant visé
     * @param damage les dégâts avant les effets, positifs ou nuls
     */
    public AttackAction(Combatant attacker, Combatant target, int damage) {
        this.attacker = Objects.requireNonNull(attacker, "attacker");
        this.target = Objects.requireNonNull(target, "target");
        if (damage < 0) {
            throw new IllegalArgumentException("Dégâts négatifs : " + damage);
        }
        this.damage = damage;
    }

    /**
     * Crée l'attaque normale d'un héros (3 dégâts).
     * @param hero le héros qui attaque
     * @param target le combattant visé
     * @return l'attaque créée
     */
    public static AttackAction basic(Hero hero, Combatant target) {
        return new AttackAction(hero, target, BASIC_DAMAGE);
    }

    @Override
    public Combatant getActor() {
        return attacker;
    }

    @Override
    public boolean isPriority() {
        return false;
    }

    @Override
    public boolean isCancelled() {
        // Une attaque sur une cible déjà morte est annulée
        return !target.isAlive();
    }

    @Override
    public void execute(Battle battle) {
        if (isCancelled()) {
            return;
        }
        // Les effets de l'attaquant (Cri strident) modifient les dégâts
        int finalDamage = attacker.modifyOutgoingDamage(damage);
        target.takeDamage(finalDamage);
    }

    /** {@return le combattant visé} */
    public Combatant getTarget() {
        return target;
    }

    /** {@return les dégâts avant les effets} */
    public int getDamage() {
        return damage;
    }
}