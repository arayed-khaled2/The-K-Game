package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EnemyTest {

    @Test
    void createsWithFullHp() {
        Enemy e = new Enemy("Dritos", 20);
        assertEquals("Dritos", e.getName());
        assertEquals(20, e.getHp());
    }

    @Test
    void behavesLikeACombatant() {
        Enemy e = new Enemy("Mramen", 35);
        e.applyShield(5);
        e.takeDamage(40);
        assertEquals(0, e.getHp());
        assertFalse(e.isAlive());
    }

    @Test
    void rejectsInvalidStats() {
        assertThrows(IllegalArgumentException.class, () -> new Enemy("Bug", 0));
    }
}