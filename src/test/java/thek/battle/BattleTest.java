package thek.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyFactory;
import thek.ai.EnemyMove;
import thek.ai.EnemyUnit;
import thek.model.FlamePrison;
import thek.model.Hero;

@DisplayName("Battle")
class BattleTest {

    // Tirage fixé à 0,0 : la pièce tombe sur Rouge
    private static final double RED = 0.0;

    // Tirage fixé à 0,9 : la pièce tombe sur Bleu
    private static final double BLUE = 0.9;

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("commence au tour 1, sans gagnant")
        void startsAtTurnOne() {
            Battle battle = new Battle(List.of(TestTools.hero("Chef", 20)),
                    List.of(EnemyFactory.createDritos()), new Random(1));

            assertEquals(1, battle.getTurn());
            assertFalse(battle.isOver());
        }

        @Test
        @DisplayName("refuse un camp vide")
        void rejectsEmptySide() {
            List<Hero> heroes = List.of(TestTools.hero("Chef", 20));
            List<EnemyUnit> enemies = List.of(EnemyFactory.createDritos());

            assertThrows(IllegalArgumentException.class,
                    () -> new Battle(List.of(), enemies, new Random(1)));
            assertThrows(IllegalArgumentException.class,
                    () -> new Battle(heroes, List.of(), new Random(1)));
        }
    }

    @Nested
    @DisplayName("Ordre du tour")
    class TurnOrder {

        // Un héros à 3 PV contre un ennemi à 3 PV : le premier qui frappe gagne
        private final Hero chef = TestTools.hero("Chef", 3);
        private final EnemyUnit dritos = TestTools.enemy("Dritos", 3, EnemyMove.attack("Laser", 5));

        @Test
        @DisplayName("pièce Rouge : l'ennemi joue en premier")
        void redCoinEnemyFirst() {
            Battle battle = new Battle(List.of(chef), List.of(dritos), TestTools.fixedRandom(RED));

            Side side = battle.playTurn(List.of(AttackAction.basic(chef, dritos.enemy())));

            assertEquals(Side.RED, side);
            assertFalse(chef.isAlive());
            assertTrue(dritos.enemy().isAlive());
            assertTrue(battle.isDefeat());
        }

        @Test
        @DisplayName("pièce Bleue : le héros joue en premier")
        void blueCoinHeroFirst() {
            Battle battle = new Battle(List.of(chef), List.of(dritos), TestTools.fixedRandom(BLUE));

            Side side = battle.playTurn(List.of(AttackAction.basic(chef, dritos.enemy())));

            assertEquals(Side.BLUE, side);
            assertTrue(chef.isAlive());
            assertFalse(dritos.enemy().isAlive());
            assertTrue(battle.isVictory());
        }

        @Test
        @DisplayName("une action prioritaire passe avant la pièce")
        void priorityActionGoesFirst() {
            Battle battle = new Battle(List.of(chef), List.of(dritos), TestTools.fixedRandom(RED));

            // La Prison est posée avant que l'ennemi joue, même avec une pièce Rouge
            Action prison = TestTools.action(chef, true,
                    () -> dritos.enemy().addEffect(new FlamePrison(1)));
            battle.playTurn(List.of(prison));

            assertTrue(chef.isAlive());
            assertEquals(3, chef.getHp());
        }
    }

    @Nested
    @DisplayName("Fin de tour")
    class EndOfTurn {

        @Test
        @DisplayName("le bouclier protège pendant le tour puis disparaît")
        void shieldLastsOneTurn() {
            Hero chef = TestTools.hero("Chef", 20);
            EnemyUnit dritos = TestTools.enemy("Dritos", 20, EnemyMove.attack("Laser", 5));
            Battle battle = new Battle(List.of(chef), List.of(dritos), TestTools.fixedRandom(RED));

            chef.applyShield(10);
            battle.playTurn(List.of());

            assertEquals(20, chef.getHp());
            assertEquals(0, chef.getShield());
            assertEquals(2, battle.getTurn());
        }

        @Test
        @DisplayName("la Prison ne dure qu'un tour")
        void prisonLastsOneTurn() {
            Hero chef = TestTools.hero("Chef", 20);
            EnemyUnit dritos = TestTools.enemy("Dritos", 20, EnemyMove.attack("Laser", 5));
            Battle battle = new Battle(List.of(chef), List.of(dritos), TestTools.fixedRandom(RED));

            dritos.enemy().addEffect(new FlamePrison(1));
            battle.playTurn(List.of());
            assertEquals(20, chef.getHp());

            battle.playTurn(List.of());
            assertEquals(15, chef.getHp());
        }
    }

    @Nested
    @DisplayName("Actions des ennemis")
    class EnemyMoves {

        @Test
        @DisplayName("un ennemi peut se soigner pendant le tour")
        void enemyHeals() {
            Hero chef = TestTools.hero("Chef", 20);
            EnemyUnit dritos = TestTools.enemy("Dritos", 20, EnemyMove.healSelf("Soin", 3));
            dritos.enemy().takeDamage(5);
            Battle battle = new Battle(List.of(chef), List.of(dritos), TestTools.fixedRandom(RED));

            battle.playTurn(List.of());

            assertEquals(18, dritos.enemy().getHp());
        }

        @Test
        @DisplayName("le Troll peut invoquer un Figlin pendant le tour")
        void trollSummons() {
            Hero chef = TestTools.hero("Chef", 20);
            EnemyUnit troll = TestTools.enemy("Troll", 80, EnemyMove.summon("Invocation"));
            Battle battle = new Battle(List.of(chef), List.of(troll), TestTools.fixedRandom(RED));

            battle.playTurn(List.of());

            assertEquals(2, battle.getEnemies().size());
        }
    }

    @Nested
    @DisplayName("Prison de flammes et Troll")
    class TrollPrison {

        @Test
        @DisplayName("le Troll peut être emprisonné en phase 1, pas en phase 2")
        void trollImmuneInPhaseTwo() {
            EnemyUnit troll = EnemyFactory.createTroll();
            Battle battle = new Battle(List.of(TestTools.hero("Sorcier", 20)),
                    List.of(troll), new Random(1));

            assertTrue(battle.canBeImprisoned(troll.enemy()));

            troll.enemy().takeDamage(40);

            assertFalse(battle.canBeImprisoned(troll.enemy()));
        }

        @Test
        @DisplayName("les autres ennemis peuvent toujours être emprisonnés")
        void otherEnemiesCanBeImprisoned() {
            EnemyUnit mramen = EnemyFactory.createMramen();
            Battle battle = new Battle(List.of(TestTools.hero("Sorcier", 20)),
                    List.of(mramen), new Random(1));

            mramen.enemy().takeDamage(30);

            assertTrue(battle.canBeImprisoned(mramen.enemy()));
        }
    }

    @Nested
    @DisplayName("Fin du combat")
    class EndOfBattle {

        @Test
        @DisplayName("prévient les listeners de chaque action et de la victoire")
        void notifiesListeners() {
            Hero chef = TestTools.hero("Chef", 20);
            EnemyUnit dritos = TestTools.enemy("Dritos", 3, EnemyMove.attack("Laser", 5));
            Battle battle = new Battle(List.of(chef), List.of(dritos), TestTools.fixedRandom(BLUE));
            List<String> events = new ArrayList<>();

            battle.addListener(new BattleListener() {
                @Override
                public void onActionExecuted(Action action) {
                    events.add("action de " + action.getActor().getName());
                }

                @Override
                public void onBattleEnded(boolean victory) {
                    events.add("fin, victoire = " + victory);
                }
            });
            battle.playTurn(List.of(AttackAction.basic(chef, dritos.enemy())));

            assertEquals(List.of("action de Chef", "fin, victoire = true"), events);
        }

        @Test
        @DisplayName("une action annulée n'est pas annoncée aux listeners")
        void cancelledActionNotAnnounced() {
            Hero chef = TestTools.hero("Chef", 20);
            Hero dragon = TestTools.hero("Dragon", 20);
            EnemyUnit dritos = TestTools.enemy("Dritos", 3, EnemyMove.attack("Laser", 5));
            Battle battle = new Battle(List.of(chef, dragon), List.of(dritos),
                    TestTools.fixedRandom(BLUE));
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
            // Le Chef tue le Dritos : l'attaque du Dragon n'a plus de cible
            Action chefAttack = AttackAction.basic(chef, dritos.enemy());
            Action dragonAttack = AttackAction.basic(dragon, dritos.enemy());
            battle.playTurn(List.of(chefAttack, dragonAttack));

            assertEquals(List.of(chefAttack), executed);
        }

        @Test
        @DisplayName("refuse de jouer un tour quand le combat est fini")
        void noTurnAfterTheEnd() {
            Hero chef = TestTools.hero("Chef", 20);
            EnemyUnit dritos = TestTools.enemy("Dritos", 3, EnemyMove.attack("Laser", 5));
            Battle battle = new Battle(List.of(chef), List.of(dritos), TestTools.fixedRandom(BLUE));

            battle.playTurn(List.of(AttackAction.basic(chef, dritos.enemy())));

            assertThrows(IllegalStateException.class, () -> battle.playTurn(List.of()));
        }

        @Test
        @DisplayName("un vrai combat contre 3 Dritos finit toujours")
        void realBattleEnds() {
            List<Hero> heroes = List.of(TestTools.hero("Chef", 20),
                    TestTools.hero("Sorcier", 20), TestTools.hero("Dragon", 20));
            Battle battle = new Battle(heroes, EnemyFactory.createEncounter(1), new Random(42));

            while (!battle.isOver() && battle.getTurn() < 100) {
                battle.playTurn(basicAttacks(battle));
            }

            assertTrue(battle.isOver());
        }

        // Chaque héros vivant attaque le premier ennemi encore debout
        private List<Action> basicAttacks(Battle battle) {
            List<Action> actions = new ArrayList<>();
            for (Hero hero : battle.getHeroes()) {
                for (EnemyUnit unit : battle.getEnemies()) {
                    if (hero.isAlive() && unit.enemy().isAlive()) {
                        actions.add(AttackAction.basic(hero, unit.enemy()));
                        break;
                    }
                }
            }
            return actions;
        }
    }
}