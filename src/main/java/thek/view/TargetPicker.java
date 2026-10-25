package thek.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import thek.ai.EnemyUnit;
import thek.battle.Action;
import thek.battle.Battle;
import thek.model.Combatant;
import thek.model.Enemy;
import thek.model.FlamePrisonSkill;
import thek.model.Hero;
import thek.model.Skill;
import thek.model.TargetType;

/** Le choix de la cible à la souris : main sur une cible valide, clic gauche, clic droit. */
public class TargetPicker {

    /** La demi-largeur de la zone de clic, en pixels du décor. */
    public static final double HALF_WIDTH = 20;

    private final Canvas canvas;
    private final Map<Combatant, FighterSprite> sprites;
    private final double scale;
    private final Runnable onCancel;
    private final Consumer<Action> onPicked;
    private final List<Combatant> targets = new ArrayList<>();
    // Fabrique l'action quand le joueur clique sur la cible
    private Function<Combatant, Action> pendingAction;
    // La souris sur le Canvas du combat (position en pixels du décor)
    private double mouseX;
    private double mouseY;

    /**
     * Écoute la souris sur le Canvas du combat.
     * @param canvas le Canvas du combat
     * @param sprites le sprite de chaque perso
     * @param scale l'agrandissement du décor
     * @param onCancel appelé au clic droit pendant le choix
     * @param onPicked reçoit l'action quand le joueur clique sur une cible
     */
    public TargetPicker(Canvas canvas, Map<Combatant, FighterSprite> sprites, double scale,
            Runnable onCancel, Consumer<Action> onPicked) {
        this.canvas = canvas;
        this.sprites = sprites;
        this.scale = scale;
        this.onCancel = onCancel;
        this.onPicked = onPicked;
        canvas.setOnMouseMoved(this::mouseMoved);
        canvas.setOnMouseClicked(this::mouseClicked);
    }

    /**
     * Commence le choix de la cible.
     * @param possible les cibles valides
     * @param action fabrique l'action avec la cible cliquée
     */
    public void start(List<Combatant> possible, Function<Combatant, Action> action) {
        targets.addAll(possible);
        pendingAction = action;
        updateCursor();
    }

    /** Oublie la cible : plus rien n'est cliquable. */
    public void clear() {
        targets.clear();
        updateCursor();
    }

    /** {@return la cible valide sous la souris, ou null} */
    public Combatant getHovered() {
        for (Combatant target : targets) {
            if (contains(sprites.get(target), mouseX, mouseY)) {
                return target;
            }
        }
        return null;
    }

    /**
     * Indique si un point du décor est sur un perso, du haut de la tête aux pieds.
     * @param sprite le perso
     * @param px le x du point, en pixels du décor
     * @param py le y du point, en pixels du décor
     * @return true si le point est dans la zone de clic
     */
    public static boolean contains(FighterSprite sprite, double px, double py) {
        return Math.abs(px - sprite.getX()) <= HALF_WIDTH && py >= Formation.headY(sprite)
                && py <= sprite.getY();
    }

    /**
     * Indique si une compétence vise tout un camp : elle n'a pas de cible à choisir.
     * @param type le type de cible de la compétence
     * @return true pour ALL_ALLIES et ALL_ENEMIES
     */
    public static boolean isGroup(TargetType type) {
        return type == TargetType.ALL_ALLIES || type == TargetType.ALL_ENEMIES;
    }

    /**
     * Donne les cibles possibles selon le type (sans JavaFX).
     * @param battle le combat en cours
     * @param type le type de cible
     * @param skill la compétence, pour la Prison de flammes (null sinon)
     * @return les ennemis vivants, les alliés vivants, ou les alliés K.O. (Réanimation)
     */
    public static List<Combatant> validTargets(Battle battle, TargetType type, Skill skill) {
        List<Combatant> list = new ArrayList<>();
        if (type == TargetType.ENEMY || type == TargetType.ALL_ENEMIES) {
            for (EnemyUnit unit : battle.getEnemies()) {
                Enemy enemy = unit.enemy();
                // Le Troll en phase 2 ne peut pas être emprisonné
                boolean blocked = skill instanceof FlamePrisonSkill
                        && !battle.canBeImprisoned(enemy);
                if (enemy.isAlive() && !blocked) {
                    list.add(enemy);
                }
            }
            return list;
        }
        // Un allié vivant, ou un allié K.O. pour la Réanimation céleste
        boolean wantAlive = type != TargetType.FALLEN_ALLY;
        for (Hero hero : battle.getHeroes()) {
            if (hero.isAlive() == wantAlive) {
                list.add(hero);
            }
        }
        return list;
    }

    // Retient la position de la souris, en pixels du décor
    private void mouseMoved(MouseEvent event) {
        mouseX = event.getX() / scale;
        mouseY = event.getY() / scale;
        updateCursor();
    }

    // Clic gauche sur une cible valide, clic droit pour annuler (sans effet hors du choix)
    private void mouseClicked(MouseEvent event) {
        mouseMoved(event);
        if (event.getButton() == MouseButton.SECONDARY && !targets.isEmpty()) {
            // Annule le choix de la cible et revient aux trois boutons
            onCancel.run();
        } else if (getHovered() != null) {
            // Valide la cible et passe au héros suivant
            onPicked.accept(pendingAction.apply(getHovered()));
        }
    }

    // La main sur une cible valide, le curseur normal ailleurs
    private void updateCursor() {
        if (getHovered() != null) {
            canvas.setCursor(Cursor.HAND);
        } else {
            canvas.setCursor(Cursor.DEFAULT);
        }
    }
}