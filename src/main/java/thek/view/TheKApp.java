package thek.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import thek.core.GameListener;
import thek.core.GameScreen;
import thek.core.GameState;

/** La fenêtre du jeu : elle écoute GameState et affiche l'écran qui correspond. */
public class TheKApp extends Application implements GameListener {

    /** La largeur de la fenêtre, en pixels. */
    public static final double WIDTH = 1600;

    /** La hauteur de la fenêtre, en pixels. */
    public static final double HEIGHT = 900;

    private static final String STYLE = "/thek/style.css";

    private GameState gameState;
    private PixelArt art;
    private AnimationCatalog catalog;
    private Scene scene;
    // Le combat affiché, null sur les autres écrans
    private BattleView battleView;

    /** Crée l'application ; JavaFX appelle ensuite start. */
    public TheKApp() {
    }

    @Override
    public void start(Stage stage) {
        gameState = new GameState();
        gameState.addListener(this);
        art = new PixelArt();
        catalog = new AnimationCatalog();
        scene = new Scene(new MenuView(gameState, art), WIDTH, HEIGHT, Color.BLACK);
        // Le style de tous les boutons, chargé une seule fois pour toute la partie
        scene.getStylesheets().add(TheKApp.class.getResource(STYLE).toExternalForm());
        stage.setTitle("The K");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    @Override
    public void onScreenChanged(GameScreen screen) {
        // playTurn change d'écran tout de suite : le combat finit d'abord ses animations
        if (battleView != null) {
            battleView.whenFinished(() -> show(screen));
        } else {
            show(screen);
        }
    }

    // Arrête le combat s'il y en a un, puis affiche le nouvel écran
    private void show(GameScreen screen) {
        if (battleView != null) {
            battleView.stop();
            battleView = null;
        }
        switch (screen) {
            case MENU -> scene.setRoot(new MenuView(gameState, art));
            case MAP -> scene.setRoot(new MapView(gameState, art));
            case BATTLE -> {
                battleView = new BattleView(gameState, art, catalog);
                scene.setRoot(battleView);
            }
            case VICTORY -> scene.setRoot(new EndView(gameState, art, true));
            case GAME_OVER -> scene.setRoot(new EndView(gameState, art, false));
        }
    }
}