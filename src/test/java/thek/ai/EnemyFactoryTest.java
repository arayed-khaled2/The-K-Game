package thek.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.model.Enemy;

@DisplayName("EnemyFactory")
class EnemyFactoryTest {

    @Nested
    @DisplayName("Création des ennemis")
    class Creation {

        @Test
        @DisplayName("crée un Dritos avec 20 PV")
        void createsDritos() {
            EnemyUnit dritos = EnemyFactory.createDritos();

            assertEquals("Dritos", dritos.enemy().getName());
            assertEquals(20, dritos.enemy().getMaxHp());
            assertInstanceOf(DritosBehavior.class, dritos.behavior());
        }

                @Test
        @DisplayName("crée un Mramen avec 45 PV")
        void createsMramen() {
            EnemyUnit mramen = EnemyFactory.createMramen();

            assertEquals("Mramen", mramen.enemy().getName());
            assertEquals(45, mramen.enemy().getMaxHp());
            assertInstanceOf(MramenBehavior.class, mramen.behavior());
        }

        @Test
        @DisplayName("crée le Troll de Voralf avec 70 PV")
        void createsTroll() {
            EnemyUnit troll = EnemyFactory.createTroll();

            assertEquals("Troll de Voralf", troll.enemy().getName());
            assertEquals(70, troll.enemy().getMaxHp());
            assertInstanceOf(TrollBehavior.class, troll.behavior());
        }

        @Test
        @DisplayName("crée un Figlin avec 10 PV")
        void createsFiglin() {
            EnemyUnit figlin = EnemyFactory.createFiglin();

            assertEquals("Figlin", figlin.enemy().getName());
            assertEquals(10, figlin.enemy().getMaxHp());
            assertInstanceOf(FiglinBehavior.class, figlin.behavior());
        }

        @Test
        @DisplayName("chaque ennemi a son propre corps et son propre comportement")
        void eachEnemyIsIndependent() {
            EnemyUnit first = EnemyFactory.createDritos();
            EnemyUnit second = EnemyFactory.createDritos();

            assertNotSame(first.enemy(), second.enemy());
            assertNotSame(first.behavior(), second.behavior());
        }
    }

    @Nested
    @DisplayName("Rencontres de la carte")
    class Encounters {

        @Test
        @DisplayName("le nœud 1 contient 3 Dritos")
        void nodeOne() {
            List<EnemyUnit> enemies = EnemyFactory.createEncounter(1);

            assertEquals(3, enemies.size());
            for (EnemyUnit unit : enemies) {
                assertEquals("Dritos", unit.enemy().getName());
            }
        }

        @Test
        @DisplayName("le nœud 2 contient 2 Mramen")
        void nodeTwo() {
            List<EnemyUnit> enemies = EnemyFactory.createEncounter(2);

            assertEquals(2, enemies.size());
            for (EnemyUnit unit : enemies) {
                assertEquals("Mramen", unit.enemy().getName());
            }
        }

        @Test
        @DisplayName("le nœud 3 contient seulement le Troll")
        void nodeThree() {
            List<EnemyUnit> enemies = EnemyFactory.createEncounter(3);

            assertEquals(1, enemies.size());
            assertEquals("Troll de Voralf", enemies.get(0).enemy().getName());
        }

        @Test
        @DisplayName("on peut ajouter un Figlin invoqué à la rencontre du boss")
        void canAddSummonedFiglin() {
            List<EnemyUnit> enemies = EnemyFactory.createEncounter(3);
            enemies.add(EnemyFactory.createFiglin());

            assertEquals(2, enemies.size());
        }

        @Test
        @DisplayName("refuse un nœud qui n'existe pas")
        void rejectsUnknownNode() {
            assertThrows(IllegalArgumentException.class, () -> EnemyFactory.createEncounter(0));
            assertThrows(IllegalArgumentException.class, () -> EnemyFactory.createEncounter(4));
        }
    }

    @Nested
    @DisplayName("EnemyUnit")
    class Unit {

        @Test
        @DisplayName("refuse un ennemi ou un comportement nul")
        void rejectsNulls() {
            Enemy dritos = new Enemy("Dritos", 20);
            DritosBehavior behavior = new DritosBehavior();

            assertThrows(NullPointerException.class, () -> new EnemyUnit(null, behavior));
            assertThrows(NullPointerException.class, () -> new EnemyUnit(dritos, null));
        }

        @Test
        @DisplayName("les ennemis créés commencent avec tous leurs PV")
        void startsWithFullHp() {
            for (EnemyUnit unit : EnemyFactory.createEncounter(1)) {
                assertTrue(unit.enemy().isFullHealth());
            }
        }
    }
}