package thek.view;

import java.io.InputStream;
import java.net.URL;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import thek.view.AnimationCatalog.Animation;

/** Charge les images et la police pixel une seule fois, et dessine sans lissage. */
public class PixelArt {

    /** Le nom de la police pixel « Press Start 2P » (licence SIL OFL, voir fonts/OFL.txt). */
    public static final String FONT_NAME = "Press Start 2P";

    private static final String FOLDER = "/thek/assets/";
    private static final String FONT_FILE = "/thek/fonts/PressStart2P-Regular.ttf";
    // Taille de la police au chargement : un multiple de 8 pour qu'elle reste nette
    private static final double SMALL = 8;

    // La police pixel est chargée une seule fois, quand la classe est chargée
    static {
        InputStream input = PixelArt.class.getResourceAsStream(FONT_FILE);
        if (input != null) {
            Font.loadFont(input, SMALL);
        }
    }

    private final Map<String, Image> images = new HashMap<>();

    /** Crée un cache d'images vide. */
    public PixelArt() {
    }

    /**
     * Donne une image, chargée au premier appel.
     * @param path le chemin dans le dossier assets, par exemple "menu/menu_title.png"
     * @return l'image
     * @throws IllegalArgumentException si l'image n'existe pas
     */
    public Image get(String path) {
        Image image = images.get(path);
        if (image == null) {
            URL url = PixelArt.class.getResource(FOLDER + path);
            if (url == null) {
                throw new IllegalArgumentException("Image introuvable : " + path);
            }
            image = new Image(url.toExternalForm());
            images.put(path, image);
        }
        return image;
    }

    /**
     * Dessine une image entière agrandie.
     * @param gc le pinceau
     * @param path le chemin de l'image dans le dossier assets
     * @param x le x du coin haut gauche, en pixels de l'écran
     * @param y le y du coin haut gauche, en pixels de l'écran
     * @param scale l'agrandissement, par exemple 5
     */
    public void draw(GraphicsContext gc, String path, double x, double y, double scale) {
        Image image = get(path);
        gc.setImageSmoothing(false);
        gc.drawImage(image, x, y, image.getWidth() * scale, image.getHeight() * scale);
    }

    /**
     * Dessine une image d'une animation agrandie.
     * @param gc le pinceau
     * @param animation l'animation
     * @param frame le numéro de l'image dans la bande
     * @param x le x du coin haut gauche, en pixels de l'écran
     * @param y le y du coin haut gauche, en pixels de l'écran
     * @param scale l'agrandissement, par exemple 4
     */
    public void drawFrame(GraphicsContext gc, Animation animation, int frame, double x,
            double y, double scale) {
        Image image = get(animation.file());
        int width = animation.width();
        int height = animation.height();
        gc.setImageSmoothing(false);
        // L'image numéro frame commence en x = frame * largeur dans la bande
        gc.drawImage(image, frame * width, 0, width, height, x, y, width * scale,
                height * scale);
    }

    /**
     * Dessine l'image en cours d'un perso, éventuellement à moitié transparente.
     * @param gc le pinceau
     * @param sprite le perso
     * @param scale l'agrandissement du décor, par exemple 4
     * @param alpha l'opacité, de 0 (invisible) à 1 (normal)
     */
    public void drawSprite(GraphicsContext gc, FighterSprite sprite, double scale,
            double alpha) {
        gc.setGlobalAlpha(alpha);
        drawFrame(gc, sprite.getAnimation(), sprite.currentFrame(),
                Formation.left(sprite) * scale, Formation.top(sprite) * scale, scale);
        gc.setGlobalAlpha(1);
    }

    /**
     * Donne la police pixel à une taille donnée.
     * @param size la taille : 8, 16, 24, 32 ou 48 pour rester nette
     * @return la police
     */
    public static Font font(double size) {
        return Font.font(FONT_NAME, size);
    }

    /**
     * Dessine des sprites visibles sans transparence : prisons, effets, projectiles.
     * @param gc le pinceau
     * @param list les sprites
     * @param scale l'agrandissement du décor, par exemple 4
     */
    public void drawSprites(GraphicsContext gc, Collection<FighterSprite> list, double scale) {
        for (FighterSprite sprite : list) {
            if (sprite.isVisible()) {
                drawSprite(gc, sprite, scale, 1);
            }
        }
    }

    /**
     * Dessine un texte en police pixel, avec une ombre noire pour qu'il se lise partout.
     * @param gc le pinceau
     * @param text le texte
     * @param x le x du point d'ancrage, en pixels de l'écran
     * @param y le y de la ligne de base, en pixels de l'écran
     * @param size la taille de la police, un multiple de 8
     * @param color la couleur du texte
     * @param alignment l'alignement autour de x
     */
    public void drawText(GraphicsContext gc, String text, double x, double y, double size,
            Color color, TextAlignment alignment) {
        gc.setFont(font(size));
        gc.setTextAlign(alignment);
        // L'ombre est décalée d'un pixel de la police (taille / 8)
        gc.setFill(Color.BLACK);
        gc.fillText(text, x + size / 8, y + size / 8);
        gc.setFill(color);
        gc.fillText(text, x, y);
    }
}