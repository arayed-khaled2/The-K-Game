package thek.ai;

import java.util.Objects;

/**
 * Un coup choisi par un ennemi : l'IA décide, le combat exécute.
 *
 * @param name le nom affiché du coup
 * @param type le type du coup
 * @param value les dégâts ou les soins, 0 pour une invocation
 */
public record EnemyMove(String name, MoveType type, int value) {

    /**
     * Vérifie que le coup est cohérent.
     *
     * @throws IllegalArgumentException si le nom est vide ou si la valeur ne correspond pas au type
     */
    public EnemyMove {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Le nom du coup ne peut pas être vide");
        }
        // Une invocation n'a pas de valeur, les autres coups doivent en avoir une
        if (type == MoveType.SUMMON && value != 0) {
            throw new IllegalArgumentException("Une invocation n'a pas de valeur : " + value);
        }
        if (type != MoveType.SUMMON && value <= 0) {
            throw new IllegalArgumentException("La valeur doit être positive : " + value);
        }
    }

    /**
     * Crée une attaque.
     *
     * @param name le nom de l'attaque
     * @param damage les dégâts infligés
     * @return le coup créé
     */
    public static EnemyMove attack(String name, int damage) {
        return new EnemyMove(name, MoveType.ATTACK, damage);
    }

    /**
     * Crée un soin que l'ennemi s'applique à lui-même.
     *
     * @param name le nom du soin
     * @param amount les PV rendus
     * @return le coup créé
     */
    public static EnemyMove healSelf(String name, int amount) {
        return new EnemyMove(name, MoveType.HEAL_SELF, amount);
    }

    /**
     * Crée une invocation.
     *
     * @param name le nom de l'invocation
     * @return le coup créé
     */
    public static EnemyMove summon(String name) {
        return new EnemyMove(name, MoveType.SUMMON, 0);
    }
}