package thek.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import thek.battle.Action;
import thek.battle.AttackAction;
import thek.battle.Battle;
import thek.battle.ItemAction;
import thek.battle.Potion;
import thek.battle.SkillAction;
import thek.model.Combatant;
import thek.model.Hero;
import thek.model.Skill;
import thek.model.TargetType;

/** Le menu du héros dont c'est le tour : son nom et ses boutons, posés à côté de lui. */
public class ActionMenu {

    private static final double TITLE_HEIGHT = 32;
    private static final double BUTTON_HEIGHT = 40;
    private static final double SPACING = 4;
    // Police pixel en taille 16 : 16 px par lettre ; marges 8 + 8 (style.css) et 16 d'air
    private static final double LETTER_WIDTH = 16;
    private static final double TEXT_MARGIN = 32;
    // Écart entre le corps du héros et le menu, en pixels de l'écran
    private static final double GAP = 16;

    private final Battle battle;
    private final Consumer<List<Action>> onAllChosen;
    private final VBox box = new VBox(SPACING);
    private final VBox buttons = new VBox(SPACING);
    private final Label title = new Label();
    private final List<Hero> heroes = new ArrayList<>();
    private final List<Action> chosen = new ArrayList<>();
    private final List<Potion> chosenPotions = new ArrayList<>();
    private int heroIndex;
    // La largeur des boutons du menu du héros qui choisit
    private double width;
    private final Map<Combatant, FighterSprite> sprites;
    private final double scale;
    // Le choix de la cible à la souris, une fois le bouton cliqué
    private final TargetPicker picker;

    /**
     * Crée le menu, caché tant que le tour n'a pas commencé, et son choix de cible.
     * @param battle le combat en cours
     * @param onAllChosen reçoit les actions quand chaque héros vivant a choisi
     * @param canvas le Canvas du combat
     * @param sprites le sprite de chaque perso
     * @param scale l'agrandissement du décor
     */
    public ActionMenu(Battle battle, Consumer<List<Action>> onAllChosen, Canvas canvas,
            Map<Combatant, FighterSprite> sprites, double scale) {
        this.battle = Objects.requireNonNull(battle, "battle");
        this.onAllChosen = Objects.requireNonNull(onAllChosen, "onAllChosen");
        this.sprites = sprites;
        this.scale = scale;
        picker = new TargetPicker(canvas, sprites, scale, this::showMainButtons, this::addAction);
        // Le style est dans style.css : .battle-menu et .menu-title
        box.getStyleClass().add("battle-menu");
        title.getStyleClass().add("menu-title");
        box.getChildren().addAll(title, buttons);
        box.setPickOnBounds(false);
        box.setVisible(false);
    }

    /** {@return la boîte de boutons, à poser par-dessus le Canvas} */
    public VBox getBox() {
        return box;
    }

    /** {@return la cible valide sous la souris, ou null} */
    public Combatant getHovered() {
        return picker.getHovered();
    }

    /** Commence le choix des actions, en partant du premier héros vivant. */
    public void startTurn() {
        heroes.clear();
        chosen.clear();
        chosenPotions.clear();
        for (Combatant hero : targetsFor(TargetType.ALLY, null)) {
            heroes.add((Hero) hero);
        }
        heroIndex = 0;
        showMainButtons();
    }

    /** {@return le héros qui choisit, ou null si personne ne choisit} */
    public Hero getCurrentHero() {
        if (heroIndex >= heroes.size()) {
            return null;
        }
        return heroes.get(heroIndex);
    }

    // Les trois boutons du début
    private void showMainButtons() {
        clearBox();
        addButton("Attaque", true, event -> pickAttack());
        addButton("Compétence", true, event -> showSkills());
        addButton("Objet", true, event -> showPotions());
    }

    // Un bouton par compétence, grisé si elle n'est pas utilisable, puis Retour
    private void showSkills() {
        Hero hero = getCurrentHero();
        clearBox();
        for (Skill skill : hero.getSkills()) {
            boolean usable = skill.isReady(hero, battle.getTurn())
                    && !targetsFor(skill.getTargetType(), skill).isEmpty();
            addButton(labelOf(skill), usable, event -> pickSkill(skill));
        }
        addButton("Retour", true, event -> showMainButtons());
    }

