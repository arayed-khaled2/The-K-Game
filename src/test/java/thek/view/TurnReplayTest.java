package thek.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyFactory;
import thek.ai.EnemyUnit;
import thek.battle.Action;
import thek.battle.AttackAction;
import thek.battle.Battle;
import thek.battle.BattleListener;
import thek.model.Chef;
import thek.model.Combatant;
import thek.model.Dragon;
import thek.model.MadSorcerer;

@DisplayName("TurnReplay")
class TurnReplayTest {

    private final Chef chef = new Chef();
    private final MadSorcerer sorcerer = new MadSorcerer();
    private final Dragon dragon = new Dragon();
    private final EnemyUnit dritos = EnemyFactory.createDritos();
    private final Battle battle = new Battle(List.of(chef, sorcerer, dragon), List.of(dritos),
            new Random(1));
    private final Map<Combatant, String> names = new HashMap<>();
    private TurnReplay replay;
    // Ce que le combat a vraiment joué, et les PV du Dritos juste après chaque action
    private final List<Action> played = new ArrayList<>();
    private final List<Integer> dritosHp = new ArrayList<>();

    @BeforeEach
    void setUp() {
        replay = new TurnReplay(battle, names);
        // Inscrit après le rejeu : il voit chaque action au même moment que lui
        battle.addListener(new BattleListener() {
            @Override
            public void onActionExecuted(Action action) {
                played.add(action);
                dritosHp.add(dritos.enemy().getHp());
            }

            @Override
            public void onBattleEnded(boolean victory) {
                // Rien : le combat ne finit pas dans ces tests
            }
        });
        // Les trois héros attaquent le Dritos, qui choisit son coup avec son IA
        replay.recordTurn(() -> battle.playTurn(List.of(
                AttackAction.basic(chef, dritos.enemy()),
                AttackAction.basic(sorcerer, dritos.enemy()),
                AttackAction.basic(dragon, dritos.enemy()))));
    }

    @Test
    @DisplayName("note chaque action dans l'ordre du combat, puis la fin du tour")
    void stepsInOrder() {
        List<Action> replayed = new ArrayList<>();
        while (replay.nextStep(List.of())) {
            replayed.add(replay.getAction());
        }
        List<Action> expected = new ArrayList<>(played);
        expected.add(null);

        assertEquals(4, played.size());
        assertEquals(expected, replayed);
    }

    @Test
    @DisplayName("affiche les PV de la cible notés juste après chaque action")
    void targetHpAtTheRightMoment() {
        assertEquals(20, replay.hpOf(dritos.enemy()));
        for (int i = 0; i < played.size(); i++) {
            replay.nextStep(List.of());
            // Tant que le résultat n'est pas montré, l'écran garde les PV d'avant
            int before = replay.hpOf(dritos.enemy());

            replay.showResult(List.of());

            assertEquals(dritosHp.get(i), replay.hpOf(dritos.enemy()));
            if (played.get(i).getActor() != dritos.enemy()) {
                assertEquals(before - AttackAction.BASIC_DAMAGE, replay.hpOf(dritos.enemy()));
            }
        }
    }

    @Test
    @DisplayName("passe au Step suivant, avec sa phrase, jusqu'à la fin du tour")
    void nextStep() {
        assertTrue(replay.isReplaying());

        assertTrue(replay.nextStep(List.of()));
        assertEquals(played.get(0), replay.getAction());
        assertTrue(replay.getSentence().startsWith("Le "));
        for (int i = 1; i < played.size(); i++) {
            assertTrue(replay.nextStep(List.of()));
            assertEquals(played.get(i), replay.getAction());
        }
        assertTrue(replay.nextStep(List.of()));
        assertNull(replay.getAction());
        assertEquals("", replay.getSentence());

        assertFalse(replay.nextStep(List.of()));
        assertFalse(replay.isReplaying());
        assertEquals(2, replay.getShownTurn());
    }
}