package thek.ai;

/** Les deux phases du Troll de Voralf (pattern State). */
public enum TrollPhase {

    /** Plus de la moitié de ses PV : trois attaques, sensible à la Prison de flammes. */
    PHASE_1,

    /** La moitié de ses PV ou moins : dégâts ×1,5, Invocation, immunisé à la Prison. */
    PHASE_2
}