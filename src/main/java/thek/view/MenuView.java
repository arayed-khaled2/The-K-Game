package thek.view;

import java.util.Objects;

import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import thek.core.GameState;

/** Le menu principal : fond, titre et boutons dessinés (calques 320x180 agrandis x5). */
public class MenuView extends Pane {

    private static final double SCALE = 5;
    // Zones de clic des boutons, en pixels de l'image 320x180 (bords compris)
    private static final double BUTTON_LEFT = 116;
    private static final double BUTTON_RIGHT = 204;
    private static final double PLAY_TOP = 104;
    private static final double PLAY_BOTTOM = 123;
    private static final double QUIT_TOP = 132;
    private static final double QUIT_BOTTOM = 151;

    private final GameState gameState;
    private final PixelArt art;
    private final Canvas canvas = new Canvas(TheKApp.WIDTH, TheKApp.HEIGHT);

    /**
     * Crée le menu.
     * @param gameState la partie, pour lancer une nouvelle partie
     * @param art les images
     */
    public MenuView(GameState gameState, PixelArt art) {
        this.gameState = Objects.requireNonNull(gameState, "gameState");
        this.art = art;
        draw(false, false);
        canvas.setOnMouseMoved(this::mouseMoved);
        canvas.setOnMouseClicked(this::mouseClicked);
        getChildren().add(canvas);
    }

    // Survol : version _hover du bouton et curseur main
    private void mouseMoved(MouseEvent event) {
        boolean onPlay = isOn(event, PLAY_TOP, PLAY_BOTTOM);
        boolean onQuit = isOn(event, QUIT_TOP, QUIT_BOTTOM);
        draw(onPlay, onQuit);
        if (onPlay || onQuit) {
            canvas.setCursor(Cursor.HAND);
        } else {
            canvas.setCursor(Cursor.DEFAULT);
        }
    }

    // Un clic sur JOUER lance une partie, un clic sur QUITTER ferme le jeu
    private void mouseClicked(MouseEvent event) {
        if (isOn(event, PLAY_TOP, PLAY_BOTTOM)) {
            gameState.startNewGame();
        } else if (isOn(event, QUIT_TOP, QUIT_BOTTOM)) {
            Platform.exit();
        }
    }

    // Vrai si la souris est sur la zone d'un bouton (coordonnées de l'image 320x180)
    private static boolean isOn(MouseEvent event, double top, double bottom) {
        double x = event.getX() / SCALE;
        double y = event.getY() / SCALE;
        return x >= BUTTON_LEFT && x <= BUTTON_RIGHT && y >= top && y <= bottom;
    }

    // Chaque calque fait 320x180 et se pose en (0, 0), comme le fond
    private void draw(boolean playHover, boolean quitHover) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        art.draw(gc, "menu/menu_background.png", 0, 0, SCALE);
        art.draw(gc, "menu/menu_title.png", 0, 0, SCALE);
        if (playHover) {
            art.draw(gc, "menu/button_play_hover.png", 0, 0, SCALE);
        } else {
            art.draw(gc, "menu/button_play.png", 0, 0, SCALE);
        }
        if (quitHover) {
            art.draw(gc, "menu/button_quit_hover.png", 0, 0, SCALE);
        } else {
            art.draw(gc, "menu/button_quit.png", 0, 0, SCALE);
        }
    }
}