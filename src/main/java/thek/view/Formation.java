package thek.view;

/** Les places des persos dans l'arène et la taille de leur corps (sans JavaFX). */
public final class Formation {

    // Formation, en pixels du décor : x du centre, y des pieds
    // Les héros : Chef en haut, Sorcier en bas, Dragon devant
    private static final int[] HERO_X = {56, 56, 124};
    private static final int[] HERO_Y = {166, 222, 194};
    // Les ennemis : la place 1 est celle du boss (seul) ou du premier des trois
    private static final int[] ENEMY_X = {300, 360, 360};
    private static final int[] ENEMY_Y = {194, 166, 222};
    // Les deux Figlins invoqués par le Troll
    private static final int[] FIGLIN_X = {360, 360};
    private static final int[] FIGLIN_Y = {166, 222};
    // Coin du sprite 100x100 par rapport aux pieds
    private static final int SPRITE_LEFT = 50;
    private static final int SPRITE_TOP = 99;
    // Le Dragon vole : sa toile est posée autrement
    private static final int DRAGON_LEFT = 40;
    private static final int DRAGON_TOP = 76;

    // Classe utilitaire : on ne crée pas d'objet Formation
    private Formation() {
    }

    /**
     * Donne le x d'un héros.
     * @param index la place du héros, de 0 à 2
     * @return le x du centre, en pixels du décor
     */
    public static int heroX(int index) {
        return HERO_X[index];
    }

    /**
     * Donne le y d'un héros.
     * @param index la place du héros, de 0 à 2
     * @return le y des pieds, en pixels du décor
     */
    public static int heroY(int index) {
        return HERO_Y[index];
    }

    /**
     * Donne le x d'un ennemi.
     * @param slot la place de l'ennemi, de 0 à 2
     * @return le x du centre, en pixels du décor
     */
    public static int enemyX(int slot) {
        return ENEMY_X[slot];
    }

    /**
     * Donne le y d'un ennemi.
     * @param slot la place de l'ennemi, de 0 à 2
     * @return le y des pieds, en pixels du décor
     */
    public static int enemyY(int slot) {
        return ENEMY_Y[slot];
    }

    /**
     * Donne la place du premier ennemi.
     * @param count le nombre d'ennemis
     * @return 1 avec 2 ennemis (places ennemi2 et ennemi3), sinon 0
     */
    public static int firstEnemySlot(int count) {
        // Avec 2 ennemis, on prend les places ennemi2 et ennemi3
        int first = 0;
        if (count == 2) {
            first = 1;
        }
        return first;
    }

    /**
     * Donne le x d'un Figlin.
     * @param slot la place du Figlin, 0 ou 1
     * @return le x du centre, en pixels du décor
     */
    public static int figlinX(int slot) {
        return FIGLIN_X[slot];
    }

    /**
     * Donne le y d'un Figlin.
     * @param slot la place du Figlin, 0 ou 1
     * @return le y des pieds, en pixels du décor
     */
    public static int figlinY(int slot) {
        return FIGLIN_Y[slot];
    }

    /**
     * Donne le x du coin haut gauche de l'image en cours d'un sprite.
     * @param sprite le perso, l'effet ou le projectile
     * @return le x en pixels du décor
     */
    public static double left(FighterSprite sprite) {
        if (sprite.getPrefix().equals("dragon")) {
            return sprite.getX() - DRAGON_LEFT + sprite.getAnimation().offsetX();
        }
        return sprite.getX() - SPRITE_LEFT + sprite.getAnimation().offsetX();
    }

    /**
     * Donne le y du coin haut gauche de l'image en cours d'un sprite.
     * @param sprite le perso, l'effet ou le projectile
     * @return le y en pixels du décor
     */
    public static double top(FighterSprite sprite) {
        if (sprite.getPrefix().equals("dragon")) {
            return sprite.getY() - DRAGON_TOP + sprite.getAnimation().offsetY();
        }
        return sprite.getY() - SPRITE_TOP + sprite.getAnimation().offsetY();
    }

    /**
     * Donne le bord droit du corps d'un perso au repos.
     * @param sprite le perso
     * @return le x du bord droit, en pixels du décor
     */
    public static double bodyRight(FighterSprite sprite) {
        // Mesuré sur toutes les images de l'animation idle, dans la boîte 100x100
        int right = switch (sprite.getPrefix()) {
            case "chef" -> 66;
            case "sorcier" -> 70;
            case "dragon" -> 76;
            default -> 80;
        };
        if (sprite.getPrefix().equals("dragon")) {
            return sprite.getX() - DRAGON_LEFT + right;
        }
        return sprite.getX() - SPRITE_LEFT + right;
    }

    /**
     * Donne le haut de la tête d'un perso au repos.
     * @param sprite le perso
     * @return le y du haut de la tête, en pixels du décor
     */
    public static double headY(FighterSprite sprite) {
        // Mesuré sur toutes les images de l'animation idle (troll : phase 2, plus grand)
        int height = switch (sprite.getPrefix()) {
            case "chef" -> 57;
            case "sorcier" -> 56;
            case "dragon" -> 50;
            case "dritos" -> 23;
            case "figlin" -> 29;
            case "mramen" -> 36;
            case "troll" -> 64;
            default -> 60;
        };
        return sprite.getY() - height;
    }
}