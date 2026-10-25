package thek.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Formation")
class FormationTest {

    private static final AnimationCatalog CATALOG = new AnimationCatalog();

    // Un Chef déjà apparu, au repos
    private static FighterSprite restingChef() {
        FighterSprite chef = new FighterSprite(CATALOG, "chef", 56, 166, 0);
        chef.update(CATALOG.get("chef_spawn").totalDuration());
        return chef;
    }

    @Nested
    @DisplayName("Emplacements")
    class Slots {

        @Test
        @DisplayName("les héros : Chef (56, 166), Sorcier (56, 222), Dragon (124, 194)")
        void heroes() {
            assertEquals(56, Formation.heroX(0));
            assertEquals(166, Formation.heroY(0));
            assertEquals(56, Formation.heroX(1));
            assertEquals(222, Formation.heroY(1));
            assertEquals(124, Formation.heroX(2));
            assertEquals(194, Formation.heroY(2));
        }

        @Test
        @DisplayName("les ennemis : boss (300, 194), puis (360, 166) et (360, 222)")
        void enemies() {
            assertEquals(300, Formation.enemyX(0));
            assertEquals(194, Formation.enemyY(0));
            assertEquals(360, Formation.enemyX(1));
            assertEquals(166, Formation.enemyY(1));
            assertEquals(360, Formation.enemyX(2));
            assertEquals(222, Formation.enemyY(2));
        }

        @Test
        @DisplayName("seul ou à trois, on part de la place 1 ; à deux, de la place 2")
        void firstEnemySlot() {
            assertEquals(0, Formation.firstEnemySlot(1));
            assertEquals(1, Formation.firstEnemySlot(2));
            assertEquals(0, Formation.firstEnemySlot(3));
        }

        @Test
        @DisplayName("les Figlins : (360, 166) et (360, 222)")
        void figlins() {
            assertEquals(360, Formation.figlinX(0));
            assertEquals(166, Formation.figlinY(0));
            assertEquals(360, Formation.figlinX(1));
            assertEquals(222, Formation.figlinY(1));
        }
    }

    @Nested
    @DisplayName("Position du sprite")
    class SpritePosition {

        @Test
        @DisplayName("un sprite 100x100 est posé en (x - 50, y - 99)")
        void normalSprite() {
            FighterSprite chef = restingChef();

            assertEquals(6, Formation.left(chef));
            assertEquals(67, Formation.top(chef));
        }

        @Test
        @DisplayName("le Dragon vole : (x - 40, y - 76), plus -86;-108 pendant son apparition")
        void dragonSprite() {
            FighterSprite dragon = new FighterSprite(CATALOG, "dragon", 124, 194, 0);

            assertEquals(124 - 40 - 86, Formation.left(dragon));
            assertEquals(194 - 76 - 108, Formation.top(dragon));
            dragon.update(CATALOG.get("dragon_spawn").totalDuration());
            assertEquals(124 - 40, Formation.left(dragon));
            assertEquals(194 - 76, Formation.top(dragon));
        }

        @Test
        @DisplayName("la tête et le bord droit du corps, mesurés sur l'animation idle")
        void headAndBody() {
            FighterSprite chef = restingChef();
            FighterSprite dragon = new FighterSprite(CATALOG, "dragon", 124, 194, 0);

            assertEquals(166 - 57, Formation.headY(chef));
            assertEquals(56 - 50 + 66, Formation.bodyRight(chef));
            assertEquals(194 - 50, Formation.headY(dragon));
            assertEquals(124 - 40 + 76, Formation.bodyRight(dragon));
        }
    }
}