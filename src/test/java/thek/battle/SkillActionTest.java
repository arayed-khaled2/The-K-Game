package thek.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyFactory;
import thek.ai.EnemyUnit;
import thek.model.BurghealSkill;
import thek.model.CelestialReviveSkill;
import thek.model.Enemy;
import thek.model.FlamePrison;
import thek.model.FlamePrisonSkill;
import thek.model.Hero;
import thek.model.SauceCascade;
import thek.model.SauceCascadeSkill;
import thek.model.ShrillCry;
import thek.model.ShrillCrySkill;

@DisplayName("SkillAction")
class SkillActionTest {

    private Hero chef;
    private Hero sorcier;
    private Hero dragon;
    private Enemy dritos;
    private Battle battle;

    @BeforeEach
    void setUp() {
        // Chaque héros de test a 20 PV et 20 PC
        chef = TestTools.hero("Chef", 20);
        sorcier = TestTools.hero("Sorcier", 20);
        dragon = TestTools.hero("Dragon", 20);
        EnemyUnit unit = EnemyFactory.createDritos();
        dritos = unit.enemy();
        battle = new Battle(List.of(chef, sorcier, dragon), List.of(unit), new Random(1));
    }

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("refuse une cible pour une compétence de groupe")
        void rejectsTargetForGroupSkill() {
            ShrillCrySkill cry = new ShrillCrySkill();

            assertThrows(IllegalArgumentException.class,
                    () -> new SkillAction(battle, chef, cry, dritos));
        }

        @Test
        @DisplayName("demande une cible pour une compétence à une seule cible")
        void requiresTargetForSingleSkill() {
            BurghealSkill burgheal = new BurghealSkill();

            assertThrows(IllegalArgumentException.class,
                    () -> new SkillAction(battle, chef, burgheal));
        }

