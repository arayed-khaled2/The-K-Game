package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("MadSorcerer")
class MadSorcererTest {

    private MadSorcerer sorcerer;
    private Chef chef;
    private List<Combatant> team;
    private Enemy troll;

    @BeforeEach
    void setUp() {
        sorcerer = new MadSorcerer();
        chef = new Chef();
        team = List.of(sorcerer, chef);
        troll = new Enemy("Troll", 80);
    }

    @Test
    @DisplayName("a 20 PV, 20 PC et trois compétences prioritaires")
    void allSkillsArePriority() {
        assertEquals("Sorcier fou", sorcerer.getName());
        assertEquals(20, sorcerer.getMaxPc());
        assertEquals(3, sorcerer.getSkills().size());
        for (Skill skill : sorcerer.getSkills()) {
            assertTrue(skill.isPriority());
        }
    }

    @Nested
    @DisplayName("Boucliers")
    class Shields {

        @Test
        @DisplayName("Flamme ardente coûte 3 PC et donne un bouclier de 3 à toute l'équipe")
        void flameShieldsTeam() {
            sorcerer.getSkill("Flamme ardente").use(sorcerer, team, 1);

            assertEquals(17, sorcerer.getPc());
            assertEquals(3, sorcerer.getShield());
            assertEquals(3, chef.getShield());
        }

        @Test
        @DisplayName("Mur de flammes coûte 7 PC et donne un bouclier de 10 à un allié")
        void wallShieldsOneAlly() {
            sorcerer.getSkill("Mur de flammes").use(sorcerer, List.of(chef), 1);

            assertEquals(13, sorcerer.getPc());
            assertEquals(10, chef.getShield());
            assertEquals(0, sorcerer.getShield());
        }

        @Test
        @DisplayName("ne se cumulent pas : le Mur reste à 10 après une Flamme")
        void doNotStack() {
            sorcerer.getSkill("Mur de flammes").use(sorcerer, List.of(chef), 1);
            sorcerer.getSkill("Flamme ardente").use(sorcerer, team, 1);

            assertEquals(10, chef.getShield());
        }
    }

    @Nested
    @DisplayName("Prison de flammes")
    class Prison {

        @Test
        @DisplayName("coûte 10 PC et empêche l'ennemi d'agir pendant le tour")
        void stopsEnemy() {
            sorcerer.getSkill("Prison de flammes").use(sorcerer, List.of(troll), 1);

            assertEquals(10, sorcerer.getPc());
            assertFalse(troll.canAct());
            troll.endTurn();
            assertTrue(troll.canAct());
        }
    }
}