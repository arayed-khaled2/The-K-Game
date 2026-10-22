package thek.battle;

import java.util.Objects;

import thek.model.Combatant;
import thek.model.Hero;

/** Un héros utilise une potion sur un héros vivant : cela compte comme son action du tour. */
public class ItemAction implements Action {

    private final Hero user;
    private final Hero target;
    private final Potion potion;

    /**
     * Crée l'utilisation d'une potion.
     * @param user le héros qui utilise la potion
     * @param target le héros qui la reçoit, lui-même compris
     * @param potion la potion utilisée
     * @throws IllegalArgumentException si la cible est K.O.
     */
    public ItemAction(Hero user, Hero target, Potion potion) {
        this.user = Objects.requireNonNull(user, "user");
        this.target = Objects.requireNonNull(target, "target");
        this.potion = Objects.requireNonNull(potion, "potion");
        if (!target.isAlive()) {
            throw new IllegalArgumentException("Une potion ne peut pas viser un héros K.O. : "
                    + target.getName());
        }
    }

    @Override
    public Combatant getActor() {
        return user;
    }

    @Override
    public boolean isPriority() {
        return false;
    }

    @Override
    public void execute(Battle battle) {
        // Si la cible est morte entre-temps, l'action est annulée et la potion est gardée
        if (!target.isAlive()) {
            return;
        }
        // Chaque potion ne sert qu'une fois par combat
        if (!battle.isPotionAvailable(potion)) {
            return;
        }
        battle.usePotion(potion);
        switch (potion) {
            case HEAL -> target.heal(target.getMaxHp());
            case PC -> target.restorePc(target.getMaxPc());
        }
    }

    /** {@return le héros qui reçoit la potion} */
    public Hero getTarget() {
        return target;
    }

    /** {@return la potion utilisée} */
    public Potion getPotion() {
        return potion;
    }
}