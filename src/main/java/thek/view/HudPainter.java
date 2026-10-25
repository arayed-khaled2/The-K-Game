package thek.view;

import java.util.List;
import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import thek.battle.Battle;
import thek.model.Combatant;
import thek.model.Hero;
import thek.view.TurnReplay.HeroState;

/** Dessine le HUD du combat : panneau des héros, PV des ennemis, flèches et textes. */
public class HudPainter {

    // La largeur et la hauteur d'une barre de PV ou de PC, en pixels de l'écran
    private static final double BAR_WIDTH = 120;
    private static final double BAR_HEIGHT = 8;
    private static final Color HP_COLOR = Color.rgb(80, 200, 80);
    private static final Color PC_COLOR = Color.rgb(70, 150, 240);
    private static final Color BAR_BACK = Color.rgb(60, 60, 60);
    private static final Color SHIELD_COLOR = Color.rgb(230, 230, 230);
    private static final Color PANEL_BACK = Color.rgb(20, 16, 28, 0.75);
    private static final Color PANEL_BORDER = Color.rgb(28, 24, 36);
    private static final Color YELLOW = Color.web("#FFE066");
    // Tailles de la police : des multiples de 8 pour qu'elle reste nette
    private static final double SMALL = 8;
    private static final double NAME_HEIGHT = 12;
    private static final double HUD_GAP = 4;
    private static final double ARROW_SIZE = 8;
    // Panneau des héros en haut à gauche, dans le ciel des 3 arènes (pixels de l'écran)
    private static final double PANEL_X = 16;
    private static final double PANEL_Y = 16;
    private static final double PANEL_WIDTH = 616;
    private static final double PANEL_PADDING = 12;
    private static final double LINE_HEIGHT = 36;
    // Colonnes du panneau, depuis son bord gauche : nom, barre de PV, barre de PC
    private static final double NAME_COLUMN = 16;
    private static final double HP_COLUMN = 216;
    private static final double PC_COLUMN = 432;

    private final PixelArt art;
    private final Battle battle;
    private final TurnReplay replay;
    private final ActionMenu menu;
    private final Map<Combatant, FighterSprite> sprites;
    private final Map<Combatant, String> names;
    private final double scale;

    /**
     * Prépare le HUD d'un combat.
     * @param art les images et la police
     * @param battle le combat, pour la liste des héros
     * @param replay le rejeu, pour les valeurs affichées et la phrase
     * @param menu le menu, pour le héros qui choisit et la cible visée
     * @param sprites le sprite de chaque perso
     * @param names le nom affiché de chaque perso
     * @param scale l'agrandissement du décor
     */
    public HudPainter(PixelArt art, Battle battle, TurnReplay replay, ActionMenu menu,
            Map<Combatant, FighterSprite> sprites, Map<Combatant, String> names, double scale) {
        this.art = art;
        this.battle = battle;
        this.replay = replay;
        this.menu = menu;
        this.sprites = sprites;
        this.names = names;
        this.scale = scale;
    }

    /**
     * Dessine les HUD avec leurs flèches, le panneau des héros, puis les deux textes.
     * @param gc le pinceau
     */
    public void draw(GraphicsContext gc) {
        for (Combatant fighter : sprites.keySet()) {
            if (sprites.get(fighter).isVisible()) {
                drawHud(gc, fighter);
            }
        }
        drawHeroPanel(gc);
        art.drawText(gc, "Tour " + replay.getShownTurn(), TheKApp.WIDTH - 16, 40, 24,
                Color.WHITE, TextAlignment.RIGHT);
        art.drawText(gc, replay.getSentence(), TheKApp.WIDTH / 2, TheKApp.HEIGHT - 24, 16,
                Color.WHITE, TextAlignment.CENTER);
    }

    // Le panneau des héros : nom jaune s'il choisit, gris avec « K.O. » s'il est K.O.
    private void drawHeroPanel(GraphicsContext gc) {
        List<Hero> heroes = battle.getHeroes();
        drawPanelBackground(gc, heroes.size());
        for (int i = 0; i < heroes.size(); i++) {
            Hero hero = heroes.get(i);
            // Pendant le rejeu (et après le dernier tour) : les valeurs du Step rejoué
            HeroState state = replay.heroState(hero);
            Color color = Color.WHITE;
            String note = state.effects();
            if (state.hp() == 0) {
                color = Color.GRAY;
                note = "K.O.";
            } else if (hero == menu.getCurrentHero()) {
                color = YELLOW;
            }
            drawHeroLine(gc, i, hero, state.hp(), state.pc(), state.shield(), note, color);
        }
    }

