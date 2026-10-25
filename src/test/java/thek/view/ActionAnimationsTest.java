package thek.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyFactory;
import thek.ai.EnemyMove;
import thek.ai.EnemyUnit;
import thek.battle.Action;
import thek.battle.AttackAction;
import thek.battle.Battle;
import thek.battle.EnemyAction;
import thek.battle.ItemAction;
import thek.battle.Potion;
import thek.battle.SkillAction;
import thek.model.Chef;
import thek.model.Combatant;
import thek.model.Dragon;
import thek.model.Hero;
import thek.model.MadSorcerer;
import thek.model.Skill;
import thek.model.TargetType;

@DisplayName("ActionAnimations")
class ActionAnimationsTest {

    private final AnimationCatalog catalog = new AnimationCatalog();
    private final Chef chef = new Chef();
    private final MadSorcerer sorcerer = new MadSorcerer();
    private final Dragon dragon = new Dragon();
    private final List<Hero> heroes = List.of(chef, sorcerer, dragon);
    private final EnemyUnit dritos = EnemyFactory.createDritos();
    private final EnemyUnit mramen = EnemyFactory.createMramen();
    private final EnemyUnit troll = EnemyFactory.createTroll();
    private final EnemyUnit figlin = EnemyFactory.createFiglin();
    private final Battle battle = new Battle(heroes, List.of(dritos), new Random(1));
    private final Map<Combatant, String> names = new HashMap<>();

    // Vérifie que l'animation, le projectile et l'effet existent, et que la phrase nomme l'acteur
    private void check(Action action, boolean phaseTwo) {
        String id = ActionAnimations.actorAnimation(action, phaseTwo);
        assertTrue(catalog.has(id), "animation absente : " + id);
        String projectile = ActionAnimations.projectile(action);
        assertTrue(projectile == null || catalog.has(projectile), "absent : " + projectile);
        String effect = ActionAnimations.effect(action);
        assertTrue(effect == null || catalog.has(effect), "absent : " + effect);
        String actorName = action.getActor().getName();
        assertTrue(ActionText.sentence(action, names).contains(actorName));
    }

    // Une action de compétence, avec ou sans cible selon son type
    private SkillAction skillAction(Hero hero, Skill skill) {
        TargetType type = skill.getTargetType();
        if (type == TargetType.ALL_ALLIES || type == TargetType.ALL_ENEMIES) {
            return new SkillAction(battle, hero, skill);
        }
        if (type == TargetType.ENEMY) {
            return new SkillAction(battle, hero, skill, dritos.enemy());
        }
        return new SkillAction(battle, hero, skill, chef);
    }

    @Nested
    @DisplayName("Héros")
    class Heroes {

        @Test
        @DisplayName("chaque compétence de chaque héros a une animation")
        void everySkill() {
            for (Hero hero : heroes) {
                for (Skill skill : hero.getSkills()) {
                    check(skillAction(hero, skill), false);
                }
            }
        }

        @Test
        @DisplayName("Burgheal joue chef_burgheal")
        void burgheal() {
            Action action = skillAction(chef, chef.getSkill("Burgheal"));

            assertEquals("chef_burgheal", ActionAnimations.actorAnimation(action, false));
        }

        @Test
        @DisplayName("l'attaque normale et chaque potion ont une animation")
        void attackAndPotions() {
            for (Hero hero : heroes) {
                check(AttackAction.basic(hero, dritos.enemy()), false);
                for (Potion potion : Potion.values()) {
                    check(new ItemAction(hero, hero, potion), false);
                }
            }
        }

        @Test
        @DisplayName("une action inconnue joue l'attaque du perso")
        void unknownAction() {
            Action unknown = new Action() {
                @Override
                public Combatant getActor() {
                    return chef;
                }

                @Override
                public boolean isPriority() {
                    return false;
                }

                @Override
                public void execute(Battle current) {
                    // Rien : action de test
                }
            };

            assertEquals("chef_attack", ActionAnimations.actorAnimation(unknown, false));
        }
    }

    @Nested
    @DisplayName("Ennemis")
    class Enemies {

        // Les coups de chaque IA, par leur nom (voir thek.ai)
        @Test
        @DisplayName("chaque coup de chaque ennemi a une animation")
        void everyMove() {
            List<Action> actions = new ArrayList<>();
            actions.add(new EnemyAction(dritos, EnemyMove.attack("Attaque", 3), chef));
            actions.add(new EnemyAction(dritos, EnemyMove.attack("Laser", 5), chef));
            actions.add(new EnemyAction(dritos, EnemyMove.healSelf("Soin", 3), null));
            for (int i = 1; i <= 3; i++) {
                EnemyMove move = EnemyMove.attack("Attaque " + i, 5);
                actions.add(new EnemyAction(mramen, move, chef));
                actions.add(new EnemyAction(troll, move, chef));
            }
            actions.add(new EnemyAction(troll, EnemyMove.summon("Invocation"), null));
            actions.add(new EnemyAction(figlin, EnemyMove.attack("Attaque", 3), chef));

            for (Action action : actions) {
                check(action, false);
                check(action, true);
            }
        }

