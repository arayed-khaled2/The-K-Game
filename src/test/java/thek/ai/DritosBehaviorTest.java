package thek.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.model.Enemy;

@DisplayName("DritosBehavior")
class DritosBehaviorTest {

    private static final EnemyMove HEAL = EnemyMove.healSelf("Soin", 3);
    private static final EnemyMove ATTACK = EnemyMove.attack("Attaque", 3);
    private static final EnemyMove LASER = EnemyMove.attack("Laser", 5);

    private DritosBehavior behavior;
    private Enemy dritos;

    @BeforeEach
    void setUp() {
        behavior = new DritosBehavior();
        dritos = new Enemy("Dritos", 20);
    }

    // Raccourci : le Dritos choisit son coup avec un tirage fixé
    private EnemyMove choose(double roll) {
        return behavior.chooseMove(dritos, List.of(), FixedRandom.of(roll));
    }

    @Nested
    @DisplayName("Avec tous ses PV")
    class FullHealth {

        @Test
        @DisplayName("ne se soigne jamais")
        void neverHeals() {
            Random random = new Random(42);
            for (int i = 0; i < 1000; i++) {
                assertNotEquals(HEAL, behavior.chooseMove(dritos, List.of(), random));
            }
        }

        @Test
        @DisplayName("partage la roue entre Attaque et Laser (50 % chacun)")
        void attackOrLaser() {
            // Sans le Soin : Attaque occupe [0 ; 0,5[ et Laser [0,5 ; 1[
            assertEquals(ATTACK, choose(0.0));
            assertEquals(LASER, choose(0.6));
        }
    }

    @Nested
    @DisplayName("Blessé")
    class Hurt {

        @BeforeEach
        void hurt() {
            dritos.takeDamage(5);
        }

        @Test
        @DisplayName("a 1 chance sur 3 pour chaque action")
        void oneChanceInThree() {
            // Soin [0 ; 1/3[, Attaque [1/3 ; 2/3[, Laser [2/3 ; 1[
            assertEquals(HEAL, choose(0.0));
            assertEquals(ATTACK, choose(0.5));
            assertEquals(LASER, choose(0.9));
        }
    }

    @Nested
    @DisplayName("Laser")
    class Laser {

        @Test
        @DisplayName("est bloqué au tour suivant")
        void blockedNextTurn() {
            assertEquals(LASER, choose(0.9));

            // Il ne reste que l'Attaque : le même tirage tombe dessus
            assertEquals(ATTACK, choose(0.9));
        }

        @Test
        @DisplayName("redevient disponible après un tour")
        void availableAgainAfterOneTurn() {
            assertEquals(LASER, choose(0.9));
            assertEquals(ATTACK, choose(0.9));
            assertEquals(LASER, choose(0.9));
        }

        @Test
        @DisplayName("n'est jamais utilisé deux tours de suite")
        void neverTwiceInARow() {
            dritos.takeDamage(5);
            Random random = new Random(7);
            EnemyMove previous = null;

            for (int i = 0; i < 1000; i++) {
                EnemyMove move = behavior.chooseMove(dritos, List.of(), random);
                if (LASER.equals(previous)) {
                    assertNotEquals(LASER, move);
                }
                previous = move;
            }
        }
    }
}