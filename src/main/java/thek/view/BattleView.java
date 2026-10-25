package thek.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import thek.ai.EnemyUnit;
import thek.battle.Action;
import thek.battle.Battle;
import thek.core.GameScreen;
import thek.core.GameState;
import thek.model.Combatant;
import thek.model.Hero;

/** L'écran de combat : un Canvas avec le décor x4 et les persos, plus le menu du héros. */
public class BattleView extends Pane {

    private static final double SCALE = 4;
    private static final long SPAWN_GAP_MS = 500;
    private static final long PROJECTILE_MS = 300;
    private static final long NANOS_PER_MS = 1_000_000;
    private static final double KO_ALPHA = 0.4;
    private static final String[] ARENAS = {"combat_1_dritos", "combat_2_mramen", "combat_3_troll"};

    private final GameState gameState;
    private final Battle battle;
    private final PixelArt art;
    private final AnimationCatalog catalog;
    private final String arena;
    private final Canvas canvas = new Canvas(TheKApp.WIDTH, TheKApp.HEIGHT);
    private final ActionMenu menu;
    private final EndView victoryScreen;
    private final AnimationTimer timer;
    private long lastNanos = System.nanoTime();
    // Les persos à l'écran, dans l'ordre de dessin, et leur nom affiché (« Dritos 2 »)
    private final Map<Combatant, FighterSprite> sprites = new LinkedHashMap<>();
    private final Map<Combatant, String> names = new HashMap<>();
    private final Combatant[] figlins = new Combatant[2];
    // Les effets joués une fois et les projectiles en vol ; fx_prison sur chaque prisonnier
    private final List<FighterSprite> extras = new ArrayList<>();
    private Map<Combatant, FighterSprite> prisons = new HashMap<>();
    // Le tour noté puis rejoué Step par Step, et le HUD qui affiche ses valeurs
    private final TurnReplay replay;
    private final HudPainter hud;
    // Les trois moments d'un Step : l'acteur joue, les projectiles volent, le résultat
    private boolean projectilesLaunched;
    private boolean resultShown;
    private Runnable onFinished;

