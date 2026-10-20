package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Skill")
class SkillTest {

    // Compétence de test : 5 dégâts
    private static class TestSkill extends Skill {
        TestSkill(int cost, int cooldown, TargetType type) {
            super("Test", cost, cooldown, false, type);
        }

        @Override
        protected void apply(Hero user, List<Combatant> targets) {
            targets.get(0).takeDamage(5);
        }
    }

    private Hero hero;
    private Hero ally;
    private Enemy enemy;
    private Skill strike;

    @BeforeEach
    void setUp() {
        hero = new Hero("Héros", 20, 10) { };
        ally = new Hero("Allié", 20, 10) { };
        enemy = new Enemy("Dritos", 20);
        strike = new TestSkill(4, 1, TargetType.ENEMY);
    }

    @Test
    @DisplayName("garde ses valeurs et commence prête")
    void keepsValues() {
        assertEquals("Test", strike.getName());
        assertEquals(4, strike.getCost());
        assertEquals(1, strike.getCooldown());
        assertFalse(strike.isPriority());
        assertEquals(TargetType.ENEMY, strike.getTargetType());
        assertEquals(0, strike.getTurnsLeft());
        assertEquals("Test (4 PC)", strike.toString());
    }

    @Nested
    @DisplayName("Disponibilité")
    class Ready {

        @Test
        @DisplayName("est prête au départ")
        void readyAtStart() {
            assertTrue(strike.isReady(hero, 1));
        }

        @Test
        @DisplayName("n'est pas prête sans assez de PC")
        void notReadyWithoutPc() {
            hero.spendPc(7);

            assertFalse(strike.isReady(hero, 1));
        }

        @Test
        @DisplayName("n'est pas prête si le lanceur est K.O.")
        void notReadyWhenKnockedOut() {
            hero.takeDamage(20);

            assertFalse(strike.isReady(hero, 1));
        }
    }

    @Nested
    @DisplayName("Lancement")
    class Use {

        @Test
        @DisplayName("dépense les PC et applique l'effet")
        void spendsPcAndApplies() {
            strike.use(hero, List.of(enemy), 1);

            assertEquals(6, hero.getPc());
            assertEquals(15, enemy.getHp());
        }

        @Test
        @DisplayName("refuse d'être lancée sur une cible morte, sans rien dépenser")
        void rejectsDeadTarget() {
            enemy.takeDamage(20);

            assertThrows(IllegalStateException.class, () -> strike.use(hero, List.of(enemy), 1));
            assertEquals(10, hero.getPc());
        }
    }

    @Nested
    @DisplayName("Recharge")
    class Cooldown {

        @Test
        @DisplayName("une recharge de 1 bloque seulement le tour suivant")
        void cooldownOneBlocksNextTurn() {
            strike.use(hero, List.of(enemy), 1);
            assertFalse(strike.isReady(hero, 1));

            strike.endTurn();
            assertFalse(strike.isReady(hero, 2));

            strike.endTurn();
            assertTrue(strike.isReady(hero, 3));
        }

        @Test
        @DisplayName("sans recharge, elle est de nouveau prête au tour suivant")
        void noCooldownReadyNextTurn() {
            Skill free = new TestSkill(0, 0, TargetType.ENEMY);
            free.use(hero, List.of(enemy), 1);
            free.endTurn();

            assertTrue(free.isReady(hero, 2));
        }

        @Test
        @DisplayName("la recharge ne descend pas sous 0")
        void neverBelowZero() {
            strike.endTurn();

            assertEquals(0, strike.getTurnsLeft());
        }

        @Test
        @DisplayName("reset la rend prête immédiatement")
        void resetMakesReady() {
            strike.use(hero, List.of(enemy), 1);
            strike.reset();

            assertTrue(strike.isReady(hero, 1));
        }
    }

    @Nested
    @DisplayName("Cibles")
    class Targets {

        @Test
        @DisplayName("une cible unique doit être vivante et seule")
        void singleTarget() {
            assertTrue(strike.canUse(hero, List.of(enemy), 1));
            assertFalse(strike.canUse(hero, List.of(enemy, enemy), 1));
            assertFalse(strike.canUse(hero, List.of(), 1));
        }

        @Test
        @DisplayName("un allié peut être le lanceur lui-même")
        void allyCanBeSelf() {
            Skill onAlly = new TestSkill(0, 0, TargetType.ALLY);

            assertTrue(onAlly.canUse(hero, List.of(hero), 1));
        }

        @Test
        @DisplayName("un allié tombé doit être K.O.")
        void fallenAllyMustBeKnockedOut() {
            Skill revive = new TestSkill(0, 0, TargetType.FALLEN_ALLY);

            assertFalse(revive.canUse(hero, List.of(ally), 1));
            ally.takeDamage(20);
            assertTrue(revive.canUse(hero, List.of(ally), 1));
        }

        @Test
        @DisplayName("une cible de groupe accepte plusieurs combattants")
        void groupTarget() {
            Skill onAll = new TestSkill(0, 0, TargetType.ALL_ENEMIES);

            assertTrue(onAll.canUse(hero, List.of(enemy, new Enemy("Mramen", 35)), 1));
        }
    }

    @Nested
    @DisplayName("Dans un héros")
    class InHero {

        @BeforeEach
        void addStrike() {
            hero.addSkill(strike);
        }

        @Test
        @DisplayName("le héros retrouve sa compétence par son nom")
        void findsSkillByName() {
            assertEquals(strike, hero.getSkill("Test"));
            assertEquals(1, hero.getSkills().size());
        }

        @Test
        @DisplayName("refuse une compétence inconnue")
        void unknownSkill() {
            assertThrows(IllegalArgumentException.class, () -> hero.getSkill("Inconnue"));
        }

        @Test
        @DisplayName("la fin de tour du héros fait avancer la recharge")
        void endTurnTicksCooldown() {
            strike.use(hero, List.of(enemy), 1);
            hero.endTurn();
            hero.endTurn();

            assertTrue(strike.isReady(hero, 3));
        }

        @Test
        @DisplayName("restoreFully recharge les compétences")
        void restoreFullyResets() {
            strike.use(hero, List.of(enemy), 1);
            hero.restoreFully();

            assertEquals(0, strike.getTurnsLeft());
        }
    }
}