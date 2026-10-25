package thek.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyFactory;
import thek.ai.EnemyUnit;
import thek.battle.Battle;
import thek.model.Chef;
import thek.model.Dragon;
import thek.model.MadSorcerer;
import thek.model.TargetType;

@DisplayName("TargetPicker")
class TargetPickerTest {

    private static final AnimationCatalog CATALOG = new AnimationCatalog();

    private final Chef chef = new Chef();
    private final MadSorcerer sorcerer = new MadSorcerer();
    private final Dragon dragon = new Dragon();
    private final EnemyUnit first = EnemyFactory.createDritos();
    private final EnemyUnit second = EnemyFactory.createDritos();
    private final EnemyUnit third = EnemyFactory.createDritos();
    private final Battle battle = new Battle(List.of(chef, sorcerer, dragon),
            List.of(first, second, third), new Random(1));

    @Nested
    @DisplayName("Cibles valides")
    class ValidTargets {

        @Test
        @DisplayName("une attaque vise les ennemis vivants")
        void attack() {
            second.enemy().takeDamage(100);

            assertEquals(List.of(first.enemy(), third.enemy()),
                    TargetPicker.validTargets(battle, TargetType.ENEMY, null));
        }

        @Test
        @DisplayName("un soin vise les alliés vivants")
        void heal() {
            sorcerer.takeDamage(100);

            assertEquals(List.of(chef, dragon),
                    TargetPicker.validTargets(battle, TargetType.ALLY, chef.getSkill("Burgheal")));
        }

        @Test
        @DisplayName("la Réanimation céleste vise les alliés K.O.")
        void revive() {
            sorcerer.takeDamage(100);
            TargetType type = chef.getSkill("Réanimation céleste").getTargetType();

            assertEquals(List.of(sorcerer), TargetPicker.validTargets(battle, type, null));
        }

        @Test
        @DisplayName("une compétence de groupe n'a aucune cible à choisir")
        void groupSkill() {
            assertTrue(TargetPicker.isGroup(chef.getSkill("Cascade de sauce").getTargetType()));
            assertTrue(TargetPicker.isGroup(dragon.getSkill("Cri strident").getTargetType()));
            assertFalse(TargetPicker.isGroup(TargetType.ENEMY));
            assertFalse(TargetPicker.isGroup(TargetType.ALLY));
            assertFalse(TargetPicker.isGroup(TargetType.FALLEN_ALLY));
        }
    }

    @Nested
    @DisplayName("Survol")
    class Hover {

        @Test
        @DisplayName("la zone de clic va du haut de la tête aux pieds")
        void clickZone() {
            FighterSprite chefSprite = new FighterSprite(CATALOG, "chef", 56, 166, 0);
            chefSprite.update(CATALOG.get("chef_spawn").totalDuration());

            assertTrue(TargetPicker.contains(chefSprite, 56, 160));
            assertTrue(TargetPicker.contains(chefSprite, 56 + 20, 166 - 57));
            assertFalse(TargetPicker.contains(chefSprite, 56, 100));
            assertFalse(TargetPicker.contains(chefSprite, 80, 160));
        }
    }
}