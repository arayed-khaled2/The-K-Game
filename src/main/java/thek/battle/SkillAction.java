package thek.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import thek.ai.EnemyUnit;
import thek.model.Combatant;
import thek.model.Enemy;
import thek.model.FlamePrisonSkill;
import thek.model.Hero;
import thek.model.Skill;
import thek.model.TargetType;

/** Une compétence lancée par un héros pendant un combat (pattern Command). */
public class SkillAction implements Action {

    private final Battle battle;
    private final Hero user;
    private final Skill skill;
    private final Combatant target;

    /**
     * Crée une compétence sur une seule cible (un allié, un allié K.O. ou un ennemi).
     * @param battle le combat en cours
     * @param user le héros qui lance la compétence
     * @param skill la compétence
     * @param target la cible choisie
     * @throws IllegalArgumentException si la compétence vise un groupe
     */
    public SkillAction(Battle battle, Hero user, Skill skill, Combatant target) {
        this.battle = Objects.requireNonNull(battle, "battle");
        this.user = Objects.requireNonNull(user, "user");
        this.skill = Objects.requireNonNull(skill, "skill");
        this.target = Objects.requireNonNull(target, "target");
        if (isGroupSkill()) {
            throw new IllegalArgumentException(skill.getName() + " vise un groupe, pas une cible");
        }
    }

    /**
     * Crée une compétence de groupe (toute l'équipe ou tous les ennemis).
     * @param battle le combat en cours
     * @param user le héros qui lance la compétence
     * @param skill la compétence
     * @throws IllegalArgumentException si la compétence vise une seule cible
     */
    public SkillAction(Battle battle, Hero user, Skill skill) {
        this.battle = Objects.requireNonNull(battle, "battle");
        this.user = Objects.requireNonNull(user, "user");
        this.skill = Objects.requireNonNull(skill, "skill");
        this.target = null;
        if (!isGroupSkill()) {
            throw new IllegalArgumentException(skill.getName() + " demande une cible");
        }
    }

    @Override
    public Combatant getActor() {
        return user;
    }

    @Override
    public boolean isPriority() {
        return skill.isPriority();
    }

    @Override
    public boolean isCancelled() {
        // Le Troll en phase 2 ne peut pas être emprisonné
        if (skill instanceof FlamePrisonSkill && target instanceof Enemy enemy
                && !battle.canBeImprisoned(enemy)) {
            return true;
        }
        // Sinon, la compétence décide : PC, recharge, cibles encore valables
        return !skill.canUse(user, currentTargets(), battle.getTurn());
    }

    @Override
    public void execute(Battle battle) {
        if (isCancelled()) {
            return;
        }
        skill.use(user, currentTargets(), battle.getTurn());
    }

    /** {@return la compétence lancée} */
    public Skill getSkill() {
        return skill;
    }

    /** {@return la cible choisie, ou null pour une compétence de groupe} */
    public Combatant getTarget() {
        return target;
    }

    /**
     * Donne les cibles au moment où la compétence est jouée.
     * @return la cible choisie, ou tous les membres encore en vie du groupe visé
     */
    public List<Combatant> currentTargets() {
        List<Combatant> targets = new ArrayList<>();
        if (skill.getTargetType() == TargetType.ALL_ALLIES) {
            for (Hero hero : battle.getHeroes()) {
                if (hero.isAlive()) {
                    targets.add(hero);
                }
            }
        } else if (skill.getTargetType() == TargetType.ALL_ENEMIES) {
            // On relit la liste ici : un Figlin invoqué pendant le tour est aussi touché
            for (EnemyUnit unit : battle.getEnemies()) {
                if (unit.enemy().isAlive()) {
                    targets.add(unit.enemy());
                }
            }
        } else {
            targets.add(target);
        }
        return targets;
    }

    // Vrai pour une compétence qui vise toute l'équipe ou tous les ennemis
    private boolean isGroupSkill() {
        TargetType type = skill.getTargetType();
        return type == TargetType.ALL_ALLIES || type == TargetType.ALL_ENEMIES;
    }
}