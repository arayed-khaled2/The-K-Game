package thek.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.view.AnimationCatalog.Animation;

@DisplayName("AnimationCatalog")
class AnimationCatalogTest {

    private final AnimationCatalog catalog = new AnimationCatalog();

    @Nested
    @DisplayName("Lecture de animations.txt")
    class Reading {

        @Test
        @DisplayName("chef_idle a 4 images de 100x100 sans décalage")
        void chefIdle() {
            Animation idle = catalog.get("chef_idle");

            assertEquals(4, idle.frames());
            assertEquals(100, idle.width());
            assertEquals(100, idle.height());
            assertEquals(0, idle.offsetX());
            assertEquals(0, idle.offsetY());
            assertEquals("sprites/chef/chef_idle.png", idle.file());
        }

        @Test
        @DisplayName("dragon_spawn fait 250x250 avec un décalage -86;-108")
        void dragonSpawn() {
            Animation spawn = catalog.get("dragon_spawn");

            assertEquals(250, spawn.width());
            assertEquals(250, spawn.height());
            assertEquals(-86, spawn.offsetX());
            assertEquals(-108, spawn.offsetY());
        }

        @Test
        @DisplayName("lit une durée par image et calcule la durée totale")
        void durations() {
            Animation idle = catalog.get("chef_idle");

            assertEquals(4, idle.durations().length);
            assertEquals(250, idle.durations()[0]);
            assertEquals(900, idle.totalDuration());
        }
    }

    @Nested
    @DisplayName("Recherche")
    class Search {

        @Test
        @DisplayName("has dit si une animation existe")
        void has() {
            assertTrue(catalog.has("troll_p2_summon"));
            assertFalse(catalog.has("chef_danse"));
        }

        @Test
        @DisplayName("un id inconnu lance une exception")
        void unknownId() {
            assertThrows(IllegalArgumentException.class, () -> catalog.get("chef_danse"));
        }
    }

    @Nested
    @DisplayName("Ressources")
    class Resources {

        // Vérifie qu'un fichier existe dans les ressources du jeu
        private void assertResource(String path) {
            assertNotNull(AnimationCatalogTest.class.getResource(path), "absent : " + path);
        }

        @Test
        @DisplayName("la police Press Start 2P et sa licence sont présentes")
        void pixelFont() {
            assertResource("/thek/fonts/PressStart2P-Regular.ttf");
            assertResource("/thek/fonts/OFL.txt");
        }

        @Test
        @DisplayName("les 4 calques des boutons du menu sont présents")
        void menuButtons() {
            assertResource("/thek/assets/menu/button_play.png");
            assertResource("/thek/assets/menu/button_play_hover.png");
            assertResource("/thek/assets/menu/button_quit.png");
            assertResource("/thek/assets/menu/button_quit_hover.png");
        }
    }
}