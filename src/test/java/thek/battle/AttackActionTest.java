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
import org.junit.jupiter.api.Test;

import thek.ai.EnemyMove;
import thek.ai.EnemyUnit;
import thek.model.Enemy;
import thek.model.Hero;
import thek.model.ShrillCry;

@DisplayName("AttackAction")
class AttackActionTest {

    private Hero chef;
    private Enemy dritos;
    private Battle battle;

    @BeforeEach
    void setUp() {
        chef = TestTools.hero("Chef", 20);
        EnemyUnit unit = TestTools.enemy("Dritos", 20, EnemyMove.attack("Attaque", 3));
        dritos = unit.enemy();
        battle = new Battle(List.of(chef), List.of(unit), new Random(1));
    }

    @Test
    @DisplayName("l'attaque normale inflige 3 dégâts")
    void basicAttackDealsThree() {
        AttackAction.basic(chef, dritos).execute(battle);

        assertEquals(17, dritos.getHp());
    }

    @Test
    @DisplayName("le bouclier de la cible absorbe d'abord les dégâts")
    void shieldAbsorbsFirst() {
        dritos.applyShield(2);
        new AttackAction(chef, dritos, 5).execute(battle);

        assertEquals(17, dritos.getHp());
    }

    @Test
    @DisplayName("le Cri strident sur l'attaquant réduit ses dégâts")
    void shrillCryReducesDamage() {
        chef.addEffect(new ShrillCry(3, 1));
        new AttackAction(chef, dritos, 5).execute(battle);

        assertEquals(18, dritos.getHp());
    }

    @Test
    @DisplayName("est annulée si la cible est déjà morte")
    void cancelledWhenTargetIsDead() {
        AttackAction attack = AttackAction.basic(chef, dritos);
        assertFalse(attack.isCancelled());

        dritos.takeDamage(20);
        attack.execute(battle);

        assertTrue(attack.isCancelled());
        assertEquals(0, dritos.getHp());
    }

    @Test
    @DisplayName("n'est pas prioritaire et connaît son auteur")
    void notPriority() {
        AttackAction attack = AttackAction.basic(chef, dritos);

        assertFalse(attack.isPriority());
        assertSame(chef, attack.getActor());
        assertSame(dritos, attack.getTarget());
        assertEquals(3, attack.getDamage());
    }

    @Test
    @DisplayName("refuse des dégâts négatifs")
    void rejectsNegativeDamage() {
        assertThrows(IllegalArgumentException.class, () -> new AttackAction(chef, dritos, -1));
    }
}