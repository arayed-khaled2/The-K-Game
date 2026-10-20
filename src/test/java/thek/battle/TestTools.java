package thek.battle;

import java.util.Random;

import thek.ai.EnemyBehavior;
import thek.ai.EnemyMove;
import thek.ai.EnemyUnit;
import thek.model.Combatant;
import thek.model.Enemy;
import thek.model.Hero;

// Petits outils partagés par les tests du combat
final class TestTools {

    private TestTools() {
    }

    // Crée un héros simple (Hero est abstraite)
    static Hero hero(String name, int maxHp) {
        return new Hero(name, maxHp, 20) { };
    }

    // Crée un ennemi qui joue toujours le même coup
    static EnemyUnit enemy(String name, int maxHp, EnemyMove move) {
        EnemyBehavior alwaysSameMove = (self, allies, random) -> move;
        return new EnemyUnit(new Enemy(name, maxHp), alwaysSameMove);
    }

    // Random dont nextDouble() renvoie toujours la même valeur (la graine fixe le reste)
    static Random fixedRandom(double value) {
        return new Random(0) {
            @Override
            public double nextDouble() {
                return value;
            }
        };
    }

    // Action de test qui lance un petit bout de code quand elle est jouée
    static Action action(Combatant actor, boolean priority, Runnable effect) {
        return new Action() {
            @Override
            public Combatant getActor() {
                return actor;
            }

            @Override
            public boolean isPriority() {
                return priority;
            }

            @Override
            public void execute(Battle battle) {
                effect.run();
            }
        };
    }
}