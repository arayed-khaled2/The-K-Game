package thek.model;

/** Ennemi contrôlé par l'IA, défini par son comportement (Strategy) et non par héritage. */
public final class Enemy extends Combatant {

    /**
     * Crée un ennemi avec tous ses PV.
     * @param name nom affiché
     * @param maxHp PV maximum, strictement positifs
     */
    public Enemy(String name, int maxHp) {
        super(name, maxHp);
    }
}