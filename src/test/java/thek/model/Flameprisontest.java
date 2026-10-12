package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FlamePrison")
class FlamePrisonTest {

    private Enemy troll;

    @BeforeEach
    void setUp() {
        troll = new Enemy("Troll", 30);
    }

    @Test
    @DisplayName("s'appelle Prison de flammes")
    void hasTheRightName() {
        assertEquals("Prison de flammes", new FlamePrison(1).getName());
    }

    @Test
    @DisplayName("empêche le porteur d'agir")
    void preventsAction() {
        troll.addEffect(new FlamePrison(1));

        assertTrue(new FlamePrison(1).preventsAction());
        assertFalse(troll.canAct());
    }

    @Test
    @DisplayName("le porteur peut de nouveau agir quand la prison expire")
    void canActAgainAfterExpiry() {
        troll.addEffect(new FlamePrison(1));
        troll.endTurn();

        assertTrue(troll.canAct());
        assertFalse(troll.hasEffect(FlamePrison.class));
    }

    @Test
    @DisplayName("dure le bon nombre de tours")
    void lastsTheRightNumberOfTurns() {
        troll.addEffect(new FlamePrison(2));
        troll.endTurn();

        assertFalse(troll.canAct());

        troll.endTurn();

        assertTrue(troll.canAct());
    }

    @Test
    @DisplayName("refuse une durée nulle")
    void rejectsZeroDuration() {
        assertThrows(IllegalArgumentException.class, () -> new FlamePrison(0));
    }
}