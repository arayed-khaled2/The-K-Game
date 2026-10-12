package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ShrillCry")
class ShrillCryTest {

    private Enemy troll;

    @BeforeEach
    void setUp() {
        troll = new Enemy("Troll", 30);
    }

    @Test
    @DisplayName("s'appelle Cri strident")
    void hasTheRightName() {
        assertEquals("Cri strident", new ShrillCry(3, 1).getName());
    }

    @Test
    @DisplayName("réduit les dégâts infligés")
    void reducesDamage() {
        assertEquals(7, new ShrillCry(3, 1).modifyOutgoingDamage(10));
    }

    @Test
    @DisplayName("ne rend jamais les dégâts négatifs")
    void neverBelowZero() {
        assertEquals(0, new ShrillCry(15, 1).modifyOutgoingDamage(10));
    }

    @Test
    @DisplayName("réduit les dégâts du porteur")
    void reducesHolderDamage() {
        troll.addEffect(new ShrillCry(3, 1));

        assertEquals(7, troll.modifyOutgoingDamage(10));
    }

    @Test
    @DisplayName("les dégâts redeviennent normaux quand le cri expire")
    void normalDamageAfterExpiry() {
        troll.addEffect(new ShrillCry(3, 1));
        troll.endTurn();

        assertEquals(10, troll.modifyOutgoingDamage(10));
        assertFalse(troll.hasEffect(ShrillCry.class));
    }

    @Test
    @DisplayName("refuse une réduction négative")
    void rejectsNegativeReduction() {
        assertThrows(IllegalArgumentException.class, () -> new ShrillCry(-1, 1));
    }

    @Test
    @DisplayName("refuse une durée nulle")
    void rejectsZeroDuration() {
        assertThrows(IllegalArgumentException.class, () -> new ShrillCry(3, 0));
    }
}