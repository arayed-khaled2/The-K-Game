package thek.ai;

import java.util.ArrayList;
import java.util.List;

import thek.model.Enemy;

/** Fabrique des ennemis et des rencontres de la carte (pattern Factory). */
public final class EnemyFactory {

    private static final int DRITOS_HP = 20;
        private static final int MRAMEN_HP = 45;
    private static final int TROLL_HP = 70;
    private static final int FIGLIN_HP = 10;

    // Classe utilitaire : on ne crée pas d'objet EnemyFactory
    private EnemyFactory() {
    }

    /** {@return un nouveau Dritos avec 20 PV et son comportement} */
    public static EnemyUnit createDritos() {
        return new EnemyUnit(new Enemy("Dritos", DRITOS_HP), new DritosBehavior());
    }
    
    /** {@return un nouveau Mramen avec 45 PV et son comportement} */
    public static EnemyUnit createMramen() {
        return new EnemyUnit(new Enemy("Mramen", MRAMEN_HP), new MramenBehavior());
    }

    /** {@return un nouveau Troll de Voralf avec 70 PV et son comportement} */
    public static EnemyUnit createTroll() {
        return new EnemyUnit(new Enemy("Troll de Voralf", TROLL_HP), new TrollBehavior());
    }

    /** {@return un nouveau Figlin avec 10 PV, invoqué par le Troll} */
    public static EnemyUnit createFiglin() {
        return new EnemyUnit(new Enemy("Figlin", FIGLIN_HP), new FiglinBehavior());
    }

    /**
     * Crée les ennemis d'un nœud de la carte.
     * @param node le numéro du nœud, de 1 à 3
     * @return une liste modifiable, pour pouvoir y ajouter les Figlins invoqués
     * @throws IllegalArgumentException si le nœud n'existe pas
     */
    public static List<EnemyUnit> createEncounter(int node) {
        List<EnemyUnit> enemies = new ArrayList<>();
        switch (node) {
            case 1 -> {
                enemies.add(createDritos());
                enemies.add(createDritos());
                enemies.add(createDritos());
            }
            case 2 -> {
                enemies.add(createMramen());
                enemies.add(createMramen());
            }
            case 3 -> enemies.add(createTroll());
            default -> throw new IllegalArgumentException("Nœud inconnu : " + node);
        }
        return enemies;
    }
}