package thek.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("EnemyWheel")
class EnemyWheelTest {

    private static final double DELTA = 0.0001;

    private EnemyWheel<String> wheel;

    @BeforeEach
    void setUp() {
        // Même roue que le Mramen : 50 % / 25 % / 25 %
        wheel = new EnemyWheel<>();
        wheel.add("A", 50);
        wheel.add("B", 25);
        wheel.add("C", 25);
    }

    // Faux générateur qui renvoie toujours la même valeur
    private static Random fixedRandom(double value) {
        return new Random() {
            @Override
            public double nextDouble() {
                return value;
            }
        };
    }

    @Nested
    @DisplayName("Ajout d'options")
    class Add {

        @Test
        @DisplayName("refuse un poids nul")
        void rejectsZeroWeight() {
            assertThrows(IllegalArgumentException.class, () -> wheel.add("D", 0));
        }

        @Test
        @DisplayName("refuse un poids négatif")
        void rejectsNegativeWeight() {
            assertThrows(IllegalArgumentException.class, () -> wheel.add("D", -5));
        }

        @Test
        @DisplayName("refuse une option déjà présente")
        void rejectsDuplicate() {
            assertThrows(IllegalArgumentException.class, () -> wheel.add("A", 10));
        }

        @Test
        @DisplayName("refuse une option nulle")
        void rejectsNullOption() {
            assertThrows(NullPointerException.class, () -> wheel.add(null, 10));
        }
    }

    @Nested
    @DisplayName("Probabilités")
    class Probability {

        @Test
        @DisplayName("respecte les poids sans exclusion")
        void withoutExclusion() {
            assertEquals(0.50, wheel.getProbability("A", Set.of()), DELTA);
            assertEquals(0.25, wheel.getProbability("B", Set.of()), DELTA);
            assertEquals(0.25, wheel.getProbability("C", Set.of()), DELTA);
        }

        @Test
        @DisplayName("recalcule les probabilités quand une option est exclue")
        void recalculatesAfterExclusion() {
            // Le Mramen a utilisé son attaque à 10 : 50 / 25 devient 67 % / 33 %
            assertEquals(2.0 / 3, wheel.getProbability("A", Set.of("C")), DELTA);
            assertEquals(1.0 / 3, wheel.getProbability("B", Set.of("C")), DELTA);
        }

        @Test
        @DisplayName("donne 37,5 / 37,5 / 25 pour le Troll sans invocation")
        void trollWithoutSummon() {
            EnemyWheel<String> troll = new EnemyWheel<>();
            troll.add("Attaque 7", 30);
            troll.add("Attaque 10", 30);
            troll.add("Attaque 22", 20);
            troll.add("Invocation", 20);
            Set<String> noSummon = Set.of("Invocation");

            assertEquals(0.375, troll.getProbability("Attaque 7", noSummon), DELTA);
            assertEquals(0.375, troll.getProbability("Attaque 10", noSummon), DELTA);
            assertEquals(0.25, troll.getProbability("Attaque 22", noSummon), DELTA);
        }

        @Test
        @DisplayName("vaut 0 pour une option exclue ou inconnue")
        void zeroForExcludedOrUnknown() {
            assertEquals(0, wheel.getProbability("A", Set.of("A")), DELTA);
            assertEquals(0, wheel.getProbability("Z", Set.of()), DELTA);
        }
    }

    @Nested
    @DisplayName("Tirage")
    class Spin {

        @Test
        @DisplayName("choisit la part de la roue où tombe le tirage")
        void picksTheRightSlice() {
            // A occupe [0 ; 0,5[, B [0,5 ; 0,75[, C [0,75 ; 1[
            assertEquals("A", wheel.spin(fixedRandom(0.0)));
            assertEquals("A", wheel.spin(fixedRandom(0.49)));
            assertEquals("B", wheel.spin(fixedRandom(0.5)));
            assertEquals("B", wheel.spin(fixedRandom(0.74)));
            assertEquals("C", wheel.spin(fixedRandom(0.75)));
            assertEquals("C", wheel.spin(fixedRandom(0.99)));
        }

        @Test
        @DisplayName("partage la roue entre les options restantes")
        void sharesWheelAfterExclusion() {
            // Sans A : B occupe [0 ; 0,5[ et C [0,5 ; 1[
            assertEquals("B", wheel.spin(fixedRandom(0.0), Set.of("A")));
            assertEquals("B", wheel.spin(fixedRandom(0.49), Set.of("A")));
            assertEquals("C", wheel.spin(fixedRandom(0.5), Set.of("A")));
        }

        @Test
        @DisplayName("ne renvoie jamais une option exclue")
        void neverReturnsExcluded() {
            Random random = new Random(42);
            for (int i = 0; i < 1000; i++) {
                assertNotEquals("C", wheel.spin(random, Set.of("C")));
            }
        }

        @Test
        @DisplayName("renvoie la seule option restante")
        void onlyOneLeft() {
            assertEquals("B", wheel.spin(new Random(1), Set.of("A", "C")));
        }

        @Test
        @DisplayName("donne la même suite avec la même graine")
        void reproducibleWithSameSeed() {
            Random first = new Random(7);
            Random second = new Random(7);
            for (int i = 0; i < 100; i++) {
                assertEquals(wheel.spin(first), wheel.spin(second));
            }
        }

        @Test
        @DisplayName("respecte à peu près les poids sur beaucoup de tirages")
        void respectsWeightsOverManySpins() {
            Random random = new Random(123);
            int countA = 0;
            int spins = 10_000;
            for (int i = 0; i < spins; i++) {
                if (wheel.spin(random).equals("A")) {
                    countA++;
                }
            }
            assertEquals(0.5, (double) countA / spins, 0.02);
        }

        @Test
        @DisplayName("échoue si toutes les options sont exclues")
        void failsWhenAllExcluded() {
            assertThrows(IllegalStateException.class,
                    () -> wheel.spin(new Random(1), Set.of("A", "B", "C")));
        }

        @Test
        @DisplayName("échoue sur une roue vide")
        void failsWhenEmpty() {
            EnemyWheel<String> empty = new EnemyWheel<>();
            assertThrows(IllegalStateException.class, () -> empty.spin(new Random(1)));
        }
    }
}