package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Chef")
class ChefTest {

    private Chef chef;
    private Dragon dragon;
    private List<Combatant> team;

    @BeforeEach
    void setUp() {
        chef = new Chef();
        dragon = new Dragon();
        team = List.of(chef, dragon);
    }

    @Test
    @DisplayName("a 20 PV, 20 PC et trois compétences")
    void hasStatsAndSkills() {
        assertEquals("Chef", chef.getName());
        assertEquals(20, chef.getMaxHp());
        assertEquals(20, chef.getMaxPc());
        assertEquals(3, chef.getSkills().size());
    }

    @Nested
    @DisplayName("Cascade de sauce")
    class Cascade {

        @Test
        @DisplayName("coûte 4 PC et soigne l'équipe de 3 PV en fin de tour pendant 2 tours")
        void healsTeam() {
            dragon.takeDamage(10);
            chef.getSkill("Cascade de sauce").use(chef, team, 1);

            assertEquals(17, chef.getPc());
            dragon.endTurn();
            assertEquals(13, dragon.getHp());
            dragon.endTurn();
            assertEquals(16, dragon.getHp());
            dragon.endTurn();
            assertEquals(16, dragon.getHp());
        }

        @Test
        @DisplayName("ne peut pas être relancée tant qu'elle est active")
        void cannotStack() {
            Skill cascade = chef.getSkill("Cascade de sauce");
            cascade.use(chef, team, 1);
            chef.endTurn();
            dragon.endTurn();

            assertFalse(cascade.canUse(chef, team, 2));
            chef.endTurn();
            dragon.endTurn();
            assertTrue(cascade.canUse(chef, team, 3));
        }
    }

    @Nested
    @DisplayName("Burgheal")
    class Burgheal {

        @Test
        @DisplayName("coûte 7 PC et rend 15 PV à un allié")
        void healsAlly() {
            dragon.takeDamage(18);
            chef.getSkill("Burgheal").use(chef, List.of(dragon), 1);

            assertEquals(13, chef.getPc());
            assertEquals(17, dragon.getHp());
        }

        @Test
        @DisplayName("se relance un tour sur deux")
        void cooldown() {
            Skill burgheal = chef.getSkill("Burgheal");
            burgheal.use(chef, List.of(chef), 1);
            chef.endTurn();

            assertFalse(burgheal.isReady(chef, 2));
            chef.endTurn();
            assertTrue(burgheal.isReady(chef, 3));
        }
    }

    @Nested
    @DisplayName("Réanimation céleste")
    class Revive {

        @Test
        @DisplayName("coûte 10 PC et relève un allié mort avec tous ses PV")
        void bringsBackAlly() {
            dragon.takeDamage(20);
            chef.getSkill("Réanimation céleste").use(chef, List.of(dragon), 1);

            assertEquals(10, chef.getPc());
            assertEquals(20, dragon.getHp());
        }

        @Test
        @DisplayName("ne vise pas un allié vivant et est prioritaire")
        void rules() {
            Skill revive = chef.getSkill("Réanimation céleste");

            assertFalse(revive.canUse(chef, List.of(dragon), 1));
            assertTrue(revive.isPriority());
            assertEquals(3, revive.getCooldown());
        }
    }
}