    // Le HUD d'un ennemi (les héros sont dans le panneau), puis la flèche : blanche sur la
    // cible visée, jaune sur le héros qui joue
    private void drawHud(GraphicsContext gc, Combatant fighter) {
        FighterSprite sprite = sprites.get(fighter);
        double top = Formation.headY(sprite) * scale;
        if (!(fighter instanceof Hero)) {
            top = drawEnemyHud(gc, names.get(fighter), sprite, replay.hpOf(fighter),
                    fighter.getMaxHp());
        }
        if (fighter == menu.getHovered()) {
            drawArrow(gc, sprite.getX() * scale, top - 2, Color.WHITE);
        } else if (fighter == menu.getCurrentHero()) {
            drawArrow(gc, sprite.getX() * scale, top - 2, YELLOW);
        }
    }

    // Une barre remplie selon value / max, avec un texte (par exemple « 12/20 ») à droite
    private void drawBar(GraphicsContext gc, double x, double y, int value, int max,
            Color color, String label) {
        gc.setFill(Color.BLACK);
        gc.fillRect(x - 2, y - 2, BAR_WIDTH + 4, BAR_HEIGHT + 4);
        gc.setFill(BAR_BACK);
        gc.fillRect(x, y, BAR_WIDTH, BAR_HEIGHT);
        gc.setFill(color);
        gc.fillRect(x, y, BAR_WIDTH * value / max, BAR_HEIGHT);
        art.drawText(gc, label, x + BAR_WIDTH + 8, y + BAR_HEIGHT, SMALL, Color.WHITE,
                TextAlignment.LEFT);
    }

    // Le bouclier : un morceau gris clair juste après les PV, dans la barre de PV
    private void drawShield(GraphicsContext gc, double x, double y, int hp, int shield, int max) {
        double start = BAR_WIDTH * hp / max;
        // Le morceau s'arrête au bout de la barre
        double width = Math.min(BAR_WIDTH * shield / max, BAR_WIDTH - start);
        gc.setFill(SHIELD_COLOR);
        gc.fillRect(x + start, y, width, BAR_HEIGHT);
    }

    // Le fond du panneau des héros : sombre, semi-transparent, bordure foncée
    private void drawPanelBackground(GraphicsContext gc, int lines) {
        double height = PANEL_PADDING + lines * LINE_HEIGHT;
        gc.setFill(PANEL_BACK);
        gc.fillRect(PANEL_X, PANEL_Y, PANEL_WIDTH, height);
        gc.setStroke(PANEL_BORDER);
        gc.setLineWidth(4);
        gc.strokeRect(PANEL_X, PANEL_Y, PANEL_WIDTH, height);
    }

    // La ligne d'un héros : nom, mot dessous (effet, « K.O. » ou rien), PV et bouclier, PC
    private void drawHeroLine(GraphicsContext gc, int index, Hero hero, int hp, int pc,
            int shield, String note, Color color) {
        double y = PANEL_Y + PANEL_PADDING + index * LINE_HEIGHT;
        double x = PANEL_X + NAME_COLUMN;
        art.drawText(gc, hero.getName(), x, y + 16, 16, color, TextAlignment.LEFT);
        art.drawText(gc, note, x, y + 28, SMALL, color, TextAlignment.LEFT);
        // Le bouclier : « +5 » après les PV et un morceau clair au bout de la barre
        String hpText = hp + "/" + hero.getMaxHp();
        if (shield > 0) {
            hpText = hpText + " +" + shield;
        }
        drawBar(gc, PANEL_X + HP_COLUMN, y + 4, hp, hero.getMaxHp(), HP_COLOR, hpText);
        drawShield(gc, PANEL_X + HP_COLUMN, y + 4, hp, shield, hero.getMaxHp());
        String pcText = pc + "/" + hero.getMaxPc();
        drawBar(gc, PANEL_X + PC_COLUMN, y + 4, pc, hero.getMaxPc(), PC_COLOR, pcText);
    }

    // Le HUD d'un ennemi juste au-dessus de sa tête : son nom, puis sa barre de PV ;
    // rend le y du haut du HUD, pour poser une flèche au-dessus
    private double drawEnemyHud(GraphicsContext gc, String name, FighterSprite sprite, int hp,
            int maxHp) {
        double x = sprite.getX() * scale - BAR_WIDTH / 2;
        double y = Formation.headY(sprite) * scale - HUD_GAP - NAME_HEIGHT - BAR_HEIGHT;
        art.drawText(gc, name, x, y + SMALL, SMALL, Color.WHITE, TextAlignment.LEFT);
        drawBar(gc, x, y + NAME_HEIGHT, hp, maxHp, HP_COLOR, hp + "/" + maxHp);
        return y;
    }

    // Une petite flèche qui pointe vers le bas, avec un contour noir : jaune pour le héros
    // qui joue, blanche pour la cible visée
    private void drawArrow(GraphicsContext gc, double centerX, double bottomY, Color color) {
        double[] xs = {centerX - ARROW_SIZE, centerX + ARROW_SIZE, centerX};
        double[] ys = {bottomY - ARROW_SIZE * 1.5, bottomY - ARROW_SIZE * 1.5, bottomY};
        gc.setFill(color);
        gc.fillPolygon(xs, ys, 3);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.5);
        gc.strokePolygon(xs, ys, 3);
    }
}