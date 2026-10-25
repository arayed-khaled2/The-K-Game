package thek.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import thek.ai.EnemyUnit;
import thek.battle.Action;
import thek.battle.Battle;
import thek.battle.BattleListener;
import thek.model.Combatant;
import thek.model.FlamePrison;
import thek.model.Hero;
import thek.model.SauceCascade;

/** Note chaque action du tour dans un Step, puis dit quoi rejouer, Step par Step (sans JavaFX). */
public class TurnReplay implements BattleListener {

    /** L'effet de la Prison de flammes : il reste sur l'ennemi tant qu'il est en prison. */
    public static final String PRISON = "fx_prison";

    /**
     * Ce que le panneau montre d'un héros.
     * @param hp les PV
     * @param pc les PC
     * @param shield le bouclier, 0 s'il n'y en a pas
     * @param effects les effets actifs, par exemple « Cascade »
     */
    public record HeroState(int hp, int pc, int shield, String effects) {
    }

    // Une action jouée, avec les PV, les ennemis en prison et l'état des héros juste après
    private record Step(Action action, Map<Combatant, Integer> hp, List<Combatant> jailed,
            Map<Combatant, HeroState> heroes) {
    }

    private final Battle battle;
    // Le nom affiché de chaque perso (« Dritos 2 »), rempli par BattleView
    private final Map<Combatant, String> names;
    // Le rejeu du tour ; « shown » est le dernier Step rejoué : c'est lui qu'on affiche
    private final List<Step> steps = new ArrayList<>();
    private Step shown;
    private Step before;
    private int stepIndex;
    private List<Combatant> stepTargets = new ArrayList<>();
    private boolean replaying;
    private String sentence = "";
    private int shownTurn = 1;

    /**
     * Crée le rejeu et l'inscrit auprès du combat.
     * @param battle le combat
     * @param names le nom affiché de chaque perso
     */
    public TurnReplay(Battle battle, Map<Combatant, String> names) {
        this.battle = battle;
        this.names = names;
        this.shown = snapshot(null);
        battle.addListener(this);
    }

    @Override
    public void onActionExecuted(Action action) {
        steps.add(snapshot(action));
    }

    // La fin du dernier tour, notée avant que GameState ne soigne l'équipe gagnante
    @Override
    public void onBattleEnded(boolean victory) {
        steps.add(snapshot(null));
    }

    /**
     * Joue un tour en notant chaque action, puis prépare son rejeu.
     * @param playTurn joue le tour, par exemple avec GameState
     */
    public void recordTurn(Runnable playTurn) {
        steps.clear();
        stepIndex = -1;
        replaying = true;
        playTurn.run();
        // Un dernier Step sans action : les effets de fin de tour (déjà noté si c'est la fin)
        if (!battle.isOver()) {
            steps.add(snapshot(null));
        }
    }

    /**
     * Passe au Step suivant : ses cibles et sa phrase.
     * @param alive les persos vivants à l'écran, pour les sorts de groupe
     * @return false quand tout le tour a été rejoué
     */
    public boolean nextStep(List<Combatant> alive) {
        stepIndex++;
        sentence = "";
        if (stepIndex < steps.size()) {
            Action action = getAction();
            stepTargets = ActionAnimations.targets(action, alive);
            if (action != null) {
                sentence = ActionText.sentence(action, names);
            }
            return true;
        }
        replaying = false;
        shownTurn = battle.getTurn();
        return false;
    }

    /** {@return l'action du Step en cours, ou null pour la fin du tour} */
    public Action getAction() {
        return steps.get(stepIndex).action();
    }

    /** {@return l'animation de celui qui agit dans le Step en cours} */
    public String actorAnimation() {
        Action action = getAction();
        return ActionAnimations.actorAnimation(action, isPhaseTwo(action.getActor()));
    }

    /**
     * Donne le projectile ou l'effet du Step en cours.
     * @param projectiles true pour le projectile, false pour l'effet sur chaque cible
     * @return l'id de l'animation, ou null s'il n'y a rien à jouer une fois
     */
    public String extraId(boolean projectiles) {
        Action action = getAction();
        String id = null;
        if (action != null && projectiles) {
            id = ActionAnimations.projectile(action);
        } else if (action != null) {
            id = ActionAnimations.effect(action);
        }
        // fx_prison n'est pas joué une fois : il reste tant que l'ennemi est en prison
        if (PRISON.equals(id)) {
            return null;
        }
        return id;
    }

