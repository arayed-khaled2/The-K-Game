package thek.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("EnemyMove")
class EnemyMoveTest {

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("crée une attaque")
        void createsAttack() {
            EnemyMove laser = EnemyMove.attack("Laser", 5);

            assertEquals("Laser", laser.name());
            assertEquals(MoveType.ATTACK, laser.type());
            assertEquals(5, laser.value());
        }

        @Test
        @DisplayName("crée un soin sur soi")
        void createsHealSelf() {
            EnemyMove heal = EnemyMove.healSelf("Soin", 3);

            assertEquals(MoveType.HEAL_SELF, heal.type());
            assertEquals(3, heal.value());
        }

        @Test
        @DisplayName("crée une invocation sans valeur")
        void createsSummon() {
            EnemyMove summon = EnemyMove.summon("Invocation");

            assertEquals(MoveType.SUMMON, summon.type());
            assertEquals(0, summon.value());
        }
    }

    @Nested
    @DisplayName("Vérifications")
    class Validation {

        @Test
        @DisplayName("refuse une attaque sans dégâts")
        void rejectsZeroDamage() {
            assertThrows(IllegalArgumentException.class, () -> EnemyMove.attack("Rien", 0));
        }

        @Test
        @DisplayName("refuse des dégâts négatifs")
        void rejectsNegativeDamage() {
            assertThrows(IllegalArgumentException.class, () -> EnemyMove.attack("Rien", -3));
        }

        @Test
        @DisplayName("refuse un soin sans valeur")
        void rejectsZeroHeal() {
            assertThrows(IllegalArgumentException.class, () -> EnemyMove.healSelf("Soin", 0));
        }

        @Test
        @DisplayName("refuse une invocation avec une valeur")
        void rejectsSummonWithValue() {
            assertThrows(IllegalArgumentException.class,
                    () -> new EnemyMove("Invocation", MoveType.SUMMON, 5));
        }

        @Test
        @DisplayName("refuse un nom vide")
        void rejectsBlankName() {
            assertThrows(IllegalArgumentException.class, () -> EnemyMove.attack("  ", 3));
        }

        @Test
        @DisplayName("refuse un nom ou un type nul")
        void rejectsNulls() {
            assertThrows(NullPointerException.class, () -> EnemyMove.attack(null, 3));
            assertThrows(NullPointerException.class, () -> new EnemyMove("Coup", null, 3));
        }
    }

    @Nested
    @DisplayName("Égalité")
    class Equality {

        @Test
        @DisplayName("deux coups identiques sont égaux")
        void sameMovesAreEqual() {
            assertEquals(EnemyMove.attack("Laser", 5), EnemyMove.attack("Laser", 5));
        }

        @Test
        @DisplayName("deux coups différents ne sont pas égaux")
        void differentMovesAreNotEqual() {
            assertNotEquals(EnemyMove.attack("Laser", 5), EnemyMove.attack("Laser", 3));
        }

        @Test
        @DisplayName("fonctionne comme option exclue dans la roue")
        void worksInWheelExclusion() {
            EnemyWheel<EnemyMove> wheel = new EnemyWheel<>();
            wheel.add(EnemyMove.attack("Attaque", 3), 1);
            wheel.add(EnemyMove.attack("Laser", 5), 1);

            // Un nouvel objet Laser identique suffit pour l'exclure
            Set<EnemyMove> blocked = Set.of(EnemyMove.attack("Laser", 5));

            assertEquals(1.0, wheel.getProbability(EnemyMove.attack("Attaque", 3), blocked), 0.0001);
            assertEquals(0.0, wheel.getProbability(EnemyMove.attack("Laser", 5), blocked), 0.0001);
        }
    }
}