package thek.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("WorldMap")
class WorldMapTest {

    private final WorldMap map = new WorldMap();

    @Nested
    @DisplayName("Début de partie")
    class Start {

        @Test
        @DisplayName("a trois nœuds dans l'ordre Dritos, Mramen, Troll de Voralf")
        void hasThreeNodesInOrder() {
            List<MapNode> nodes = map.getNodes();

            assertEquals(3, nodes.size());
            assertEquals("Dritos", nodes.get(0).getName());
            assertEquals("Mramen", nodes.get(1).getName());
            assertEquals("Troll de Voralf", nodes.get(2).getName());
            assertEquals(1, nodes.get(0).getId());
            assertEquals(2, nodes.get(1).getId());
            assertEquals(3, nodes.get(2).getId());
        }

        @Test
        @DisplayName("seul le premier nœud est disponible")
        void onlyFirstNodeAvailable() {
            assertEquals(List.of(map.getNode(1)), map.getAvailableNodes());
            assertEquals(NodeState.LOCKED, map.getNode(2).getState());
            assertEquals(NodeState.LOCKED, map.getNode(3).getState());
        }

        @Test
        @DisplayName("seul le dernier nœud est un boss")
        void onlyLastNodeIsBoss() {
            assertFalse(map.getNode(1).isBoss());
            assertFalse(map.getNode(2).isBoss());
            assertTrue(map.getNode(3).isBoss());
        }

        @Test
        @DisplayName("n'est pas finie au départ")
        void notFinishedAtStart() {
            assertFalse(map.isFinished());
            assertEquals(0, map.getCompletedCount());
        }
    }

    @Nested
    @DisplayName("Progression")
    class Progress {

        @Test
        @DisplayName("gagner le nœud 1 débloque le nœud 2")
        void winningNodeOneUnlocksNodeTwo() {
            map.complete(1);

            assertTrue(map.getNode(1).isCompleted());
            assertEquals(List.of(map.getNode(2)), map.getAvailableNodes());
        }

        @Test
        @DisplayName("gagner le nœud 2 débloque le boss")
        void winningNodeTwoUnlocksBoss() {
            map.complete(1);
            map.complete(2);

            assertEquals(List.of(map.getNode(3)), map.getAvailableNodes());
        }

        @Test
        @DisplayName("refuse de terminer un nœud encore verrouillé")
        void rejectsLockedNode() {
            assertThrows(IllegalStateException.class, () -> map.complete(2));
            assertEquals(NodeState.LOCKED, map.getNode(2).getState());
        }

        @Test
        @DisplayName("refuse un nœud inconnu")
        void rejectsUnknownNode() {
            assertThrows(IllegalArgumentException.class, () -> map.getNode(0));
            assertThrows(IllegalArgumentException.class, () -> map.getNode(4));
            assertThrows(IllegalArgumentException.class, () -> map.complete(0));
            assertThrows(IllegalArgumentException.class, () -> map.complete(4));
        }

        @Test
        @DisplayName("une défaite ne change rien : le nœud reste disponible")
        void defeatChangesNothing() {
            // Une défaite : on recrée les ennemis mais on n'appelle pas complete
            map.getNode(1).createEnemies();

            assertTrue(map.getNode(1).isAvailable());
            assertEquals(List.of(map.getNode(1)), map.getAvailableNodes());
            assertEquals(0, map.getCompletedCount());
        }

        @Test
        @DisplayName("compte les nœuds terminés")
        void countsCompletedNodes() {
            map.complete(1);
            assertEquals(1, map.getCompletedCount());

            map.complete(2);
            assertEquals(2, map.getCompletedCount());
        }
    }

    @Nested
    @DisplayName("Fin de partie")
    class End {

        @Test
        @DisplayName("est finie quand le boss est vaincu")
        void finishedWhenBossBeaten() {
            map.complete(1);
            map.complete(2);
            assertFalse(map.isFinished());

            map.complete(3);
            assertTrue(map.isFinished());
            assertEquals(3, map.getCompletedCount());
        }

        @Test
        @DisplayName("plus aucun nœud disponible à la fin")
        void noAvailableNodeAtEnd() {
            map.complete(1);
            map.complete(2);
            map.complete(3);

            assertTrue(map.getAvailableNodes().isEmpty());
        }
    }

    @Nested
    @DisplayName("Nouvelle partie")
    class NewGame {

        @Test
        @DisplayName("reset remet la carte comme au début")
        void resetRestoresStart() {
            map.complete(1);
            map.complete(2);

            map.reset();

            assertEquals(NodeState.AVAILABLE, map.getNode(1).getState());
            assertEquals(NodeState.LOCKED, map.getNode(2).getState());
            assertEquals(NodeState.LOCKED, map.getNode(3).getState());
            assertEquals(0, map.getCompletedCount());
            assertFalse(map.isFinished());
        }
    }

    @Test
    @DisplayName("getNodes ne permet pas de modifier la carte")
    void getNodesIsReadOnly() {
        List<MapNode> nodes = map.getNodes();
        MapNode extra = new MapNode(4, "Intrus", false);

        assertThrows(UnsupportedOperationException.class, () -> nodes.add(extra));
        assertEquals(3, map.getNodes().size());
    }
}
