package thek.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    private static final int TROLL_HP = 70;

    private TrollBehavior behavior;
    private Enemy troll;

    @BeforeEach
    void setUp() {
        behavior = new TrollBehavior();
        troll = new Enemy("Troll de Voralf", TROLL_HP);
    }

    // Raccourci : le Troll choisit son coup avec un tirage fixé, sans Figlin
    private EnemyMove choose(double roll) {
        return behavior.chooseMove(troll, List.of(), FixedRandom.of(roll));
    }

    // Raccourci : dégâts du premier coup d'un Troll tout neuf en phase 1, donc sans blocage
    private int firstDamage(double roll) {
        return new TrollBehavior().chooseMove(troll, List.of(), FixedRandom.of(roll)).value();
    }

    // Raccourci : dégâts du premier coup en phase 2 juste après l'invocation forcée
    private int damageAfterForcedSummon(double roll) {
        TrollBehavior fresh = new TrollBehavior();
        fresh.chooseMove(troll, List.of(), FixedRandom.of(0.0));
        return fresh.chooseMove(troll, List.of(), FixedRandom.of(roll)).value();
    }

    @Nested
    @DisplayName("Changement de phase")
    class Phases {

        @Test
        @DisplayName("reste en phase 1 au-dessus de 35 PV")
        void phaseOneAbove35() {
            assertInstanceOf(PhaseOne.class, behavior.getPhase(troll));

            troll.takeDamage(34);

            assertInstanceOf(PhaseOne.class, behavior.getPhase(troll));
        }

        @Test
        @DisplayName("passe en phase 2 à 35 PV ou moins")
        void phaseTwoAt35() {
            troll.takeDamage(35);

            assertInstanceOf(PhaseTwo.class, behavior.getPhase(troll));
        }
    }

    @Nested
    @DisplayName("Phase 1")
    class FirstPhase {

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
    @DisplayName("Invocation forcée")
    class ForcedSummon {

        @BeforeEach
        void enrage() {
            troll.takeDamage(35);
        }

        @Test
        @DisplayName("invoque au premier tour de phase 2, même si la roue tombe sur une attaque")
        void summonsOnFirstTurn() {
            assertEquals(SUMMON, choose(0.0));
        }

        @Test
        @DisplayName("ne force l'invocation qu'une seule fois")
        void onlyOnce() {
            choose(0.0);

            // 0,0 tombe sur l'Attaque 1 de la roue de phase 2
            assertEquals(7, choose(0.0).value());
        }

        @Test
        @DisplayName("attend une place libre si 2 Figlins sont déjà en vie")
        void waitsForFreeSlot() {
            List<Enemy> figlins = List.of(new Enemy("Figlin", 10), new Enemy("Figlin", 10));
            behavior.chooseMove(troll, figlins, FixedRandom.of(0.0));

            assertEquals(SUMMON, choose(0.0));
        }
    }

    @Nested
    @DisplayName("Phase 2")
    class SecondPhase {

        @BeforeEach
        void enrageAndSummon() {
            troll.takeDamage(35);
            // On passe l'invocation forcée pour tester la roue normale
            choose(0.0);
        }

        @Test
        @DisplayName("multiplie ses dégâts par 1,5 : 7, 10 et 22")
        void enragedDamage() {
            // Attaque 1 [0 ; 0,3[, Attaque 2 [0,3 ; 0,6[, Attaque 3 [0,6 ; 0,8[
            // Invocation [0,8 ; 1[
            assertEquals(7, damageAfterForcedSummon(0.0));
            assertEquals(10, damageAfterForcedSummon(0.45));
            assertEquals(22, damageAfterForcedSummon(0.7));
        }

        @Test
        @DisplayName("peut encore invoquer un Figlin avec la roue")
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
            Enemy freshTroll = new Enemy("Troll de Voralf", TROLL_HP);
            TrollBehavior freshBehavior = new TrollBehavior();
            freshBehavior.chooseMove(freshTroll, List.of(), FixedRandom.of(0.9));
            freshTroll.takeDamage(35);
            // 2 Figlins en vie : pas d'invocation forcée, la roue normale tourne
            List<Enemy> figlins = List.of(new Enemy("Figlin", 10), new Enemy("Figlin", 10));

            // Sans l'Attaque 3 ni l'Invocation : 0,7 × 60 = 42 tombe sur l'Attaque 2
            EnemyMove move = freshBehavior.chooseMove(freshTroll, figlins, FixedRandom.of(0.7));

            assertEquals(10, move.value());
        }
    }

    @Nested
    @DisplayName("Pattern State")
    class StatePattern {

        @Test
        @DisplayName("la phase 1 accepte la Prison, la phase 2 la refuse")
        void prisonDependsOnPhase() {
            assertTrue(behavior.getPhase(troll).canBeImprisoned());

            troll.takeDamage(35);

            assertFalse(behavior.getPhase(troll).canBeImprisoned());
        }

        @Test
        @DisplayName("passe en phase 2 une seule fois et ne revient jamais en phase 1")
        void phaseTwoOnlyOnce() {
            troll.takeDamage(35);
            TrollPhase phaseTwo = behavior.getPhase(troll);

            // Même soigné au-dessus de 35 PV, il garde le même objet PhaseTwo
            troll.heal(35);

            assertSame(phaseTwo, behavior.getPhase(troll));
            assertSame(phaseTwo, behavior.getPhase(troll));
        }

        @Test
        @DisplayName("l'invocation forcée n'arrive qu'une fois, même si on rappelle getPhase")
        void forcedSummonOnlyOnce() {
            troll.takeDamage(35);
            assertEquals(SUMMON, choose(0.0));

            behavior.getPhase(troll);
            behavior.getPhase(troll);

            // 0,0 tombe sur l'Attaque 1 de la roue de phase 2, pas sur l'Invocation
            assertEquals(7, choose(0.0).value());
        }
    }
}
