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
import thek.model.ShrillCry;

@DisplayName("TrollBehavior")
class TrollBehaviorTest {

    private static final EnemyMove SUMMON = EnemyMove.summon("Invocation");

    private TrollBehavior behavior;
    private Enemy troll;

    @BeforeEach
    void setUp() {
        behavior = new TrollBehavior();
        troll = new Enemy("Troll de Voralf", 80);
    }

    // Raccourci : le Troll choisit son coup avec un tirage fixé, sans Figlin
    private EnemyMove choose(double roll) {
        return behavior.chooseMove(troll, List.of(), FixedRandom.of(roll));
    }

    // Raccourci : dégâts du premier coup d'un Troll tout neuf, donc sans aucun blocage
    private int firstDamage(double roll) {
        return new TrollBehavior().chooseMove(troll, List.of(), FixedRandom.of(roll)).value();
    }

    @Nested
    @DisplayName("Changement de phase")
    class Phases {

        @Test
        @DisplayName("reste en phase 1 au-dessus de 40 PV")
        void phaseOneAbove40() {
            assertEquals(TrollPhase.PHASE_1, behavior.getPhase(troll));

            troll.takeDamage(39);

            assertEquals(TrollPhase.PHASE_1, behavior.getPhase(troll));
        }

        @Test
        @DisplayName("passe en phase 2 à 40 PV ou moins")
        void phaseTwoAt40() {
            troll.takeDamage(40);

            assertEquals(TrollPhase.PHASE_2, behavior.getPhase(troll));
        }
    }

    @Nested
    @DisplayName("Phase 1")
    class PhaseOne {

        @Test
        @DisplayName("attaque à 5, 7 ou 15 selon la roue 50 / 25 / 25")
        void followsTheWheel() {
            assertEquals(5, firstDamage(0.0));
            assertEquals(7, firstDamage(0.6));
            assertEquals(15, firstDamage(0.9));
        }

        @Test
        @DisplayName("n'invoque jamais de Figlin")
        void neverSummons() {
            Random random = new Random(11);
            for (int i = 0; i < 1000; i++) {
                assertNotEquals(SUMMON, behavior.chooseMove(troll, List.of(), random));
            }
        }

        @Test
        @DisplayName("bloque l'Attaque 3 au tour suivant")
        void attackThreeBlocked() {
            assertEquals(15, choose(0.9).value());

            // Roue restante : 5 (50) et 7 (25), 0,9 × 75 = 67,5 tombe sur l'attaque à 7
            assertEquals(7, choose(0.9).value());
        }
    }

    @Nested
    @DisplayName("Phase 2")
    class PhaseTwo {

        @BeforeEach
        void enrage() {
            troll.takeDamage(40);
        }

        @Test
        @DisplayName("multiplie ses dégâts par 1,5 : 7, 10 et 22")
        void enragedDamage() {
            // Attaque 1 [0 ; 0,3[, Attaque 2 [0,3 ; 0,6[, Attaque 3 [0,6 ; 0,8[
            // Invocation [0,8 ; 1[
            assertEquals(7, firstDamage(0.0));
            assertEquals(10, firstDamage(0.45));
            assertEquals(22, firstDamage(0.7));
        }

        @Test
        @DisplayName("peut invoquer un Figlin")
        void canSummon() {
            assertEquals(SUMMON, choose(0.9));
        }

        @Test
        @DisplayName("le Cri strident s'applique après le bonus : 22 devient 19")
        void shrillCryAfterBonus() {
            EnemyMove move = choose(0.7);
            troll.addEffect(new ShrillCry(3, 1));

            assertEquals(19, troll.modifyOutgoingDamage(move.value()));
        }

        @Test
        @DisplayName("n'invoque plus avec 2 Figlins en vie")
        void noSummonWithTwoFiglins() {
            List<Enemy> figlins = List.of(new Enemy("Figlin", 10), new Enemy("Figlin", 10));

            // Sans l'Invocation, 0,9 × 80 = 72 tombe sur l'Attaque 3
            EnemyMove move = behavior.chooseMove(troll, figlins, FixedRandom.of(0.9));

            assertEquals(22, move.value());
        }

        @Test
        @DisplayName("peut réinvoquer dès qu'un Figlin meurt")
        void summonAgainWhenFiglinDies() {
            Enemy deadFiglin = new Enemy("Figlin", 10);
            deadFiglin.takeDamage(10);
            List<Enemy> figlins = List.of(new Enemy("Figlin", 10), deadFiglin);

            assertEquals(SUMMON, behavior.chooseMove(troll, figlins, FixedRandom.of(0.9)));
        }

        @Test
        @DisplayName("l'Invocation n'est pas bloquée au tour suivant")
        void summonNeverBlocked() {
            assertEquals(SUMMON, choose(0.9));
            assertEquals(SUMMON, choose(0.9));
        }

        @Test
        @DisplayName("garde le blocage de l'Attaque 3 au passage en phase 2")
        void blockKeptWhenChangingPhase() {
            Enemy freshTroll = new Enemy("Troll de Voralf", 80);
            TrollBehavior freshBehavior = new TrollBehavior();
            freshBehavior.chooseMove(freshTroll, List.of(), FixedRandom.of(0.9));
            freshTroll.takeDamage(40);

            // Sans l'Attaque 3 : 0,7 × 80 = 56 tombe sur l'Attaque 2
            EnemyMove move = freshBehavior.chooseMove(freshTroll, List.of(), FixedRandom.of(0.7));

            assertEquals(10, move.value());
        }
    }
}