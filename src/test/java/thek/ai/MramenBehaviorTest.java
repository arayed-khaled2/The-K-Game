package thek.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import thek.model.Enemy;

@DisplayName("MramenBehavior")
class MramenBehaviorTest {

    private static final EnemyMove ATTACK_1 = EnemyMove.attack("Attaque 1", 3);
    private static final EnemyMove ATTACK_2 = EnemyMove.attack("Attaque 2", 5);
    private static final EnemyMove ATTACK_3 = EnemyMove.attack("Attaque 3", 10);

    private MramenBehavior behavior;
    private Enemy mramen;

    @BeforeEach
    void setUp() {
        behavior = new MramenBehavior();
        mramen = new Enemy("Mramen", 35);
    }

    // Raccourci : le Mramen choisit son coup avec un tirage fixé
    private EnemyMove choose(double roll) {
        return behavior.chooseMove(mramen, List.of(), FixedRandom.of(roll));
    }

    // Raccourci : premier coup d'un Mramen tout neuf, donc sans aucun blocage
    private EnemyMove firstMove(double roll) {
        return new MramenBehavior().chooseMove(mramen, List.of(), FixedRandom.of(roll));
    }

    @Test
    @DisplayName("choisit selon la roue 50 / 25 / 25")
    void followsTheWheel() {
        // Attaque 1 [0 ; 0,5[, Attaque 2 [0,5 ; 0,75[, Attaque 3 [0,75 ; 1[
        assertEquals(ATTACK_1, firstMove(0.0));
        assertEquals(ATTACK_2, firstMove(0.6));
        assertEquals(ATTACK_3, firstMove(0.9));
    }

    @Test
    @DisplayName("l'Attaque 1 n'est jamais bloquée")
    void attackOneNeverBlocked() {
        assertEquals(ATTACK_1, choose(0.0));
        assertEquals(ATTACK_1, choose(0.0));
    }

    @Test
    @DisplayName("l'Attaque 2 est bloquée au tour suivant")
    void attackTwoBlocked() {
        assertEquals(ATTACK_2, choose(0.6));

        // Roue restante : Attaque 1 (50) et Attaque 3 (25), 0,6 × 75 = 45 tombe sur l'Attaque 1
        assertEquals(ATTACK_1, choose(0.6));
    }

    @Test
    @DisplayName("l'Attaque 3 est bloquée au tour suivant")
    void attackThreeBlocked() {
        assertEquals(ATTACK_3, choose(0.9));

        // Roue restante : Attaque 1 (50) et Attaque 2 (25), 0,9 × 75 = 67,5 tombe sur l'Attaque 2
        assertEquals(ATTACK_2, choose(0.9));
    }

    @Test
    @DisplayName("une attaque bloquée redevient disponible après un tour")
    void availableAgainAfterOneTurn() {
        assertEquals(ATTACK_3, choose(0.9));
        assertEquals(ATTACK_1, choose(0.0));
        assertEquals(ATTACK_3, choose(0.9));
    }

    @Test
    @DisplayName("n'utilise jamais l'Attaque 2 ou 3 deux tours de suite")
    void neverTwiceInARow() {
        Random random = new Random(3);
        EnemyMove previous = null;

        for (int i = 0; i < 1000; i++) {
            EnemyMove move = behavior.chooseMove(mramen, List.of(), random);
            if (ATTACK_2.equals(previous) || ATTACK_3.equals(previous)) {
                assertNotEquals(previous, move);
            }
            previous = move;
        }
    }
}