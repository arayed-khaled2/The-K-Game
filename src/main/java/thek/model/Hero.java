package thek.model;

import java.util.ArrayList;
import java.util.List;

/** Héros jouable : ajoute les PC et les compétences. */
public abstract class Hero extends Combatant {

    private final int maxPc;
    private int pc;
    private final List<Skill> skills = new ArrayList<>();

    /**
     * Crée un héros avec tous ses PV et PC.
     * @param name nom
     * @param maxHp PV maximum
     * @param maxPc PC maximum
     */
    protected Hero(String name, int maxHp, int maxPc) {
        super(name, maxHp);
        if (maxPc <= 0) {
            throw new IllegalArgumentException("Les PC maximum doivent être positifs : " + maxPc);
        }
        this.maxPc = maxPc;
        this.pc = maxPc;
    }

    /**
     * Ajoute une compétence.
     * @param skill compétence
     */
    protected final void addSkill(Skill skill) {
        skills.add(skill);
    }

    /** {@return les compétences, en lecture seule} */
    public List<Skill> getSkills() {
        return List.copyOf(skills);
    }

    /**
     * Cherche une compétence par son nom.
     * @param name nom
     * @return la compétence
     * @throws IllegalArgumentException si elle n'existe pas
     */
    public Skill getSkill(String name) {
        for (Skill skill : skills) {
            if (skill.getName().equals(name)) {
                return skill;
            }
        }
        throw new IllegalArgumentException(getName() + " n'a pas la compétence " + name);
    }

    /**
     * Vérifie que le héros a assez de PC.
     * @param cost coût
     * @return true si les PC suffisent
     */
    public boolean canAfford(int cost) {
        requireNonNegative(cost, "le coût");
        return pc >= cost;
    }

    /**
     * Dépense des PC.
     * @param cost coût
     * @throws IllegalStateException si les PC sont insuffisants
     */
    public void spendPc(int cost) {
        if (!canAfford(cost)) {
            throw new IllegalStateException(getName() + " : PC insuffisants " + pc + " < " + cost);
        }
        pc = pc - cost;
    }

    /**
     * Rend des PC, sans dépasser le maximum.
     * @param amount PC à rendre
     * @return les PC réellement rendus
     */
    public int restorePc(int amount) {
        requireNonNegative(amount, "les PC");
        if (!isAlive()) {
            return 0;
        }
        int gained = Math.min(amount, maxPc - pc);
        pc = pc + gained;
        return gained;
    }

    /** Fin de tour : effets, bouclier et recharges. */
    @Override
    public void endTurn() {
        super.endTurn();
        for (Skill skill : skills) {
            skill.endTurn();
        }
    }

    /** Remet tout à neuf après un combat. */
    @Override
    public void restoreFully() {
        super.restoreFully();
        pc = maxPc;
        for (Skill skill : skills) {
            skill.reset();
        }
    }

    /** {@return les PC actuels} */
    public int getPc() {
        return pc;
    }

    /** {@return les PC maximum} */
    public int getMaxPc() {
        return maxPc;
    }

    @Override
    public String toString() {
        return getName() + " (" + getHp() + "/" + getMaxHp() + " PV, "
                + pc + "/" + maxPc + " PC, bouclier " + getShield() + ")";
    }
}