    /**
     * Crée l'écran du combat en cours et lance ses animations.
     * @param gameState la partie, qui contient le combat
     * @param art les images
     * @param catalog les animations
     */
    public BattleView(GameState gameState, PixelArt art, AnimationCatalog catalog) {
        this.gameState = gameState;
        this.battle = gameState.getBattle();
        this.art = art;
        this.catalog = catalog;
        this.arena = "arenes/" + ARENAS[gameState.getCurrentNode().getId() - 1] + ".png";
        this.replay = new TurnReplay(battle, names);
        placeFighters();
        menu = new ActionMenu(battle, this::playTurn, canvas, sprites, SCALE);
        hud = new HudPainter(art, battle, replay, menu, sprites, names, SCALE);
        victoryScreen = new EndView(() -> onFinished.run());
        getChildren().addAll(canvas, menu.getBox(), victoryScreen);
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tick(now);
            }
        };
        timer.start();
    }

    /** Arrête les animations, quand on quitte l'écran. */
    public void stop() {
        timer.stop();
    }

    /**
     * Lance une tâche après la dernière animation du tour (ou après Continuer si on gagne).
     * @param task la tâche, par exemple changer d'écran
     */
    public void whenFinished(Runnable task) {
        onFinished = task;
        if (!replay.isReplaying()) {
            task.run();
        }
    }

    // Héros puis ennemis, chacun commence à apparaître 500 ms après le précédent
    private void placeFighters() {
        List<Hero> heroes = battle.getHeroes();
        for (int i = 0; i < heroes.size(); i++) {
            Hero hero = heroes.get(i);
            addFighter(hero, hero.getName(), Formation.heroX(i), Formation.heroY(i),
                    i * SPAWN_GAP_MS);
        }
        List<EnemyUnit> enemies = battle.getEnemies();
        int first = Formation.firstEnemySlot(enemies.size());
        for (int i = 0; i < enemies.size(); i++) {
            Combatant enemy = enemies.get(i).enemy();
            String name = enemy.getName();
            if (enemies.size() > 1) {
                name = ActionText.numbered(name, i);
            }
            long delay = (heroes.size() + i) * SPAWN_GAP_MS;
            addFighter(enemy, name, Formation.enemyX(first + i), Formation.enemyY(first + i),
                    delay);
        }
    }

    // Crée le sprite d'un perso et retient son nom affiché
    private void addFighter(Combatant fighter, String name, int x, int y, long delay) {
        String prefix = ActionAnimations.prefixOf(fighter.getName());
        sprites.put(fighter, new FighterSprite(catalog, prefix, x, y, delay));
        names.put(fighter, name);
    }

    // Appelée par le menu quand chaque héros vivant a son action
    private void playTurn(List<Action> actions) {
        replay.recordTurn(() -> gameState.playTurn(actions));
        nextStep();
    }

    // Une image : on avance le temps (System.nanoTime, comme « now »), puis on dessine
    private void tick(long now) {
        long ms = (now - lastNanos) / NANOS_PER_MS;
        lastNanos += ms * NANOS_PER_MS;
        for (FighterSprite sprite : allSprites()) {
            sprite.update(ms);
        }
        removeDone();
        if (replay.isReplaying()) {
            updateReplay();
        } else if (menu.getCurrentHero() == null && !battle.isOver() && everyoneIdle()) {
            menu.startTurn();
        }
        draw();
    }

    // L'acteur joue, puis les projectiles volent, puis les cibles réagissent, puis on continue
    private void updateReplay() {
        Action action = replay.getAction();
        if (!projectilesLaunched) {
            if (action == null || !sprites.get(action.getActor()).isPlayingOnce()) {
                addExtras(true);
                projectilesLaunched = true;
            }
        } else if (!resultShown) {
            // Un projectile est retiré à son arrivée : la liste vide veut dire « tous arrivés »
            if (extras.isEmpty()) {
                showResult();
                resultShown = true;
            }
        } else if (everyoneIdle()) {
            nextStep();
        }
    }

    // Passe au Step suivant ; à la fin, écran de victoire entre deux combats, ou la suite
    private void nextStep() {
        projectilesLaunched = false;
        resultShown = false;
        if (replay.nextStep(aliveOnScreen())) {
            Action action = replay.getAction();
            if (action != null) {
                sprites.get(action.getActor()).play(replay.actorAnimation());
            }
            return;
        }
        if (battle.isVictory() && gameState.getScreen() == GameScreen.MAP) {
            victoryScreen.setVisible(true);
        } else if (onFinished != null) {
            onFinished.run();
        }
    }

    // Les projectiles (de l'acteur vers chaque cible, en 300 ms) ou les effets (sur chaque cible)
    private void addExtras(boolean projectiles) {
        String id = replay.extraId(projectiles);
        if (id == null) {
            return;
        }
        for (Combatant target : replay.getTargets()) {
            FighterSprite to = sprites.get(target);
            if (projectiles) {
                FighterSprite from = sprites.get(replay.getAction().getActor());
                FighterSprite sprite =
                        new FighterSprite(catalog, id, from.getX(), from.getY(), true);
                sprite.moveTo(to.getX(), to.getY(), PROJECTILE_MS);
                extras.add(sprite);
            } else {
                extras.add(new FighterSprite(catalog, id, to.getX(), to.getY(), false));
            }
        }
    }

    // Le Step devient celui qu'on affiche : les cibles et les K.O. jouent hit, puis les effets
    private void showResult() {
        for (Combatant fighter : replay.getFighters()) {
            if (!sprites.containsKey(fighter)) {
                // Un Figlin invoqué pendant le tour apparaît sur la première place libre
                int slot = 0;
                if (figlins[0] != null && sprites.get(figlins[0]).isVisible()) {
                    slot = 1;
                }
                figlins[slot] = fighter;
                addFighter(fighter, ActionText.numbered("Figlin", slot), Formation.figlinX(slot),
                        Formation.figlinY(slot), 0);
            }
        }
        List<Combatant> hits = replay.showResult(aliveOnScreen());
        for (Combatant fighter : sprites.keySet()) {
            FighterSprite sprite = sprites.get(fighter);
            boolean justDied = replay.justDied(fighter);
            String hit = replay.hitAnimation(fighter);
            sprite.setIdle(replay.idleAnimation(fighter));
            if (sprite.isVisible() && justDied && !(fighter instanceof Hero)) {
                // Un ennemi vaincu disparaît après son animation
                sprite.playThenHide(hit);
            } else if (sprite.isVisible() && (justDied || hits.contains(fighter))) {
                sprite.play(hit);
            }
        }
        addExtras(false);
        // fx_prison reste sur chaque ennemi qui a l'effet FlamePrison, puis disparaît
        Map<Combatant, FighterSprite> stillJailed = new HashMap<>();
        for (Combatant enemy : replay.getJailed()) {
            FighterSprite prison = prisons.get(enemy);
            if (prison == null) {
                FighterSprite sprite = sprites.get(enemy);
                prison = new FighterSprite(catalog, TurnReplay.PRISON, sprite.getX(),
                        sprite.getY(), true);
            }
            stillJailed.put(enemy, prison);
        }
        prisons = stillJailed;
    }

    // Les persos visibles et vivants d'après les PV affichés
    private List<Combatant> aliveOnScreen() {
        List<Combatant> alive = new ArrayList<>();
        for (Combatant fighter : sprites.keySet()) {
            if (sprites.get(fighter).isVisible() && replay.hpOf(fighter) > 0) {
                alive.add(fighter);
            }
        }
        return alive;
    }

    // Tous les sprites, dans l'ordre de dessin : persos, prisons, effets et projectiles
    private List<FighterSprite> allSprites() {
        List<FighterSprite> all = new ArrayList<>(sprites.values());
        all.addAll(prisons.values());
        all.addAll(extras);
        return all;
    }

    // Vrai si plus personne ne joue d'animation (apparitions et effets compris)
    private boolean everyoneIdle() {
        for (FighterSprite sprite : allSprites()) {
            if (sprite.isPlayingOnce()) {
                return false;
            }
        }
        return true;
    }

    // Retire les effets finis et les projectiles arrivés
    private void removeDone() {
        // À l'envers, pour supprimer sans sauter d'élément
        for (int i = extras.size() - 1; i >= 0; i--) {
            if (extras.get(i).isDone()) {
                extras.remove(i);
            }
        }
    }

    // Le décor, les sprites, puis le HUD (panneau, PV des ennemis, flèches et textes)
    private void draw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        art.draw(gc, arena, 0, 0, SCALE);
        for (Combatant fighter : sprites.keySet()) {
            FighterSprite sprite = sprites.get(fighter);
            // Un héros K.O. reste à moitié transparent, et redevient normal s'il est relevé
            double alpha = 1;
            if (fighter instanceof Hero && replay.hpOf(fighter) == 0 && !sprite.isPlayingOnce()) {
                alpha = KO_ALPHA;
            }
            if (sprite.isVisible()) {
                art.drawSprite(gc, sprite, SCALE, alpha);
            }
        }
        // Puis les prisons, les effets et les projectiles, par-dessus les persos
        art.drawSprites(gc, prisons.values(), SCALE);
        art.drawSprites(gc, extras, SCALE);
        hud.draw(gc);
    }
}