    /** {@return les persos visés par le Step en cours} */
    public List<Combatant> getTargets() {
        return stepTargets;
    }

    /** {@return les persos notés dans le Step en cours, Figlins invoqués compris} */
    public Set<Combatant> getFighters() {
        return steps.get(stepIndex).hp().keySet();
    }

    /**
     * Le Step en cours devient celui qu'on affiche.
     * @param alive les persos vivants à l'écran juste avant
     * @return les persos qui prennent un coup
     */
    public List<Combatant> showResult(List<Combatant> alive) {
        Step step = steps.get(stepIndex);
        List<Combatant> hits = ActionAnimations.hitTargets(step.action(), alive);
        before = shown;
        shown = step;
        return hits;
    }

    /**
     * Indique si un perso vient de tomber K.O. dans le Step affiché.
     * @param fighter le perso
     * @return true s'il avait des PV au Step d'avant et plus maintenant
     */
    public boolean justDied(Combatant fighter) {
        return before.hp().getOrDefault(fighter, 0) > 0 && hpOf(fighter) == 0;
    }

    /**
     * Donne l'animation de coup d'un perso, selon les PV affichés.
     * @param fighter le perso
     * @return l'id, par exemple "troll_p2_hit"
     */
    public String hitAnimation(Combatant fighter) {
        return ActionAnimations.hit(fighter.getName(), isPhaseTwo(fighter));
    }

    /**
     * Donne l'animation de repos d'un perso, selon les PV affichés.
     * @param fighter le perso
     * @return l'id, par exemple "troll_p2_idle"
     */
    public String idleAnimation(Combatant fighter) {
        return ActionAnimations.idle(fighter.getName(), isPhaseTwo(fighter));
    }

    /**
     * Donne les PV affichés d'un perso.
     * @param fighter le perso
     * @return ses PV, 0 pour un Figlin pas encore apparu
     */
    public int hpOf(Combatant fighter) {
        return shown.hp().getOrDefault(fighter, 0);
    }

    // Le Troll est en phase 2 à la moitié de ses PV ou moins (les autres ignorent ce booléen)
    private boolean isPhaseTwo(Combatant fighter) {
        return hpOf(fighter) <= fighter.getMaxHp() / 2;
    }

    /**
     * Donne ce que le panneau montre d'un héros.
     * @param hero le héros
     * @return les valeurs du Step rejoué pendant le rejeu (et après le dernier tour)
     */
    public HeroState heroState(Hero hero) {
        if (replaying || battle.isOver()) {
            return shown.heroes().get(hero);
        }
        return stateOf(hero);
    }

    /** {@return les ennemis en prison dans le Step affiché} */
    public List<Combatant> getJailed() {
        return shown.jailed();
    }

    /** {@return true pendant le rejeu d'un tour} */
    public boolean isReplaying() {
        return replaying;
    }

    /** {@return la phrase du Step en cours, vide s'il n'y en a pas} */
    public String getSentence() {
        return sentence;
    }

    /** {@return le numéro du tour affiché} */
    public int getShownTurn() {
        return shownTurn;
    }

    // Note l'action avec les PV de tout le monde, les ennemis en prison et l'état des héros
    private Step snapshot(Action action) {
        Map<Combatant, Integer> hp = new LinkedHashMap<>();
        Map<Combatant, HeroState> heroes = new HashMap<>();
        List<Combatant> jailed = new ArrayList<>();
        for (Hero hero : battle.getHeroes()) {
            hp.put(hero, hero.getHp());
            heroes.put(hero, stateOf(hero));
        }
        for (EnemyUnit unit : battle.getEnemies()) {
            hp.put(unit.enemy(), unit.enemy().getHp());
            if (unit.enemy().hasEffect(FlamePrison.class)) {
                jailed.add(unit.enemy());
            }
        }
        return new Step(action, hp, jailed, heroes);
    }

    // L'état d'un héros lu dans le model ; seule la Cascade de sauce peut toucher un héros
    private static HeroState stateOf(Hero hero) {
        String effects = "";
        if (hero.hasEffect(SauceCascade.class)) {
            effects = "Cascade";
        }
        return new HeroState(hero.getHp(), hero.getPc(), hero.getShield(), effects);
    }
}