        @Test
        @DisplayName("est prioritaire seulement si la compétence l'est")
        void priorityComesFromSkill() {
            SkillAction prison = new SkillAction(battle, sorcier, new FlamePrisonSkill(), dritos);
            SkillAction burgheal = new SkillAction(battle, chef, new BurghealSkill(), sorcier);

            assertTrue(prison.isPriority());
            assertFalse(burgheal.isPriority());
        }
    }

    @Nested
    @DisplayName("Une seule cible")
    class SingleTarget {

        @Test
        @DisplayName("Burgheal soigne la cible, coûte ses PC et lance la recharge")
        void burghealHealsAndCosts() {
            BurghealSkill burgheal = new BurghealSkill();
            sorcier.takeDamage(18);

            new SkillAction(battle, chef, burgheal, sorcier).execute(battle);

            assertEquals(17, sorcier.getHp());
            assertEquals(13, chef.getPc());
            assertTrue(burgheal.getTurnsLeft() > 0);
        }

        @Test
        @DisplayName("est annulée si l'allié à soigner est mort entre-temps")
        void cancelledWhenAllyIsDead() {
            SkillAction action = new SkillAction(battle, chef, new BurghealSkill(), sorcier);
            assertFalse(action.isCancelled());

            sorcier.takeDamage(20);
            action.execute(battle);

            assertTrue(action.isCancelled());
            assertEquals(20, chef.getPc());
        }

        @Test
        @DisplayName("est annulée si le héros n'a plus assez de PC")
        void cancelledWithoutEnoughPc() {
            sorcier.takeDamage(10);
            chef.spendPc(15);
            SkillAction action = new SkillAction(battle, chef, new BurghealSkill(), sorcier);

            action.execute(battle);

            assertTrue(action.isCancelled());
            assertEquals(10, sorcier.getHp());
            assertEquals(5, chef.getPc());
        }

        @Test
        @DisplayName("la Réanimation est annulée si l'allié est déjà debout")
        void reviveCancelledOnLivingAlly() {
            SkillAction action = new SkillAction(battle, chef, new CelestialReviveSkill(), sorcier);

            assertTrue(action.isCancelled());
        }

        @Test
        @DisplayName("la Réanimation relève un allié K.O.")
        void reviveRaisesFallenAlly() {
            sorcier.takeDamage(20);
            SkillAction action = new SkillAction(battle, chef, new CelestialReviveSkill(), sorcier);

            action.execute(battle);

            assertTrue(sorcier.isAlive());
            assertEquals(20, sorcier.getHp());
        }
    }

    @Nested
    @DisplayName("Groupe")
    class Group {

        @Test
        @DisplayName("la Cascade de sauce touche seulement les héros encore en vie")
        void sauceCascadeOnlyOnLivingHeroes() {
            dragon.takeDamage(20);

            new SkillAction(battle, chef, new SauceCascadeSkill()).execute(battle);

            assertTrue(chef.hasEffect(SauceCascade.class));
            assertTrue(sorcier.hasEffect(SauceCascade.class));
            assertFalse(dragon.hasEffect(SauceCascade.class));
        }

        @Test
        @DisplayName("la Cascade est annulée si elle est encore active")
        void sauceCascadeCancelledWhileActive() {
            new SkillAction(battle, chef, new SauceCascadeSkill()).execute(battle);

            SkillAction again = new SkillAction(battle, chef, new SauceCascadeSkill());

            assertTrue(again.isCancelled());
        }

        @Test
        @DisplayName("le Cri strident touche aussi un Figlin invoqué pendant le tour")
        void shrillCryHitsSummonedFiglin() {
            SkillAction cry = new SkillAction(battle, dragon, new ShrillCrySkill());

            // Le Figlin arrive après le choix de l'action, avant son exécution
            battle.summonFiglin();
            cry.execute(battle);

            assertEquals(2, battle.getEnemies().size());
            for (EnemyUnit unit : battle.getEnemies()) {
                assertTrue(unit.enemy().hasEffect(ShrillCry.class));
            }
        }
    }

    @Nested
    @DisplayName("Prison de flammes et Troll")
    class TrollPrison {

        private final EnemyUnit troll = EnemyFactory.createTroll();
        private final Hero mage = TestTools.hero("Sorcier", 20);
        private final Battle trollBattle = new Battle(List.of(mage), List.of(troll),
                new Random(1));

        @Test
        @DisplayName("enferme le Troll en phase 1")
        void imprisonsTrollInPhaseOne() {
            new SkillAction(trollBattle, mage, new FlamePrisonSkill(), troll.enemy())
                    .execute(trollBattle);

            assertTrue(troll.enemy().hasEffect(FlamePrison.class));
        }

        @Test
        @DisplayName("est annulée sur le Troll en phase 2, sans coûter de PC")
        void cancelledOnTrollInPhaseTwo() {
            troll.enemy().takeDamage(35);
            SkillAction prison = new SkillAction(trollBattle, mage, new FlamePrisonSkill(),
                    troll.enemy());

            prison.execute(trollBattle);

            assertTrue(prison.isCancelled());
            assertFalse(troll.enemy().hasEffect(FlamePrison.class));
            assertEquals(20, mage.getPc());
        }
    }

    @Nested
    @DisplayName("Dans un tour de combat")
    class InTurn {

        @Test
        @DisplayName("une compétence annulée n'est pas annoncée à l'écran")
        void cancelledSkillNotAnnounced() {
            List<Action> executed = new ArrayList<>();
            battle.addListener(new BattleListener() {
                @Override
                public void onActionExecuted(Action action) {
                    executed.add(action);
                }

                @Override
                public void onBattleEnded(boolean victory) {
                }
            });
            // Il reste 5 PC au Chef, Burgheal en coûte 7
            chef.spendPc(15);

            battle.playTurn(List.of(new SkillAction(battle, chef, new BurghealSkill(), sorcier)));

            // Seule l'action du Dritos est annoncée
            assertEquals(1, executed.size());
            for (Action action : executed) {
                assertFalse(action instanceof SkillAction);
            }
        }
    }
}