    // Un bouton par potion, grisé si elle a déjà servi, puis Retour
    private void showPotions() {
        clearBox();
        for (Potion potion : Potion.values()) {
            boolean left = battle.isPotionAvailable(potion) && !chosenPotions.contains(potion);
            addButton(potion.getDisplayName(), left, event -> pickPotion(potion));
        }
        addButton("Retour", true, event -> showMainButtons());
    }

    // L'attaque normale vise un ennemi vivant
    private void pickAttack() {
        startTargeting(targetsFor(TargetType.ENEMY, null),
                target -> AttackAction.basic(getCurrentHero(), target));
    }

    // Une compétence de groupe est choisie tout de suite, sinon on attend la cible
    private void pickSkill(Skill skill) {
        TargetType type = skill.getTargetType();
        if (TargetPicker.isGroup(type)) {
            addAction(new SkillAction(battle, getCurrentHero(), skill));
            return;
        }
        startTargeting(targetsFor(type, skill),
                target -> new SkillAction(battle, getCurrentHero(), skill, target));
    }

    // Une potion se donne à un héros vivant ; elle est réservée au clic sur la cible
    private void pickPotion(Potion potion) {
        startTargeting(targetsFor(TargetType.ALLY, null), target -> {
            chosenPotions.add(potion);
            return new ItemAction(getCurrentHero(), (Hero) target, potion);
        });
    }

    // Le menu se cache pendant que le joueur clique sur la cible
    private void startTargeting(List<Combatant> possible, Function<Combatant, Action> action) {
        clearBox();
        box.setVisible(false);
        picker.start(possible, action);
    }

    // Garde l'action, puis passe au héros suivant ou lance le tour
    private void addAction(Action action) {
        chosen.add(action);
        heroIndex++;
        if (getCurrentHero() != null) {
            showMainButtons();
            return;
        }
        clearBox();
        onAllChosen.accept(new ArrayList<>(chosen));
    }

    // Vide la boîte et oublie la cible, puis pose le menu du héros qui choisit : juste à
    // droite de son corps, le haut à sa tête, remonté si sa plus longue liste sort en bas
    private void clearBox() {
        buttons.getChildren().clear();
        picker.clear();
        Hero hero = getCurrentHero();
        box.setVisible(hero != null);
        if (hero != null) {
            title.setText(hero.getName());
            width = widthFor(hero);
            title.setPrefSize(width, TITLE_HEIGHT);
            int count = Math.max(hero.getSkills().size(), Potion.values().length) + 1;
            double height = TITLE_HEIGHT + count * (BUTTON_HEIGHT + SPACING);
            FighterSprite sprite = sprites.get(hero);
            box.setLayoutX(Formation.bodyRight(sprite) * scale + GAP);
            box.setLayoutY(Math.min(Formation.headY(sprite) * scale, TheKApp.HEIGHT - height));
        }
    }

    // La largeur du menu : la compétence au texte le plus long du héros, plus les marges
    // (son nom, les potions et les trois boutons du début ont des textes plus courts)
    private static double widthFor(Hero hero) {
        int letters = 0;
        for (Skill skill : hero.getSkills()) {
            letters = Math.max(letters, labelOf(skill).length());
        }
        return letters * LETTER_WIDTH + TEXT_MARGIN;
    }

    // Le texte du bouton d'une compétence, par exemple « Burgheal (7 PC) »
    private static String labelOf(Skill skill) {
        return skill.getName() + " (" + skill.getCost() + " PC)";
    }

    // Les cibles possibles selon le type ; skill sert pour la Prison de flammes
    private List<Combatant> targetsFor(TargetType type, Skill skill) {
        return TargetPicker.validTargets(battle, type, skill);
    }

    // Ajoute un bouton de la largeur du menu, grisé si enabled vaut false
    private void addButton(String text, boolean enabled, EventHandler<ActionEvent> onClick) {
        Button button = new Button(text);
        button.setPrefSize(width, BUTTON_HEIGHT);
        button.setDisable(!enabled);
        button.setOnAction(onClick);
        buttons.getChildren().add(button);
    }
}