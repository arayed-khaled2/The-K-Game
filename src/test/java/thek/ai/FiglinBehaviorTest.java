package thek.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import thek.model.Enemy;

@DisplayName("FiglinBehavior")
class FiglinBehaviorTest {

    @Test
    @DisplayName("attaque toujours pour 3 dégâts")
    void alwaysAttacksForThree() {
        FiglinBehavior behavior = new FiglinBehavior();
        Enemy figlin = new Enemy("Figlin", 10);
        Random random = new Random(1);

        for (int i = 0; i < 100; i++) {
            EnemyMove move = behavior.chooseMove(figlin, List.of(), random);
            assertEquals(EnemyMove.attack("Attaque", 3), move);
        }
    }

    @Test
    @DisplayName("ne profite pas du bonus de phase 2 du Troll")
    void noTrollBonus() {
        Enemy troll = new Enemy("Troll de Voralf", 80);
        troll.takeDamage(40);
        Enemy figlin = new Enemy("Figlin", 10);

        EnemyMove move = new FiglinBehavior().chooseMove(figlin, List.of(troll), new Random(1));

        assertEquals(3, move.value());
    }
}