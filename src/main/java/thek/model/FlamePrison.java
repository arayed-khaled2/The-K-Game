package thek.model;

/** Prison de flammes : le porteur ne peut pas agir tant que l'effet dure. */
public final class FlamePrison extends StatusEffect {

    /**
     * CrÃ©e l'effet.
     * @param duration nombre de fins de tour, strictement positif
     */
    public FlamePrison(int duration) {
        super("Prison de flammes", duration);
    }

    @Override
    public boolean preventsAction() {
        return true;
    }
}