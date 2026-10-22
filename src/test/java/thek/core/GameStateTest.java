package thek.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyUnit;
import thek.battle.Action;
import thek.battle.AttackAction;
import thek.battle.Battle;
import thek.level.MapNode;
import thek.level.WorldMap;
import thek.model.Chef;
import thek.model.Dragon;
import thek.model.Enemy;
import thek.model.Hero;
import thek.model.MadSorcerer;

@DisplayName("GameState")
class GameStateTest {

    private final GameState game = new GameState(new Random(1));

    @Nested
    @DisplayName("Début")
    class Start {

        @Test
        @DisplayName("commence sur le menu")
        void startsOnMenu() {
            assertEquals(GameScreen.MENU, game.getScreen());
        }

        @Test
        @DisplayName("l'équipe a le Chef, le Sorcier et le Dragon")
        void teamHasThreeHeroes() {
            List<Hero> heroes = game.getHeroes();

            assertEquals(3, heroes.size());
            assertInstanceOf(Chef.class, heroes.get(0));
            assertInstanceOf(MadSorcerer.class, heroes.get(1));
            assertInstanceOf(Dragon.class, heroes.get(2));
        }

        @Test
        @DisplayName("pas de combat au départ")
        void noBattleAtStart() {
            assertNull(game.getBattle());
            assertNull(game.getCurrentNode());
        }
    }

    @Nested
    @DisplayName("Nouvelle partie")
    class NewGame {

        @Test
        @DisplayName("passe du menu à la carte")
        void goesFromMenuToMap() {
            game.startNewGame();

            assertEquals(GameScreen.MAP, game.getScreen());
        }

        @Test
        @DisplayName("la carte repart du nœud 1")
        void mapRestartsFromNodeOne() {
            // On gagne le nœud 1, puis on revient au menu pour relancer une partie
            game.startNewGame();
            game.startBattle(1);
            winBattle();
            game.backToMenu();

            game.startNewGame();

            WorldMap map = game.getMap();
            assertEquals(List.of(map.getNode(1)), map.getAvailableNodes());
            assertEquals(0, map.getCompletedCount());
        }

        @Test
        @DisplayName("prévient les listeners du changement d'écran")
        void notifiesListeners() {
            List<GameScreen> screens = new ArrayList<>();
            game.addListener(screens::add);

            game.startNewGame();

            assertEquals(List.of(GameScreen.MAP), screens);
        }
    }

    @Nested
    @DisplayName("Lancer un combat")
    class StartBattle {

        @Test
        @DisplayName("passe sur l'écran de combat avec les ennemis du nœud")
        void goesToBattleWithNodeEnemies() {
            game.startNewGame();

            game.startBattle(1);

            assertEquals(GameScreen.BATTLE, game.getScreen());
            assertSame(game.getMap().getNode(1), game.getCurrentNode());
            List<EnemyUnit> enemies = game.getBattle().getEnemies();
            assertEquals(3, enemies.size());
            for (EnemyUnit unit : enemies) {
                assertEquals("Dritos", unit.enemy().getName());
            }
            assertEquals(game.getHeroes(), game.getBattle().getHeroes());
        }

        @Test
        @DisplayName("refuse un nœud verrouillé")
        void rejectsLockedNode() {
            game.startNewGame();

            assertThrows(IllegalStateException.class, () -> game.startBattle(2));
            assertEquals(GameScreen.MAP, game.getScreen());
            assertNull(game.getBattle());
        }

        @Test
        @DisplayName("refuse de lancer un combat depuis le menu")
        void rejectsBattleFromMenu() {
            assertThrows(IllegalStateException.class, () -> game.startBattle(1));
            assertEquals(GameScreen.MENU, game.getScreen());
        }
    }

    @Nested
    @DisplayName("Victoire")
    class Victory {

        @Test
        @DisplayName("revient sur la carte et débloque le nœud suivant")
        void backToMapAndUnlocksNext() {
            game.startNewGame();
            game.startBattle(1);

            winBattle();

            WorldMap map = game.getMap();
            assertEquals(GameScreen.MAP, game.getScreen());
            assertTrue(map.getNode(1).isCompleted());
            assertEquals(List.of(map.getNode(2)), map.getAvailableNodes());
        }

        @Test
        @DisplayName("soigne toute l'équipe après la victoire")
        void healsTeamAfterVictory() {
            game.startNewGame();
            game.startBattle(1);
            // On abîme l'équipe pour être sûr qu'il y a quelque chose à soigner
            for (Hero hero : game.getHeroes()) {
                hero.takeDamage(2);
                hero.spendPc(5);
            }

            winBattle();

            for (Hero hero : game.getHeroes()) {
                assertTrue(hero.isFullHealth());
                assertEquals(hero.getMaxPc(), hero.getPc());
            }
        }

        @Test
        @DisplayName("garde le combat terminé pour l'affichage")
        void keepsFinishedBattle() {
            game.startNewGame();
            game.startBattle(1);
            Battle battle = game.getBattle();

            winBattle();

            assertSame(battle, game.getBattle());
            assertTrue(battle.isOver());
        }
    }

    @Nested
    @DisplayName("Défaite")
    class Defeat {

