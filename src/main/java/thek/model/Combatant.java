package thek.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Base commune des héros et des ennemis : PV, bouclier et effets. */
public abstract class Combatant {

    private final String name;
    private final int maxHp;
    private int hp;
    private int shield;
    private final List<StatusEffect> effects = new ArrayList<>();

    /**
     * Crée un combattant avec tous ses PV et sans bouclier.
     * @param name nom affiché
     * @param maxHp PV maximum, strictement positifs
     */
    protected Combatant(String name, int maxHp) {
        this.name = Objects.requireNonNull(name, "name");
        if (maxHp <= 0) {
            throw new IllegalArgumentException("Les PV maximum doivent être positifs : " + maxHp);
        }
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    /**
     * Inflige des dégâts : le bouclier les absorbe d'abord, puis les PV.
     * @param amount dégâts reçus, positifs ou nuls
     * @return les PV réellement perdus
     */
    public int takeDamage(int amount) {
        requireNonNegative(amount, "amount");
        if (!isAlive()) {
            return 0;
        }
        // Le bouclier encaisse ce qu'il peut
        int absorbed = Math.min(shield, amount);
        shield = shield - absorbed;

        // Le reste est retiré des PV, sans descendre sous 0
        int lost = Math.min(hp, amount - absorbed);
        hp = hp - lost;

        // Un combattant K.O. perd son bouclier et ses effets
        if (hp == 0) {
            shield = 0;
            effects.clear();
        }
        return lost;
    }

    /**
     * Soigne sans dépasser les PV maximum. Sans effet sur un K.O.
     * @param amount PV à rendre, positifs ou nuls
     * @return les PV réellement rendus
     */
    public int heal(int amount) {
        requireNonNegative(amount, "amount");
        if (!isAlive()) {
            return 0;
        }
        int gained = Math.min(amount, maxHp - hp);
        hp = hp + gained;
        return gained;
    }

    /**
     * Applique un bouclier. Les boucliers ne se cumulent pas : on garde le plus fort.
     * @param value valeur du bouclier, positive ou nulle
     */
    public void applyShield(int value) {
        requireNonNegative(value, "value");
        if (isAlive()) {
            shield = Math.max(shield, value);
        }
    }

    /** Retire le bouclier (à la fin de chaque tour). */
    public void clearShield() {
        shield = 0;
    }

    /**
     * Ajoute un effet. Un effet du même type remplace l'ancien au lieu de se cumuler.
     * @param effect effet à ajouter
     */
    public void addEffect(StatusEffect effect) {
        Objects.requireNonNull(effect, "effect");
        if (!isAlive()) {
            return;
        }
        // On retire l'ancien effet du même type (à l'envers pour supprimer sans erreur)
        for (int i = effects.size() - 1; i >= 0; i--) {
            if (effects.get(i).getClass() == effect.getClass()) {
                effects.remove(i);
            }
        }
        effects.add(effect);
    }

    /**
     * Indique si un effet d'un type donné est actif.
     * @param type classe de l'effet recherché, par exemple {@code FlamePrison.class}
     * @return true si un effet de ce type est actif
     */
    public boolean hasEffect(Class<? extends StatusEffect> type) {
        for (StatusEffect effect : effects) {
            if (type.isInstance(effect)) {
                return true;
            }
        }
        return false;
    }

    /** {@return une copie de la liste, qu'on ne peut pas modifier} */
    public List<StatusEffect> getEffects() {
        return List.copyOf(effects);
    }

    /** {@return true s'il est en vie et qu'aucun effet ne l'en empêche} */
    public boolean canAct() {
        if (!isAlive()) {
            return false;
        }
        for (StatusEffect effect : effects) {
            if (effect.preventsAction()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Applique les effets actifs aux dégâts que ce combattant inflige.
     * @param baseDamage dégâts avant effets, positifs ou nuls
     * @return les dégâts finaux, jamais négatifs
     */
    public int modifyOutgoingDamage(int baseDamage) {
        requireNonNegative(baseDamage, "baseDamage");
        int damage = baseDamage;
        // Chaque effet peut modifier les dégâts (par exemple le Cri strident)
        for (StatusEffect effect : effects) {
            damage = effect.modifyOutgoingDamage(damage);
        }
        return Math.max(0, damage);
    }

    /** Fin de tour : déclenche les effets, retire ceux qui sont terminés, puis le bouclier. */
    public void endTurn() {
        // On parcourt une copie, car un effet peut modifier le combattant pendant la boucle
        for (StatusEffect effect : new ArrayList<>(effects)) {
            effect.endTurn(this);
        }
        for (int i = effects.size() - 1; i >= 0; i--) {
            if (effects.get(i).isExpired()) {
                effects.remove(i);
            }
        }
        clearShield();
    }

    /**
     * Réanime un combattant K.O.
     * @param amount PV après réanimation, plafonnés au maximum
     * @return false si le combattant était déjà en vie
     */
    public boolean revive(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Les PV doivent être positifs : " + amount);
        }
        if (isAlive()) {
            return false;
        }
        hp = Math.min(amount, maxHp);
        return true;
    }

    /** Remet les PV au maximum et retire bouclier et effets (après chaque combat). */
    public void restoreFully() {
        hp = maxHp;
        shield = 0;
        effects.clear();
    }

    /** {@return true si les PV sont strictement positifs} */
    public boolean isAlive() {
        return hp > 0;
    }

    /** {@return true si les PV sont au maximum} */
    public boolean isFullHealth() {
        return hp == maxHp;
    }

    /** {@return le nom affiché} */
    public String getName() {
        return name;
    }

    /** {@return les PV actuels} */
    public int getHp() {
        return hp;
    }

    /** {@return les PV maximum} */
    public int getMaxHp() {
        return maxHp;
    }

    /** {@return le bouclier restant} */
    public int getShield() {
        return shield;
    }

    @Override
    public String toString() {
        return name + " (" + hp + "/" + maxHp + " PV, bouclier " + shield + ")";
    }

    /**
     * Vérifie qu'une valeur n'est pas négative.
     * @param value valeur à vérifier
     * @param label nom de la valeur, affiché dans le message d'erreur
     * @throws IllegalArgumentException si la valeur est négative
     */
    protected static void requireNonNegative(int value, String label) {
        if (value < 0) {
            throw new IllegalArgumentException(label + " ne peut pas être négatif : " + value);
        }
    }
}