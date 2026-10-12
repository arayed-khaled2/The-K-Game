package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SauceCascade")
class SauceCascadeTest {

    private Enemy chef;

    @BeforeEach
    void setUp() {
        // Le combattant commence blessé : 20 / 30 PV
        chef = new Enemy("Chef", 30);
        chef.takeDamage(10);
    }

    @Test
    @DisplayName("s'appelle Cascade de sauce")
    void hasTheRightName() {
        assertEquals("Cascade de sauce", new SauceCascade(4, 2).getName());
    }

    @Test
    @DisplayName("soigne le porteur à chaque fin de tour")
    void healsEachTurn() {
        chef.addEffect(new SauceCascade(4, 2));

        chef.endTurn();
        assertEquals(24, chef.getHp());

        chef.endTurn();
        assertEquals(28, chef.getHp());
    }

    @Test
    @DisplayName("ne soigne plus une fois terminée")
    void stopsAfterDuration() {
        chef.addEffect(new SauceCascade(4, 1));
        chef.endTurn();
        chef.endTurn();

        assertEquals(24, chef.getHp());
        assertFalse(chef.hasEffect(SauceCascade.class));
    }

    @Test
    @DisplayName("ne dépasse pas les PV maximum")
    void cappedAtMaxHp() {
        chef.addEffect(new SauceCascade(50, 1));
        chef.endTurn();

        assertEquals(30, chef.getHp());
    }

    @Test
    @DisplayName("accepte un soin de 0")
    void acceptsZeroHeal() {
        chef.addEffect(new SauceCascade(0, 1));
        chef.endTurn();

        assertEquals(20, chef.getHp());
    }

    @Test
    @DisplayName("refuse un soin négatif")
    void rejectsNegativeHeal() {
        assertThrows(IllegalArgumentException.class, () -> new SauceCascade(-1, 2));
    }

    @Test
    @DisplayName("refuse une durée nulle")
    void rejectsZeroDuration() {
        assertThrows(IllegalArgumentException.class, () -> new SauceCascade(4, 0));
    }
}