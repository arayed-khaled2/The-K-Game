package thek.ai;

/**
 * Les différents types de coups qu'un ennemi peut choisir.
 */
public enum MoveType {

    /** Inflige des dégâts à un héros. */
    ATTACK,

    /** Rend des PV à l'ennemi qui l'utilise. */
    HEAL_SELF,

    /** Invoque un nouvel ennemi sur le terrain. */
    SUMMON
}