        @Test
        @DisplayName("passe en game over")
        void goesToGameOver() {
            game.startNewGame();
            game.startBattle(1);

            loseBattle();

            assertEquals(GameScreen.GAME_OVER, game.getScreen());
        }

        @Test
        @DisplayName("retry revient sur la carte, nœud toujours disponible, équipe soignée")
        void retryGoesBackToMap() {
            game.startNewGame();
            game.startBattle(1);
            loseBattle();

            game.retry();

            assertEquals(GameScreen.MAP, game.getScreen());
            assertTrue(game.getMap().getNode(1).isAvailable());
            assertNull(game.getBattle());
            for (Hero hero : game.getHeroes()) {
                assertTrue(hero.isAlive());
                assertTrue(hero.isFullHealth());
            }
        }

        @Test
        @DisplayName("refuse retry hors du game over")
        void rejectsRetryOutsideGameOver() {
            assertThrows(IllegalStateException.class, () -> game.retry());

            game.startNewGame();
            assertThrows(IllegalStateException.class, () -> game.retry());
            assertEquals(GameScreen.MAP, game.getScreen());
        }
    }

    @Nested
    @DisplayName("Fin de partie")
    class End {

        @Test
        @DisplayName("vaincre le Troll mène à l'écran de victoire")
        void beatingTrollLeadsToVictory() {
            game.startNewGame();
            for (int id = 1; id <= 3; id++) {
                game.startBattle(id);
                winBattle();
            }

            assertEquals(GameScreen.VICTORY, game.getScreen());
            assertTrue(game.getMap().isFinished());
        }

        @Test
        @DisplayName("une nouvelle partie après la victoire repart de zéro")
        void newGameAfterVictoryStartsOver() {
            game.startNewGame();
            for (int id = 1; id <= 3; id++) {
                game.startBattle(id);
                winBattle();
            }
            Hero oldChef = game.getHeroes().get(0);

            game.startNewGame();

            WorldMap map = game.getMap();
            assertEquals(GameScreen.MAP, game.getScreen());
            assertFalse(map.isFinished());
            assertEquals(List.of(map.getNode(1)), map.getAvailableNodes());
            assertNull(game.getBattle());
            assertNull(game.getCurrentNode());
            assertNotSame(oldChef, game.getHeroes().get(0));
        }
    }

    @Test
    @DisplayName("backToMenu fonctionne depuis n'importe quel écran")
    void backToMenuFromAnyScreen() {
        // Depuis le menu
        game.backToMenu();
        assertEquals(GameScreen.MENU, game.getScreen());

        // Depuis la carte
        game.startNewGame();
        game.backToMenu();
        assertEquals(GameScreen.MENU, game.getScreen());

        // Depuis un combat
        game.startNewGame();
        game.startBattle(1);
        game.backToMenu();
        assertEquals(GameScreen.MENU, game.getScreen());

        // Depuis le game over
        game.startNewGame();
        game.startBattle(1);
        loseBattle();
        game.backToMenu();
        assertEquals(GameScreen.MENU, game.getScreen());

        // Depuis l'écran de victoire
        game.startNewGame();
        for (int id = 1; id <= 3; id++) {
            game.startBattle(id);
            winBattle();
        }
        game.backToMenu();
        assertEquals(GameScreen.MENU, game.getScreen());
    }

    @Test
    @DisplayName("refuse de jouer un tour hors combat")
    void rejectsTurnOutsideBattle() {
        assertThrows(IllegalStateException.class, () -> game.playTurn(List.of()));

        game.startNewGame();
        assertThrows(IllegalStateException.class, () -> game.playTurn(List.of()));

        // Après une victoire, le combat est gardé mais on ne peut plus jouer
        game.startBattle(1);
        winBattle();
        assertThrows(IllegalStateException.class, () -> game.playTurn(List.of()));
    }

    // Ennemis à 1 PV, puis chaque héros vivant attaque le premier ennemi vivant
    private void winBattle() {
        Battle battle = game.getBattle();
        // Sans ça, les attaques de base ne suffisent jamais contre le Troll
        for (EnemyUnit unit : battle.getEnemies()) {
            unit.enemy().takeDamage(unit.enemy().getHp() - 1);
        }
        int turns = 0;
        while (!battle.isOver() && turns < 100) {
            Enemy target = null;
            for (EnemyUnit unit : battle.getEnemies()) {
                if (target == null && unit.enemy().isAlive()) {
                    target = unit.enemy();
                }
            }
            List<Action> actions = new ArrayList<>();
            for (Hero hero : battle.getHeroes()) {
                if (hero.isAlive()) {
                    actions.add(AttackAction.basic(hero, target));
                }
            }
            game.playTurn(actions);
            turns++;
        }
        assertTrue(battle.isVictory(), "Le combat du nœud "
                + game.getCurrentNode().getId() + " n'est pas gagné");
    }

    // Chaque héros passe à 1 PV, puis l'équipe ne fait rien jusqu'à la défaite
    private void loseBattle() {
        Battle battle = game.getBattle();
        for (Hero hero : game.getHeroes()) {
            hero.takeDamage(hero.getHp() - 1);
        }
        int turns = 0;
        while (!battle.isOver() && turns < 100) {
            game.playTurn(List.of());
            turns++;
        }
        assertTrue(battle.isDefeat(), "Le combat n'est pas perdu");
    }
}