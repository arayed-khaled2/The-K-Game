package thek.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyMove;
import thek.ai.EnemyUnit;
import thek.model.Hero;

@DisplayName("ItemAction")
class ItemActionTest {

    private Hero chef;
    private Hero dragon;
    private Battle battle;

    @BeforeEach
    void setUp() {
        chef = TestTools.hero("Chef", 20);
        dragon = TestTools.hero("Dragon", 20);
        EnemyUnit dritos = TestTools.enemy("Dritos", 20, EnemyMove.attack("Attaque", 3));
        battle = new Battle(List.of(chef, dragon), List.of(dritos), new Random(1));
    }

    @Nested
    @DisplayName("Potion de soin")
    class HealPotion {

        @Test
        @DisplayName("remet les PV de la cible au maximum")
        void healsToMax() {
            dragon.takeDamage(17);
            new ItemAction(chef, dragon, Potion.HEAL).execute(battle);

            assertEquals(20, dragon.getHp());
        }

        @Test
        @DisplayName("ne touche pas aux PC")
        void keepsPc() {
            dragon.spendPc(10);
            new ItemAction(chef, dragon, Potion.HEAL).execute(battle);

            assertEquals(10, dragon.getPc());
        }

        @Test
        @DisplayName("le héros peut se viser lui-même")
        void canTargetSelf() {
            chef.takeDamage(5);
            new ItemAction(chef, chef, Potion.HEAL).execute(battle);

            assertEquals(20, chef.getHp());
        }
    }

    @Nested
    @DisplayName("Potion de PC")
    class PcPotion {

        @Test
        @DisplayName("remet les PC de la cible au maximum")
        void restoresPcToMax() {
            dragon.spendPc(18);
            new ItemAction(chef, dragon, Potion.PC).execute(battle);

            assertEquals(20, dragon.getPc());
        }

        @Test
        @DisplayName("ne touche pas aux PV")
        void keepsHp() {
            dragon.takeDamage(8);
            new ItemAction(chef, dragon, Potion.PC).execute(battle);

            assertEquals(12, dragon.getHp());
        }
    }

    @Nested
    @DisplayName("Une seule utilisation par combat")
    class OncePerBattle {

        @Test
        @DisplayName("une potion utilisée n'est plus disponible")
        void potionIsUsedUp() {
            assertTrue(battle.isPotionAvailable(Potion.HEAL));

            new ItemAction(chef, dragon, Potion.HEAL).execute(battle);

            assertFalse(battle.isPotionAvailable(Potion.HEAL));
            assertTrue(battle.isPotionAvailable(Potion.PC));
        }

        @Test
        @DisplayName("la même potion ne fait plus rien la deuxième fois, même par un autre héros")
        void secondUseDoesNothing() {
            new ItemAction(chef, dragon, Potion.HEAL).execute(battle);
            chef.takeDamage(10);
            new ItemAction(dragon, chef, Potion.HEAL).execute(battle);

            assertEquals(10, chef.getHp());
        }

        @Test
        @DisplayName("Battle refuse d'utiliser deux fois la même potion")
        void battleRejectsSecondUse() {
            battle.usePotion(Potion.PC);

            assertThrows(IllegalStateException.class, () -> battle.usePotion(Potion.PC));
        }

        @Test
        @DisplayName("chaque nouveau combat rend les deux potions")
        void newBattleHasBothPotions() {
            battle.usePotion(Potion.HEAL);
            battle.usePotion(Potion.PC);
            EnemyUnit dritos = TestTools.enemy("Dritos", 20, EnemyMove.attack("Attaque", 3));
            Battle next = new Battle(List.of(chef, dragon), List.of(dritos), new Random(1));

            assertTrue(next.isPotionAvailable(Potion.HEAL));
            assertTrue(next.isPotionAvailable(Potion.PC));
        }

        @Test
        @DisplayName("compte comme l'action du héros pendant un tour complet")
        void worksDuringATurn() {
            dragon.takeDamage(15);
            battle.playTurn(List.of(new ItemAction(chef, dragon, Potion.HEAL)));

            assertFalse(battle.isPotionAvailable(Potion.HEAL));
            assertTrue(dragon.getHp() >= 17);
        }
    }

    @Nested
    @DisplayName("Héros K.O.")
    class KnockedOut {

        @Test
        @DisplayName("refuse de viser un héros K.O.")
        void rejectsKnockedOutTarget() {
            dragon.takeDamage(20);

            assertThrows(IllegalArgumentException.class,
                    () -> new ItemAction(chef, dragon, Potion.HEAL));
        }

        @Test
        @DisplayName("est annulée si la cible meurt avant, et la potion reste disponible")
        void cancelledIfTargetDiesBefore() {
            ItemAction potion = new ItemAction(chef, dragon, Potion.HEAL);
            dragon.takeDamage(20);
            potion.execute(battle);

            assertEquals(0, dragon.getHp());
            assertTrue(battle.isPotionAvailable(Potion.HEAL));
        }
    }

    @Test
    @DisplayName("n'est pas prioritaire et connaît son auteur, sa cible et sa potion")
    void notPriority() {
        ItemAction action = new ItemAction(chef, dragon, Potion.PC);

        assertFalse(action.isPriority());
        assertSame(chef, action.getActor());
        assertSame(dragon, action.getTarget());
        assertSame(Potion.PC, action.getPotion());
    }
}
