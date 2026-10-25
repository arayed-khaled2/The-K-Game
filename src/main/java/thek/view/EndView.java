package thek.view;

import java.util.Objects;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import thek.core.GameState;

/** Les écrans de fin : fin de partie, ou « VICTOIRE ! » posé sur un combat gagné. */
public class EndView extends StackPane {

    private static final double SCALE = 5;
    private static final double SPACING = 24;
    private static final double BUTTON_WIDTH = 300;
    private static final double BUTTON_HEIGHT = 56;

    /**
     * Crée l'écran de fin.
     * @param gameState la partie, pour rejouer ou revenir au menu
     * @param art les images
     * @param victory true si le Troll est vaincu, false si l'équipe est K.O.
     */
    public EndView(GameState gameState, PixelArt art, boolean victory) {
        Objects.requireNonNull(gameState, "gameState");
        Canvas canvas = new Canvas(TheKApp.WIDTH, TheKApp.HEIGHT);
        art.draw(canvas.getGraphicsContext2D(), "menu/menu_background.png", 0, 0, SCALE);

        // Le style est dans style.css : .big-title, .victory-color, .defeat-color
        Label title = new Label();
        title.getStyleClass().add("big-title");
        VBox box = new VBox(SPACING, title);
        box.setAlignment(Pos.CENTER);
        if (victory) {
            title.setText("VICTOIRE");
            title.getStyleClass().add("victory-color");
            Button newGame = createButton("Nouvelle partie");
            newGame.setOnAction(event -> gameState.startNewGame());
            box.getChildren().add(newGame);
        } else {
            title.setText("GAME OVER");
            title.getStyleClass().add("defeat-color");
            Button retry = createButton("Réessayer");
            retry.setOnAction(event -> gameState.retry());
            box.getChildren().add(retry);
        }
        Button menu = createButton("Menu");
        menu.setOnAction(event -> gameState.backToMenu());
        box.getChildren().add(menu);
        getChildren().addAll(canvas, box);
    }

    /**
     * Crée l'écran posé sur un combat gagné qui n'est pas le dernier, caché au départ.
     * Son fond noir semi-transparent (.victory-screen) assombrit le combat en dessous.
     * @param onContinue l'action du bouton Continuer : le retour à la carte
     */
    public EndView(Runnable onContinue) {
        Label title = new Label("VICTOIRE !");
        title.getStyleClass().addAll("big-title", "victory-color");
        Label unlocked = new Label("Prochain niveau débloqué");
        unlocked.getStyleClass().add("subtitle");
        Button next = createButton("Continuer");
        next.setOnAction(event -> onContinue.run());
        VBox box = new VBox(SPACING, title, unlocked, next);
        box.setAlignment(Pos.CENTER);
        getChildren().add(box);
        getStyleClass().add("victory-screen");
        setPrefSize(TheKApp.WIDTH, TheKApp.HEIGHT);
        setVisible(false);
    }

    // Un bouton de la même taille que les autres (texte en 16 pour tous, dans style.css)
    private static Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        return button;
    }
}