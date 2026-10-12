package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("StatusEffect")
class StatusEffectTest {

    private StatusEffect effect;
    private Enemy holder;

    @BeforeEach
    void setUp() {
        // Effet de base sans comportement particulier, qui dure 2 tours
        effect = new StatusEffect("Test", 2) { };
        holder = new Enemy("Troll", 30);
    }

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("garde son nom et sa durée")
        void keepsNameAndDuration() {
            assertEquals("Test", effect.getName());
            assertEquals(2, effect.getRemainingTurns());
            assertFalse(effect.isExpired());
        }

        @Test
        @DisplayName("refuse une durée nulle")
        void rejectsZeroDuration() {
            assertThrows(IllegalArgumentException.class, () -> new StatusEffect("Test", 0) { });
        }

        @Test
        @DisplayName("refuse une durée négative")
        void rejectsNegativeDuration() {
            assertThrows(IllegalArgumentException.class, () -> new StatusEffect("Test", -1) { });
        }

        @Test
        @DisplayName("refuse un nom nul")
        void rejectsNullName() {
            assertThrows(NullPointerException.class, () -> new StatusEffect(null, 2) { });
        }
    }

    @Nested
    @DisplayName("Fin de tour")
    class EndTurn {

        @Test
        @DisplayName("retire un tour à chaque fin de tour")
        void removesOneTurn() {
            effect.endTurn(holder);

            assertEquals(1, effect.getRemainingTurns());
            assertFalse(effect.isExpired());
        }

        @Test
        @DisplayName("expire quand il ne reste plus de tour")
        void expiresAtTheEnd() {
            effect.endTurn(holder);
            effect.endTurn(holder);

            assertEquals(0, effect.getRemainingTurns());
            assertTrue(effect.isExpired());
        }
    }

    @Nested
    @DisplayName("Comportement par défaut")
    class Defaults {

        @Test
        @DisplayName("ne change pas les dégâts")
        void keepsDamage() {
            assertEquals(10, effect.modifyOutgoingDamage(10));
        }

        @Test
        @DisplayName("n'empêche pas d'agir")
        void doesNotPreventAction() {
            assertFalse(effect.preventsAction());
        }

        @Test
        @DisplayName("ne touche pas aux PV du porteur")
        void doesNotChangeHolder() {
            holder.takeDamage(10);
            effect.endTurn(holder);

            assertEquals(20, holder.getHp());
        }

        @Test
        @DisplayName("affiche son nom et ses tours restants")
        void showsNameAndTurns() {
            assertEquals("Test (2 tour(s))", effect.toString());
        }
    }
}