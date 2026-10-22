package thek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Dragon")
class DragonTest {

    private Dragon dragon;
    private Enemy mramen;
    private Enemy dritos;
    private List<Combatant> enemies;

    @BeforeEach
    void setUp() {
        dragon = new Dragon();
        mramen = new Enemy("Mramen", 35);
        dritos = new Enemy("Dritos", 20);
        enemies = List.of(mramen, dritos);
    }

    @Test
    @DisplayName("a 20 PV, 20 PC et quatre compétences non prioritaires")
    void hasStatsAndSkills() {
        assertEquals("Dragon", dragon.getName());
        assertEquals(20, dragon.getMaxPc());
        assertEquals(4, dragon.getSkills().size());
        for (Skill skill : dragon.getSkills()) {
            assertFalse(skill.isPriority());
        }
    }

    @Nested
    @DisplayName("Attaques sur un ennemi")
    class SingleTarget {

        @Test
        @DisplayName("Super attaque est gratuite, inflige 5 dégâts et marche à 0 PC")
        void superAttack() {
            Skill attack = dragon.getSkill("Super attaque");
            dragon.spendPc(20);

            assertTrue(attack.isReady(dragon, 1));
            attack.use(dragon, List.of(mramen), 1);
            assertEquals(30, mramen.getHp());
        }

        @Test
        @DisplayName("Sonicboom coûte 5 PC, inflige 10 dégâts puis attend 2 tours")
        void sonicboom() {
            Skill sonic = dragon.getSkill("Sonicboom");
            sonic.use(dragon, List.of(mramen), 1);

            assertEquals(15, dragon.getPc());
            assertEquals(25, mramen.getHp());
            dragon.endTurn();
            assertFalse(sonic.isReady(dragon, 2));
            dragon.endTurn();
            assertFalse(sonic.isReady(dragon, 3));
            dragon.endTurn();
            assertTrue(sonic.isReady(dragon, 4));
        }
    }

    @Nested
    @DisplayName("Attaques sur tous les ennemis")
    class AllTargets {

        @Test
        @DisplayName("Cri strident coûte 3 PC et réduit de 3 les dégâts ennemis pendant deux tours")
        void cryWeakensEnemies() {
            dragon.getSkill("Cri strident").use(dragon, enemies, 1);

            assertEquals(17, dragon.getPc());
            assertEquals(2, mramen.modifyOutgoingDamage(5));
            assertEquals(2, dritos.modifyOutgoingDamage(5));
            mramen.endTurn();
            assertEquals(2, mramen.modifyOutgoingDamage(5));
        }

        @Test
        @DisplayName("Mégaphone est indisponible avant le tour 3")
        void megaphoneLocked() {
            Skill megaphone = dragon.getSkill("Mégaphone");

            assertFalse(megaphone.isReady(dragon, 1));
            assertFalse(megaphone.isReady(dragon, 2));
            assertTrue(megaphone.isReady(dragon, 3));
        }

        @Test
        @DisplayName("Mégaphone coûte 10 PC et inflige 15 dégâts à tous les ennemis")
        void megaphoneHitsAll() {
            dragon.getSkill("Mégaphone").use(dragon, enemies, 3);

            assertEquals(10, dragon.getPc());
            assertEquals(20, mramen.getHp());
            assertEquals(5, dritos.getHp());
        }
    }
}