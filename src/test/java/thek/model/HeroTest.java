package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Hero")
class HeroTest {

    private Hero chef;

    @BeforeEach
    void setUp() {
        // Hero est abstraite : on crée un héros simple de 30 PV et 10 PC
        chef = new Hero("Chef", 30, 10) { };
    }

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("commence avec tous ses PV et PC")
        void startsFull() {
            assertEquals(30, chef.getHp());
            assertEquals(10, chef.getPc());
            assertEquals(10, chef.getMaxPc());
        }

        @Test
        @DisplayName("refuse des PC maximum nuls ou négatifs")
        void rejectsInvalidMaxPc() {
            assertThrows(IllegalArgumentException.class, () -> new Hero("Chef", 30, 0) { });
            assertThrows(IllegalArgumentException.class, () -> new Hero("Chef", 30, -3) { });
        }

        @Test
        @DisplayName("est un combattant comme les autres")
        void isACombatant() {
            chef.takeDamage(10);

            assertEquals(20, chef.getHp());
        }

        @Test
        @DisplayName("affiche ses PV, ses PC et son bouclier")
        void showsInfo() {
            assertEquals("Chef (30/30 PV, 10/10 PC, bouclier 0)", chef.toString());
        }
    }

    @Nested
    @DisplayName("Dépense de PC")
    class Spend {

        @Test
        @DisplayName("peut payer un coût inférieur ou égal à ses PC")
        void canAffordEnoughPc() {
            assertTrue(chef.canAfford(4));
            assertTrue(chef.canAfford(10));
        }

        @Test
        @DisplayName("ne peut pas payer un coût trop élevé")
        void cannotAffordTooMuch() {
            assertFalse(chef.canAfford(11));
        }

        @Test
        @DisplayName("perd les PC dépensés")
        void spendsPc() {
            chef.spendPc(4);

            assertEquals(6, chef.getPc());
        }

        @Test
        @DisplayName("refuse de dépenser plus que ses PC sans rien retirer")
        void rejectsTooExpensive() {
            assertThrows(IllegalStateException.class, () -> chef.spendPc(11));
            assertEquals(10, chef.getPc());
        }

        @Test
        @DisplayName("peut toujours payer un coût de 0, même à 0 PC")
        void zeroCostAlwaysAffordable() {
            chef.spendPc(10);

            assertTrue(chef.canAfford(0));
            chef.spendPc(0);
            assertEquals(0, chef.getPc());
        }

        @Test
        @DisplayName("refuse un coût négatif")
        void rejectsNegativeCost() {
            assertThrows(IllegalArgumentException.class, () -> chef.canAfford(-1));
            assertThrows(IllegalArgumentException.class, () -> chef.spendPc(-1));
        }
    }

    @Nested
    @DisplayName("Recharge de PC")
    class Restore {

        @Test
        @DisplayName("rend des PC et renvoie les PC rendus")
        void restoresPc() {
            chef.spendPc(6);

            assertEquals(3, chef.restorePc(3));
            assertEquals(7, chef.getPc());
        }

        @Test
        @DisplayName("ne dépasse pas les PC maximum")
        void cappedAtMax() {
            chef.spendPc(2);

            assertEquals(2, chef.restorePc(50));
            assertEquals(10, chef.getPc());
        }

        @Test
        @DisplayName("ne recharge pas un héros K.O.")
        void noRestoreWhenKnockedOut() {
            chef.spendPc(5);
            chef.takeDamage(30);

            assertEquals(0, chef.restorePc(5));
            assertEquals(5, chef.getPc());
        }

        @Test
        @DisplayName("refuse une recharge négative")
        void rejectsNegativeRestore() {
            assertThrows(IllegalArgumentException.class, () -> chef.restorePc(-1));
        }
    }

    @Nested
    @DisplayName("Après le combat")
    class AfterBattle {

        @Test
        @DisplayName("restoreFully remet PV et PC au maximum, sans bouclier ni effet")
        void restoresEverything() {
            chef.takeDamage(12);
            chef.spendPc(8);
            chef.applyShield(5);
            chef.addEffect(new ShrillCry(3, 2));
            chef.restoreFully();

            assertEquals(30, chef.getHp());
            assertEquals(10, chef.getPc());
            assertEquals(0, chef.getShield());
            assertTrue(chef.getEffects().isEmpty());
        }

        @Test
        @DisplayName("restoreFully relève aussi un héros K.O.")
        void restoresKnockedOutHero() {
            chef.takeDamage(30);
            chef.restoreFully();

            assertTrue(chef.isAlive());
            assertEquals(30, chef.getHp());
        }
    }
}