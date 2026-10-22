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

import thek.ai.EnemyFactory;
import thek.ai.EnemyMove;
import thek.ai.EnemyUnit;
import thek.model.Hero;
import thek.model.ShrillCry;

@DisplayName("EnemyAction")
class EnemyActionTest {

    private Hero chef;
    private EnemyUnit troll;
    private Battle battle;

    @BeforeEach
    void setUp() {
        chef = TestTools.hero("Chef", 20);
        troll = EnemyFactory.createTroll();
        battle = new Battle(List.of(chef), List.of(troll), new Random(1));
    }

    @Test
    @DisplayName("une attaque inflige ses dégâts au héros visé")
    void attackDamagesTarget() {
        new EnemyAction(troll, EnemyMove.attack("Attaque 1", 5), chef).execute(battle);

        assertEquals(15, chef.getHp());
    }

    @Test
    @DisplayName("le Cri strident réduit l'attaque : 22 devient 19")
    void shrillCryReducesEnemyAttack() {
        Hero dragon = TestTools.hero("Dragon", 30);
        troll.enemy().addEffect(new ShrillCry(3, 1));
        new EnemyAction(troll, EnemyMove.attack("Attaque 3", 22), dragon).execute(battle);

        assertEquals(11, dragon.getHp());
    }

    @Test
    @DisplayName("une attaque sur un héros mort est annulée")
    void cancelledWhenTargetIsDead() {
        EnemyAction attack = new EnemyAction(troll, EnemyMove.attack("Attaque 1", 5), chef);
        assertFalse(attack.isCancelled());

        chef.takeDamage(20);
        attack.execute(battle);

        assertTrue(attack.isCancelled());
        assertEquals(0, chef.getHp());
    }

    @Test
    @DisplayName("un soin ou une invocation n'est jamais annulé")
    void healAndSummonNeverCancelled() {
        EnemyAction heal = new EnemyAction(troll, EnemyMove.healSelf("Soin", 3), null);
        EnemyAction summon = new EnemyAction(troll, EnemyMove.summon("Invocation"), null);

        assertFalse(heal.isCancelled());
        assertFalse(summon.isCancelled());
    }

    @Test
    @DisplayName("un soin rend des PV à l'ennemi")
    void healSelf() {
        troll.enemy().takeDamage(10);
        new EnemyAction(troll, EnemyMove.healSelf("Soin", 3), null).execute(battle);

        assertEquals(63, troll.enemy().getHp());
    }

    @Test
    @DisplayName("une invocation ajoute un Figlin au combat")
    void summonAddsFiglin() {
        new EnemyAction(troll, EnemyMove.summon("Invocation"), null).execute(battle);

        assertEquals(2, battle.getEnemies().size());
        assertEquals("Figlin", battle.getEnemies().get(1).enemy().getName());
    }

    @Test
    @DisplayName("n'est pas prioritaire et a l'ennemi pour auteur")
    void notPriority() {
        EnemyAction action = new EnemyAction(troll, EnemyMove.summon("Invocation"), null);

        assertFalse(action.isPriority());
        assertSame(troll.enemy(), action.getActor());
    }

    @Test
    @DisplayName("refuse une attaque sans cible")
    void rejectsAttackWithoutTarget() {
        EnemyMove attack = EnemyMove.attack("Attaque 1", 5);

        assertThrows(IllegalArgumentException.class, () -> new EnemyAction(troll, attack, null));
    }
}