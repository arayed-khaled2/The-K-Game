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

@DisplayName("Combatant")
class CombatantTest {

    private Enemy troll;

    @BeforeEach
    void setUp() {
        // Combatant est abstraite : on teste avec un Enemy de 30 PV
        troll = new Enemy("Troll", 30);
    }

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("commence avec tous ses PV, sans bouclier ni effet")
        void startsFull() {
            assertEquals("Troll", troll.getName());
            assertEquals(30, troll.getHp());
            assertEquals(30, troll.getMaxHp());
            assertEquals(0, troll.getShield());
            assertTrue(troll.getEffects().isEmpty());
            assertTrue(troll.isAlive());
            assertTrue(troll.isFullHealth());
        }

        @Test
        @DisplayName("refuse des PV maximum nuls ou négatifs")
        void rejectsInvalidMaxHp() {
            assertThrows(IllegalArgumentException.class, () -> new Enemy("Troll", 0));
            assertThrows(IllegalArgumentException.class, () -> new Enemy("Troll", -5));
        }

        @Test
        @DisplayName("refuse un nom nul")
        void rejectsNullName() {
            assertThrows(NullPointerException.class, () -> new Enemy(null, 30));
        }

        @Test
        @DisplayName("affiche son nom, ses PV et son bouclier")
        void showsInfo() {
            assertEquals("Troll (30/30 PV, bouclier 0)", troll.toString());
        }
    }

    @Nested
    @DisplayName("Dégâts")
    class Damage {

        @Test
        @DisplayName("perd des PV et renvoie les PV perdus")
        void losesHp() {
            assertEquals(10, troll.takeDamage(10));
            assertEquals(20, troll.getHp());
            assertFalse(troll.isFullHealth());
        }

        @Test
        @DisplayName("ne descend jamais sous 0 PV")
        void neverBelowZero() {
            assertEquals(30, troll.takeDamage(100));
            assertEquals(0, troll.getHp());
            assertFalse(troll.isAlive());
        }

        @Test
        @DisplayName("le bouclier absorbe tous les dégâts s'il est assez fort")
        void shieldAbsorbsAll() {
            troll.applyShield(10);

            assertEquals(0, troll.takeDamage(6));
            assertEquals(30, troll.getHp());
            assertEquals(4, troll.getShield());
        }

        @Test
        @DisplayName("le reste passe dans les PV quand le bouclier casse")
        void shieldBreaks() {
            troll.applyShield(5);

            assertEquals(3, troll.takeDamage(8));
            assertEquals(27, troll.getHp());
            assertEquals(0, troll.getShield());
        }

        @Test
        @DisplayName("un combattant K.O. perd ses effets")
        void knockedOutLosesEffects() {
            troll.addEffect(new ShrillCry(3, 2));
            troll.takeDamage(30);

            assertTrue(troll.getEffects().isEmpty());
        }

        @Test
        @DisplayName("un combattant K.O. ne perd plus de PV")
        void noDamageWhenKnockedOut() {
            troll.takeDamage(30);

            assertEquals(0, troll.takeDamage(5));
        }

        @Test
        @DisplayName("refuse des dégâts négatifs")
        void rejectsNegativeDamage() {
            assertThrows(IllegalArgumentException.class, () -> troll.takeDamage(-1));
        }
    }

    @Nested
    @DisplayName("Soin")
    class Heal {

        @Test
        @DisplayName("rend des PV et renvoie les PV rendus")
        void healsHp() {
            troll.takeDamage(10);

            assertEquals(4, troll.heal(4));
            assertEquals(24, troll.getHp());
        }

        @Test
        @DisplayName("ne dépasse pas les PV maximum")
        void cappedAtMax() {
            troll.takeDamage(5);

            assertEquals(5, troll.heal(20));
            assertEquals(30, troll.getHp());
        }

        @Test
        @DisplayName("ne soigne pas un combattant K.O.")
        void noHealWhenKnockedOut() {
            troll.takeDamage(30);

            assertEquals(0, troll.heal(10));
            assertEquals(0, troll.getHp());
        }

        @Test
        @DisplayName("refuse un soin négatif")
        void rejectsNegativeHeal() {
            assertThrows(IllegalArgumentException.class, () -> troll.heal(-1));
        }
    }

    @Nested
    @DisplayName("Bouclier")
    class Shield {

        @Test
        @DisplayName("garde le bouclier le plus fort")
        void keepsStrongest() {
            troll.applyShield(10);
            troll.applyShield(5);

            assertEquals(10, troll.getShield());

            troll.applyShield(12);

            assertEquals(12, troll.getShield());
        }

        @Test
        @DisplayName("se retire avec clearShield")
        void clearsShield() {
            troll.applyShield(10);
            troll.clearShield();

            assertEquals(0, troll.getShield());
        }

        @Test
        @DisplayName("ne s'applique pas sur un combattant K.O.")
        void noShieldWhenKnockedOut() {
            troll.takeDamage(30);
            troll.applyShield(10);

            assertEquals(0, troll.getShield());
        }

        @Test
        @DisplayName("refuse un bouclier négatif")
        void rejectsNegativeShield() {
            assertThrows(IllegalArgumentException.class, () -> troll.applyShield(-1));
        }
    }

    @Nested
    @DisplayName("Effets")
    class Effects {

        @Test
        @DisplayName("ajoute un effet")
        void addsEffect() {
            troll.addEffect(new FlamePrison(1));

            assertTrue(troll.hasEffect(FlamePrison.class));
            assertFalse(troll.hasEffect(ShrillCry.class));
        }

        @Test
        @DisplayName("un effet du même type remplace l'ancien")
        void sameTypeReplaces() {
            troll.addEffect(new ShrillCry(3, 2));
            troll.addEffect(new ShrillCry(5, 1));

            assertEquals(1, troll.getEffects().size());
            assertEquals(5, troll.modifyOutgoingDamage(10));
        }

        @Test
        @DisplayName("des effets différents se cumulent")
        void differentTypesStack() {
            troll.addEffect(new ShrillCry(3, 2));
            troll.addEffect(new FlamePrison(1));

            assertEquals(2, troll.getEffects().size());
        }

        @Test
        @DisplayName("n'ajoute pas d'effet sur un combattant K.O.")
        void noEffectWhenKnockedOut() {
            troll.takeDamage(30);
            troll.addEffect(new FlamePrison(1));

            assertTrue(troll.getEffects().isEmpty());
        }

        @Test
        @DisplayName("refuse un effet nul")
        void rejectsNullEffect() {
            assertThrows(NullPointerException.class, () -> troll.addEffect(null));
        }

        @Test
        @DisplayName("la liste des effets ne peut pas être modifiée de l'extérieur")
        void effectsListIsReadOnly() {
            List<StatusEffect> effects = troll.getEffects();

            assertThrows(UnsupportedOperationException.class, () -> effects.add(new FlamePrison(1)));
        }
    }

    @Nested
    @DisplayName("Action et dégâts infligés")
    class Acting {

        @Test
        @DisplayName("peut agir par défaut")
        void canActByDefault() {
            assertTrue(troll.canAct());
        }

        @Test
        @DisplayName("ne peut pas agir s'il est K.O.")
        void cannotActWhenKnockedOut() {
            troll.takeDamage(30);

            assertFalse(troll.canAct());
        }

        @Test
        @DisplayName("ne peut pas agir s'il est en prison")
        void cannotActInPrison() {
            troll.addEffect(new FlamePrison(1));

            assertFalse(troll.canAct());
        }

        @Test
        @DisplayName("inflige ses dégâts normaux sans effet")
        void normalDamageWithoutEffect() {
            assertEquals(10, troll.modifyOutgoingDamage(10));
        }

        @Test
        @DisplayName("refuse des dégâts de base négatifs")
        void rejectsNegativeBaseDamage() {
            assertThrows(IllegalArgumentException.class, () -> troll.modifyOutgoingDamage(-1));
        }
    }

    @Nested
    @DisplayName("Fin de tour")
    class EndTurn {

        @Test
        @DisplayName("retire le bouclier")
        void removesShield() {
            troll.applyShield(10);
            troll.endTurn();

            assertEquals(0, troll.getShield());
        }

        @Test
        @DisplayName("déclenche les effets")
        void triggersEffects() {
            troll.takeDamage(10);
            troll.addEffect(new SauceCascade(4, 2));
            troll.endTurn();

            assertEquals(24, troll.getHp());
        }

        @Test
        @DisplayName("retire les effets terminés et garde les autres")
        void removesOnlyExpiredEffects() {
            troll.addEffect(new FlamePrison(1));
            troll.addEffect(new ShrillCry(3, 2));
            troll.endTurn();

            assertFalse(troll.hasEffect(FlamePrison.class));
            assertTrue(troll.hasEffect(ShrillCry.class));
        }
    }

    @Nested
    @DisplayName("Réanimation et restauration")
    class Revive {

        @Test
        @DisplayName("réanime un combattant K.O.")
        void revivesKnockedOut() {
            troll.takeDamage(30);

            assertTrue(troll.revive(10));
            assertEquals(10, troll.getHp());
            assertTrue(troll.isAlive());
        }

        @Test
        @DisplayName("la réanimation ne dépasse pas les PV maximum")
        void reviveCappedAtMax() {
            troll.takeDamage(30);
            troll.revive(100);

            assertEquals(30, troll.getHp());
        }

        @Test
        @DisplayName("ne réanime pas un combattant en vie")
        void noReviveWhenAlive() {
            troll.takeDamage(10);

            assertFalse(troll.revive(10));
            assertEquals(20, troll.getHp());
        }

        @Test
        @DisplayName("refuse une réanimation à 0 PV ou moins")
        void rejectsInvalidRevive() {
            troll.takeDamage(30);

            assertThrows(IllegalArgumentException.class, () -> troll.revive(0));
        }

        @Test
        @DisplayName("restoreFully remet tout à neuf après un combat")
        void restoresFully() {
            troll.takeDamage(20);
            troll.applyShield(5);
            troll.addEffect(new ShrillCry(3, 2));
            troll.restoreFully();

            assertEquals(30, troll.getHp());
            assertEquals(0, troll.getShield());
            assertTrue(troll.getEffects().isEmpty());
        }
    }
}