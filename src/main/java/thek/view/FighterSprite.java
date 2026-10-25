package thek.view;

import java.util.Objects;

import thek.view.AnimationCatalog.Animation;

/** Un perso, un effet ou un projectile à l'écran : son animation en cours (sans JavaFX). */
public class FighterSprite {

    private final AnimationCatalog catalog;
    private final String prefix;
    private double x;
    private double y;
    private Animation idle;
    private Animation current;
    private long elapsed;
    private long delay;
    private boolean hideAtEnd;
    private boolean hidden;
    // Déplacement en ligne droite (projectile)
    private double fromX;
    private double fromY;
    private double toX;
    private double toY;
    private long moveTime;
    private long moveElapsed;

    /**
     * Crée un perso qui apparaîtra après un délai, avec son animation d'apparition.
     * @param catalog les animations
     * @param prefix le début des ids d'animation, par exemple "chef"
     * @param x le x du centre, en pixels du décor
     * @param y le y des pieds, en pixels du décor
     * @param delayMs le temps avant d'apparaître, en millisecondes
     */
    public FighterSprite(AnimationCatalog catalog, String prefix, double x, double y,
            long delayMs) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.prefix = Objects.requireNonNull(prefix, "prefix");
        this.x = x;
        this.y = y;
        this.idle = catalog.get(prefix + "_idle");
        this.current = catalog.get(prefix + "_spawn");
        this.delay = delayMs;
    }

    /**
     * Crée un effet ou un projectile, visible tout de suite.
     * @param catalog les animations
     * @param animationId l'id de l'animation, par exemple "fx_burgheal"
     * @param x le x du centre, en pixels du décor
     * @param y le y du bas, en pixels du décor
     * @param loop true pour jouer en boucle, false pour jouer une fois puis disparaître
     */
    public FighterSprite(AnimationCatalog catalog, String animationId, double x, double y,
            boolean loop) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.prefix = "";
        this.x = x;
        this.y = y;
        this.idle = catalog.get(animationId);
        this.current = idle;
        this.hideAtEnd = !loop;
    }

    /**
     * Fait avancer le sprite en ligne droite jusqu'à un point.
     * @param targetX le x d'arrivée, en pixels du décor
     * @param targetY le y d'arrivée, en pixels du décor
     * @param durationMs la durée du trajet, en millisecondes
     */
    public void moveTo(double targetX, double targetY, long durationMs) {
        fromX = x;
        fromY = y;
        toX = targetX;
        toY = targetY;
        moveTime = durationMs;
        moveElapsed = 0;
    }

    /** {@return true tant que le trajet de moveTo n'est pas fini} */
    public boolean isMoving() {
        return moveElapsed < moveTime;
    }

    /** {@return true pour un effet fini ou un projectile arrivé : on peut le retirer} */
    public boolean isDone() {
        return !isVisible() || !isMoving() && !isPlayingOnce();
    }

    /**
     * Joue une animation une fois, puis revient au repos (ou boucle si c'est le repos).
     * @param id l'id de l'animation, par exemple "chef_attack"
     */
    public void play(String id) {
        current = catalog.get(id);
        elapsed = 0;
        hideAtEnd = false;
    }

    /**
     * Joue une animation une fois, puis fait disparaître le perso (ennemi vaincu).
     * @param id l'id de l'animation, par exemple "dritos_hit"
     */
    public void playThenHide(String id) {
        play(id);
        hideAtEnd = true;
    }

    /**
     * Change l'animation de repos, par exemple quand le Troll passe en phase 2.
     * @param id l'id de la nouvelle animation de repos
     */
    public void setIdle(String id) {
        Animation next = catalog.get(id);
        if (next.id().equals(idle.id())) {
            return;
        }
        boolean resting = !isPlayingOnce();
        idle = next;
        if (resting) {
            current = idle;
            elapsed = 0;
        }
    }

    /**
     * Fait avancer le temps.
     * @param ms le temps écoulé depuis la dernière image, en millisecondes
     */
    public void update(long ms) {
        if (hidden) {
            return;
        }
        long time = ms;
        // Pendant le délai, le perso attend sans bouger
        if (delay > 0) {
            if (time < delay) {
                delay -= time;
                return;
            }
            time -= delay;
            delay = 0;
        }
        if (isMoving()) {
            moveElapsed = Math.min(moveElapsed + time, moveTime);
            double progress = (double) moveElapsed / moveTime;
            x = fromX + (toX - fromX) * progress;
            y = fromY + (toY - fromY) * progress;
        }
        elapsed += time;
        long total = current.totalDuration();
        if (elapsed < total) {
            return;
        }
        if (current.id().equals(idle.id()) && !hideAtEnd) {
            // Le repos tourne en boucle
            elapsed = elapsed % total;
            return;
        }
        // L'animation jouée une fois est finie
        if (hideAtEnd) {
            hidden = true;
            return;
        }
        elapsed = (elapsed - total) % idle.totalDuration();
        current = idle;
    }

    /** {@return le numéro de l'image à dessiner dans l'animation en cours} */
    public int currentFrame() {
        long time = elapsed;
        int[] durations = current.durations();
        for (int i = 0; i < durations.length; i++) {
            if (time < durations[i]) {
                return i;
            }
            time -= durations[i];
        }
        return durations.length - 1;
    }

    /** {@return true si une animation non répétée est en cours (apparition comprise)} */
    public boolean isPlayingOnce() {
        return !hidden && (hideAtEnd || !current.id().equals(idle.id()));
    }

    /** {@return true si le perso est à l'écran : délai fini et pas disparu} */
    public boolean isVisible() {
        return delay <= 0 && !hidden;
    }

    /** {@return l'animation en cours} */
    public Animation getAnimation() {
        return current;
    }

    /** {@return le début des ids d'animation, par exemple "chef" ("" pour un effet)} */
    public String getPrefix() {
        return prefix;
    }

    /** {@return le x du centre, en pixels du décor} */
    public double getX() {
        return x;
    }

    /** {@return le y des pieds, en pixels du décor} */
    public double getY() {
        return y;
    }
}