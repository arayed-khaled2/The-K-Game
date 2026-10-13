package thek.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.model.Enemy;
import thek.model.Hero;

@DisplayName("EnemyBehavior")
class EnemyBehaviorTest {

    private EnemyBehavior behavior;
    private Hero chef;
    private Hero sorcier;
    private Hero dragon;
    private List<Hero> heroes;

    @BeforeEach
    void setUp() {
        // Comportement le plus simple possible : toujours la même attaque
        behavior = (self, allies, random) -> EnemyMove.attack("Coup", 3);

        // Hero est abstraite : on crée trois héros simples
        chef = new Hero("Chef", 30, 10) { };
        sorcier = new Hero("Sorcier", 30, 10) { };
        dragon = new Hero("Dragon", 30, 10) { };
        heroes = List.of(chef, sorcier, dragon);
    }

    @Nested
    @DisplayName("Choix du coup")
    class ChooseMove {

        @Test
        @DisplayName("renvoie le coup décidé par le comportement")
        void returnsTheMove() {
            Enemy dritos = new Enemy("Dritos", 15);

            EnemyMove move = behavior.chooseMove(dritos, List.of(), new Random(1));

            assertEquals(EnemyMove.attack("Coup", 3), move);
        }
    }

    @Nested
    @DisplayName("Choix de la cible")
    class ChooseTarget {

        @Test
        @DisplayName("ne vise jamais un héros K.O.")
        void neverTargetsKnockedOut() {
            sorcier.takeDamage(30);
            Random random = new Random(42);

            for (int i = 0; i < 1000; i++) {
                assertNotEquals(sorcier, behavior.chooseTarget(heroes, random));
            }
        }

        @Test
        @DisplayName("vise le seul héros encore debout")
        void targetsTheLastOneStanding() {
            chef.takeDamage(30);
            dragon.takeDamage(30);

            assertSame(sorcier, behavior.chooseTarget(heroes, new Random(1)));
        }

        @Test
        @DisplayName("peut viser chacun des héros en vie")
        void canTargetEveryAliveHero() {
            Random random = new Random(7);
            int chefCount = 0;
            int sorcierCount = 0;
            int dragonCount = 0;

            for (int i = 0; i < 300; i++) {
                Hero target = behavior.chooseTarget(heroes, random);
                if (target == chef) {
                    chefCount++;
                } else if (target == sorcier) {
                    sorcierCount++;
                } else {
                    dragonCount++;
                }
            }

            assertTrue(chefCount > 0);
            assertTrue(sorcierCount > 0);
            assertTrue(dragonCount > 0);
        }

        @Test
        @DisplayName("donne la même cible avec la même graine")
        void reproducibleWithSameSeed() {
            Random first = new Random(5);
            Random second = new Random(5);

            for (int i = 0; i < 50; i++) {
                Hero firstTarget = behavior.chooseTarget(heroes, first);
                Hero secondTarget = behavior.chooseTarget(heroes, second);
                assertSame(firstTarget, secondTarget);
            }
        }

        @Test
        @DisplayName("échoue si tous les héros sont K.O.")
        void failsWhenAllKnockedOut() {
            chef.takeDamage(30);
            sorcier.takeDamage(30);
            dragon.takeDamage(30);

            assertThrows(IllegalStateException.class,
                    () -> behavior.chooseTarget(heroes, new Random(1)));
        }

        @Test
        @DisplayName("échoue si la liste de héros est vide")
        void failsWhenNoHeroes() {
            assertThrows(IllegalStateException.class,
                    () -> behavior.chooseTarget(List.of(), new Random(1)));
        }
    }
} 