package thek.model;

import java.util.List;

/** Compétence d'un héros. Chaque compétence est une sous-classe qui définit {@link #apply}. */
public abstract class Skill {

    private final String name;
    private final int cost;
    private final int cooldown;
    private final boolean priority;
    private final TargetType targetType;
    private int turnsLeft;

    /**
     * Crée une compétence.
     * @param name nom
     * @param cost coût en PC
     * @param cooldown tours d'attente après usage
     * @param priority passe avant la pièce
     * @param targetType cible
     */
    protected Skill(String name, int cost, int cooldown, boolean priority, TargetType targetType) {
        this.name = name;
        this.cost = cost;
        this.cooldown = cooldown;
        this.priority = priority;
        this.targetType = targetType;
        this.turnsLeft = 0;
    }

    /**
     * Vérifie que la compétence peut être choisie.
     * @param user lanceur
     * @param turn tour en cours
     * @return true si le lanceur est vivant, a les PC et que la recharge est finie
     */
    public boolean isReady(Hero user, int turn) {
        return user.isAlive() && turnsLeft == 0 && user.canAfford(cost);
    }

    /**
     * Vérifie que la compétence peut être lancée sur ces cibles.
     * @param user lanceur
     * @param targets cibles
     * @param turn tour en cours
     * @return true si elle est prête et que les cibles sont valides
     */
    public boolean canUse(Hero user, List<Combatant> targets, int turn) {
        if (!isReady(user, turn) || targets.isEmpty()) {
            return false;
        }
        if (targetType == TargetType.ALLY || targetType == TargetType.ENEMY) {
            return targets.size() == 1 && targets.get(0).isAlive();
        }
        if (targetType == TargetType.FALLEN_ALLY) {
            return targets.size() == 1 && !targets.get(0).isAlive();
        }
        return true;
    }

    /**
     * Lance la compétence.
     * @param user lanceur
     * @param targets cibles
     * @param turn tour en cours
     * @throws IllegalStateException si elle ne peut pas être lancée
     */
    public void use(Hero user, List<Combatant> targets, int turn) {
        if (!canUse(user, targets, turn)) {
            throw new IllegalStateException(name + " ne peut pas être lancée");
        }
        user.spendPc(cost);
        apply(user, targets);
        // +1 : la fin du tour en cours compte déjà
        turnsLeft = cooldown + 1;
    }

    /**
     * Effet de la compétence.
     * @param user lanceur
     * @param targets cibles
     */
    protected abstract void apply(Hero user, List<Combatant> targets);

    /** Fin de tour : réduit la recharge. */
    public void endTurn() {
        if (turnsLeft > 0) {
            turnsLeft--;
        }
    }

    /** Remet la recharge à 0. */
    public void reset() {
        turnsLeft = 0;
    }

    /** {@return le nom} */
    public String getName() {
        return name;
    }

    /** {@return le coût en PC} */
    public int getCost() {
        return cost;
    }

    /** {@return la recharge} */
    public int getCooldown() {
        return cooldown;
    }

    /** {@return true si prioritaire} */
    public boolean isPriority() {
        return priority;
    }

    /** {@return la cible} */
    public TargetType getTargetType() {
        return targetType;
    }

    /** {@return les tours avant de pouvoir relancer} */
    public int getTurnsLeft() {
        return turnsLeft;
    }

    @Override
    public String toString() {
        return name + " (" + cost + " PC)";
    }
}