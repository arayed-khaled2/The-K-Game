package thek.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyUnit;

@DisplayName("MapNode")
class MapNodeTest {

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("commence verrouillé")
        void startsLocked() {
            MapNode node = new MapNode(1, "Dritos", false);

            assertEquals(NodeState.LOCKED, node.getState());
        }

        @Test
        @DisplayName("refuse un numéro de nœud inférieur à 1")
        void rejectsIdBelowOne() {
            assertThrows(IllegalArgumentException.class, () -> new MapNode(0, "Dritos", false));
        }

        @Test
        @DisplayName("refuse un nom null")
        void rejectsNullName() {
            assertThrows(NullPointerException.class, () -> new MapNode(1, null, false));
        }
    }

    @Nested
    @DisplayName("Changement d'état")
    class StateChange {

        private final MapNode node = new MapNode(1, "Dritos", false);

        @Test
        @DisplayName("se débloque quand il est verrouillé")
        void unlocksWhenLocked() {
            node.unlock();

            assertEquals(NodeState.AVAILABLE, node.getState());
        }

        @Test
        @DisplayName("un nœud terminé ne redevient pas disponible avec unlock")
        void completedStaysCompleted() {
            node.unlock();
            node.complete();
            node.unlock();

            assertEquals(NodeState.COMPLETED, node.getState());
        }

        @Test
        @DisplayName("refuse d'être terminé s'il est verrouillé")
        void rejectsCompleteWhenLocked() {
            assertThrows(IllegalStateException.class, node::complete);
        }

        @Test
        @DisplayName("refuse d'être terminé deux fois")
        void rejectsCompleteTwice() {
            node.unlock();
            node.complete();

            assertThrows(IllegalStateException.class, node::complete);
        }
    }

    @Nested
    @DisplayName("Ennemis")
    class Enemies {

        @Test
        @DisplayName("le nœud 1 crée trois Dritos")
        void nodeOneCreatesThreeDritos() {
            List<EnemyUnit> enemies = new MapNode(1, "Dritos", false).createEnemies();

            assertEquals(3, enemies.size());
            for (EnemyUnit unit : enemies) {
                assertEquals("Dritos", unit.enemy().getName());
            }
        }

        @Test
        @DisplayName("le nœud 2 crée deux Mramen")
        void nodeTwoCreatesTwoMramen() {
            List<EnemyUnit> enemies = new MapNode(2, "Mramen", false).createEnemies();

            assertEquals(2, enemies.size());
            for (EnemyUnit unit : enemies) {
                assertEquals("Mramen", unit.enemy().getName());
            }
        }

        @Test
        @DisplayName("le nœud 3 crée le Troll")
        void nodeThreeCreatesTroll() {
            List<EnemyUnit> enemies = new MapNode(3, "Troll de Voralf", true).createEnemies();

            assertEquals(1, enemies.size());
            assertEquals("Troll de Voralf", enemies.get(0).enemy().getName());
        }

        @Test
        @DisplayName("crée de nouveaux ennemis à chaque appel")
        void createsNewEnemiesEachTime() {
            MapNode node = new MapNode(3, "Troll de Voralf", true);

            EnemyUnit first = node.createEnemies().get(0);
            EnemyUnit second = node.createEnemies().get(0);

            assertNotSame(first, second);
            assertNotSame(first.enemy(), second.enemy());
        }
    }
}