        @Test
        @DisplayName("le Troll en phase 2 joue les animations troll_p2_")
        void trollPhaseTwo() {
            Action punch = new EnemyAction(troll, EnemyMove.attack("Attaque 1", 7), chef);

            assertEquals("troll_punch", ActionAnimations.actorAnimation(punch, false));
            assertEquals("troll_p2_punch", ActionAnimations.actorAnimation(punch, true));
        }

        @Test
        @DisplayName("le laser du Dritos joue dritos_thunder")
        void dritosLaser() {
            Action laser = new EnemyAction(dritos, EnemyMove.attack("Laser", 5), chef);

            assertEquals("dritos_thunder", ActionAnimations.actorAnimation(laser, false));
        }
    }

    @Nested
    @DisplayName("Projectiles et effets")
    class ProjectilesAndEffects {

        @Test
        @DisplayName("Burgheal lance fx_burger puis joue fx_burgheal sur la cible")
        void burgheal() {
            Action heal = new SkillAction(battle, chef, chef.getSkill("Burgheal"), sorcerer);

            assertEquals("fx_burger", ActionAnimations.projectile(heal));
            assertEquals("fx_burgheal", ActionAnimations.effect(heal));
        }

        @Test
        @DisplayName("la Prison de flammes donne fx_prison, sans projectile")
        void flamePrison() {
            Action prison = skillAction(sorcerer, sorcerer.getSkill("Prison de flammes"));

            assertNull(ActionAnimations.projectile(prison));
            assertEquals("fx_prison", ActionAnimations.effect(prison));
        }

        @Test
        @DisplayName("l'attaque de base du Chef n'a ni projectile ni effet")
        void chefAttack() {
            Action attack = AttackAction.basic(chef, dritos.enemy());

            assertNull(ActionAnimations.projectile(attack));
            assertNull(ActionAnimations.effect(attack));
        }

        @Test
        @DisplayName("le Sorcier lance fx_jet, le Mramen sa boule, le Dritos son tonnerre")
        void otherProjectiles() {
            Action jet = AttackAction.basic(sorcerer, dritos.enemy());
            Action ball = new EnemyAction(mramen, EnemyMove.attack("Attaque 3", 10), chef);
            Action laser = new EnemyAction(dritos, EnemyMove.attack("Laser", 5), chef);

            assertEquals("fx_jet", ActionAnimations.projectile(jet));
            assertEquals("mramen_ball_projectile", ActionAnimations.projectile(ball));
            assertEquals("thunder_effect", ActionAnimations.effect(laser));
        }

        @Test
        @DisplayName("la Cascade de sauce vise chaque héros vivant à l'écran")
        void sauceTargetsHeroes() {
            Action sauce = skillAction(chef, chef.getSkill("Cascade de sauce"));
            List<Combatant> alive = List.of(chef, dragon, dritos.enemy());

            assertEquals("fx_sauce", ActionAnimations.effect(sauce));
            assertEquals(List.of(chef, dragon), ActionAnimations.targets(sauce, alive));
        }
    }

    @Nested
    @DisplayName("Coups reçus")
    class Hits {

        @Test
        @DisplayName("la cible d'une attaque prend le coup")
        void attackTarget() {
            Action attack = AttackAction.basic(chef, dritos.enemy());

            assertEquals(List.of(dritos.enemy()), ActionAnimations.hitTargets(attack, List.of()));
        }

        @Test
        @DisplayName("un sort sur tous les ennemis touche chaque ennemi à l'écran")
        void groupSkill() {
            Action cry = skillAction(dragon, dragon.getSkill("Cri strident"));
            List<Combatant> fighters = List.of(chef, dritos.enemy(), mramen.enemy());

            assertEquals(List.of(dritos.enemy(), mramen.enemy()),
                    ActionAnimations.hitTargets(cry, fighters));
        }

        @Test
        @DisplayName("un soin, une potion et la fin du tour ne frappent personne")
        void noHit() {
            Action heal = skillAction(chef, chef.getSkill("Burgheal"));
            Action potion = new ItemAction(chef, dragon, Potion.HEAL);

            assertTrue(ActionAnimations.hitTargets(heal, List.of(chef)).isEmpty());
            assertTrue(ActionAnimations.hitTargets(potion, List.of(chef)).isEmpty());
            assertTrue(ActionAnimations.hitTargets(null, List.of(chef)).isEmpty());
        }
    }
}