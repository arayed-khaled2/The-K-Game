package thek.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("FighterSprite")
class FighterSpriteTest {

    private static final AnimationCatalog CATALOG = new AnimationCatalog();

    // Durées tirées de animations.txt
    private static final long CHEF_SPAWN_MS = duration("chef_spawn");
    private static final long CHEF_ATTACK_MS = duration("chef_attack");
    private static final long CHEF_IDLE_MS = duration("chef_idle");

    private static long duration(String id) {
        return CATALOG.get(id).totalDuration();
    }

    // Un Chef déjà apparu, au repos
    private static FighterSprite restingChef() {
        FighterSprite chef = new FighterSprite(CATALOG, "chef", 56, 166, 0);
        chef.update(CHEF_SPAWN_MS);
        return chef;
    }

    @Nested
    @DisplayName("Apparition")
    class Spawn {

        @Test
        @DisplayName("invisible pendant son délai")
        void hiddenDuringDelay() {
            FighterSprite chef = new FighterSprite(CATALOG, "chef", 56, 166, 500);

            chef.update(499);

            assertFalse(chef.isVisible());
        }

        @Test
        @DisplayName("puis visible avec son animation d'apparition")
        void thenSpawns() {
            FighterSprite chef = new FighterSprite(CATALOG, "chef", 56, 166, 500);

            chef.update(500);

            assertTrue(chef.isVisible());
            assertTrue(chef.isPlayingOnce());
            assertEquals("chef_spawn", chef.getAnimation().id());
        }

        @Test
        @DisplayName("puis au repos à la fin de l'apparition")
        void thenIdle() {
            FighterSprite chef = new FighterSprite(CATALOG, "chef", 56, 166, 500);

            chef.update(500);
            chef.update(CHEF_SPAWN_MS);

            assertEquals("chef_idle", chef.getAnimation().id());
            assertFalse(chef.isPlayingOnce());
        }
    }

    @Nested
    @DisplayName("Animations")
    class Animations {

        @Test
        @DisplayName("une animation jouée une fois revient au repos")
        void playOnceThenIdle() {
            FighterSprite chef = restingChef();

            chef.play("chef_attack");
            chef.update(CHEF_ATTACK_MS - 1);
            assertEquals("chef_attack", chef.getAnimation().id());

            chef.update(1);
            assertEquals("chef_idle", chef.getAnimation().id());
        }

        @Test
        @DisplayName("l'image change au bon moment (250 ms puis 300 ms)")
        void frameChangesOnTime() {
            FighterSprite chef = restingChef();
            chef.play("chef_attack");

            chef.update(249);
            assertEquals(0, chef.currentFrame());
            chef.update(1);
            assertEquals(1, chef.currentFrame());
            chef.update(300);
            assertEquals(2, chef.currentFrame());
        }

        @Test
        @DisplayName("le repos tourne en boucle")
        void idleLoops() {
            FighterSprite chef = restingChef();

            chef.update(CHEF_IDLE_MS);

            assertEquals("chef_idle", chef.getAnimation().id());
            assertEquals(0, chef.currentFrame());
        }

        @Test
        @DisplayName("un ennemi vaincu disparaît après son animation")
        void hideAfterHit() {
            FighterSprite dritos = new FighterSprite(CATALOG, "dritos", 300, 194, 0);
            dritos.update(duration("dritos_spawn"));

            dritos.playThenHide("dritos_hit");
            dritos.update(duration("dritos_hit"));

            assertFalse(dritos.isVisible());
            assertFalse(dritos.isPlayingOnce());
        }

        @Test
        @DisplayName("le Troll change d'animation de repos en phase 2")
        void changeIdle() {
            FighterSprite troll = new FighterSprite(CATALOG, "troll", 300, 194, 0);
            troll.update(duration("troll_spawn"));

            troll.setIdle("troll_p2_idle");

            assertEquals("troll_p2_idle", troll.getAnimation().id());
        }
    }

    @Nested
    @DisplayName("Effets et projectiles")
    class EffectsAndProjectiles {

        @Test
        @DisplayName("un effet joué une fois disparaît à la fin")
        void effectDisappears() {
            FighterSprite effect = new FighterSprite(CATALOG, "fx_burgheal", 56, 166, false);
            long total = duration("fx_burgheal");

            effect.update(total - 1);
            assertTrue(effect.isVisible());
            assertTrue(effect.isPlayingOnce());

            effect.update(1);
            assertFalse(effect.isVisible());
        }

        @Test
        @DisplayName("un effet en boucle reste affiché")
        void loopingEffectStays() {
            FighterSprite prison = new FighterSprite(CATALOG, "fx_prison", 300, 194, true);

            prison.update(duration("fx_prison") * 3);

            assertTrue(prison.isVisible());
            assertFalse(prison.isPlayingOnce());
        }

        @Test
        @DisplayName("un projectile arrive sur la cible après 300 ms")
        void projectileArrives() {
            FighterSprite jet = new FighterSprite(CATALOG, "fx_jet", 56, 222, true);
            jet.moveTo(300, 194, 300);

            jet.update(150);
            assertTrue(jet.isMoving());
            assertEquals(178, jet.getX());

            jet.update(150);
            assertFalse(jet.isMoving());
            assertEquals(300, jet.getX());
            assertEquals(194, jet.getY());
        }
    }
}