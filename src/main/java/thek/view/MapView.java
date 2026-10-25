package thek.view;

import java.util.List;
import java.util.Objects;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import thek.core.GameState;
import thek.level.MapNode;
import thek.level.NodeState;

/** La carte : le fond, les trois nœuds et le pion de l'équipe devant le nœud disponible. */
public class MapView extends Pane {

    private static final double SCALE = 5;
    private static final int PAWN_SIZE = 16;
    // Cases des nœuds 1, 2 et 3 : coin haut gauche et taille, en pixels de l'image 320x180
    private static final int[] NODE_X = {96, 160, 256};
    private static final int[] NODE_Y = {112, 48, 64};
    private static final int[] NODE_SIZE = {16, 16, 32};
    private static final String[] NODE_IMAGE = {"noeud1", "noeud2", "boss"};

    private final GameState gameState;

    /**
     * Crée la carte.
     * @param gameState la partie, pour lire les nœuds et lancer un combat
     * @param art les images
     */
    public MapView(GameState gameState, PixelArt art) {
        this.gameState = Objects.requireNonNull(gameState, "gameState");
        Canvas canvas = new Canvas(TheKApp.WIDTH, TheKApp.HEIGHT);
        draw(canvas.getGraphicsContext2D(), art);
        canvas.setOnMouseClicked(this::mouseClicked);
        getChildren().add(canvas);
    }

    // La carte ne bouge pas : on la dessine une seule fois
    private void draw(GraphicsContext gc, PixelArt art) {
        art.draw(gc, "carte/carte_fond.png", 0, 0, SCALE);
        List<MapNode> nodes = gameState.getMap().getNodes();
        for (MapNode node : nodes) {
            int i = node.getId() - 1;
            String path = "carte/noeuds/" + NODE_IMAGE[i] + "_" + suffix(node.getState()) + ".png";
            art.draw(gc, path, NODE_X[i] * SCALE, NODE_Y[i] * SCALE, SCALE);
            if (node.isAvailable()) {
                // Le pion est posé à gauche du nœud, sur la route
                double pawnX = NODE_X[i] - PAWN_SIZE;
                double pawnY = NODE_Y[i] + NODE_SIZE[i] - PAWN_SIZE;
                art.draw(gc, "carte/equipe_1.png", pawnX * SCALE, pawnY * SCALE, SCALE);
            }
        }
    }

    // Un clic sur un nœud disponible lance son combat
    private void mouseClicked(MouseEvent event) {
        double x = event.getX() / SCALE;
        double y = event.getY() / SCALE;
        for (MapNode node : gameState.getMap().getNodes()) {
            int i = node.getId() - 1;
            boolean inside = x >= NODE_X[i] && x < NODE_X[i] + NODE_SIZE[i]
                    && y >= NODE_Y[i] && y < NODE_Y[i] + NODE_SIZE[i];
            if (inside && node.isAvailable()) {
                gameState.startBattle(node.getId());
                return;
            }
        }
    }

    // La fin du nom de l'image selon l'état du nœud
    private static String suffix(NodeState state) {
        return switch (state) {
            case LOCKED -> "verrouille";
            case AVAILABLE -> "disponible";
            case COMPLETED -> "termine";
        };
    }
}