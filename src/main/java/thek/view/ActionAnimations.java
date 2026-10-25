package thek.view;

import java.util.ArrayList;
import java.util.List;

import thek.ai.EnemyMove;
import thek.ai.MoveType;
import thek.battle.Action;
import thek.battle.AttackAction;
import thek.battle.EnemyAction;
import thek.battle.ItemAction;
import thek.battle.SkillAction;
import thek.model.Combatant;
import thek.model.Hero;
import thek.model.TargetType;

/** Pour une action : animation de l'acteur, projectile, effet et cibles (sans JavaFX). */
public final class ActionAnimations {

    // Classe utilitaire : on ne crée pas d'objet ActionAnimations
    private ActionAnimations() {
    }

    /**
     * Donne le début des ids d'animation d'un perso.
     * @param name le nom du perso dans le model, par exemple "Sorcier fou"
     * @return le préfixe, par exemple "sorcier"
     */
    public static String prefixOf(String name) {
        // Le premier mot du nom, en minuscules : « Troll de Voralf » donne « troll »
        return name.split(" ")[0].toLowerCase();
    }

    /**
     * Donne l'animation de repos d'un perso.
     * @param name le nom du perso
     * @param phaseTwo true si c'est le Troll en phase 2
     * @return l'id, par exemple "troll_p2_idle"
     */
    public static String idle(String name, boolean phaseTwo) {
        return base(name, phaseTwo) + "idle";
    }

    /**
     * Donne l'animation d'un perso qui prend un coup.
     * @param name le nom du perso
     * @param phaseTwo true si c'est le Troll en phase 2
     * @return l'id, par exemple "chef_hit"
     */
    public static String hit(String name, boolean phaseTwo) {
        return base(name, phaseTwo) + "hit";
    }

    // L'animation d'attaque d'un perso, utilisée aussi pour une action inconnue
    private static String attack(String name, boolean phaseTwo) {
        String prefix = prefixOf(name);
        if (prefix.equals("dragon") || prefix.equals("dritos")) {
            return prefix + "_charge";
        }
        if (prefix.equals("mramen")) {
            return "mramen_slash";
        }
        if (prefix.equals("troll")) {
            return base(name, phaseTwo) + "punch";
        }
        return prefix + "_attack";
    }

    /**
     * Choisit l'animation de celui qui fait l'action.
     * @param action l'action jouée
     * @param phaseTwo true si celui qui agit est le Troll en phase 2
     * @return l'id de l'animation
     */
    public static String actorAnimation(Action action, boolean phaseTwo) {
        String name = action.getActor().getName();
        if (action instanceof AttackAction) {
            return attack(name, false);
        }
        if (action instanceof SkillAction skillAction) {
            return forSkill(name, skillAction.getSkill().getName());
        }
        if (action instanceof ItemAction) {
            return forPotion(name);
        }
        if (action instanceof EnemyAction enemyAction) {
            return forEnemyMove(name, enemyAction.getMove(), phaseTwo);
        }
        return attack(name, phaseTwo);
    }

    /**
     * Donne le projectile qui part de l'acteur vers chaque cible.
     * @param action l'action jouée
     * @return l'id de l'animation du projectile, ou null s'il n'y en a pas
     */
    public static String projectile(Action action) {
        String prefix = prefixOf(action.getActor().getName());
        if (action instanceof AttackAction && prefix.equals("sorcier")) {
            return "fx_jet";
        }
        if (action instanceof SkillAction skillAction) {
            return switch (skillAction.getSkill().getName()) {
                case "Burgheal" -> "fx_burger";
                case "Sonicboom", "Mégaphone" -> "dragon_wave_projectile";
                default -> null;
            };
        }
        if (action instanceof EnemyAction enemyAction && prefix.equals("mramen")
                && enemyAction.getMove().name().equals("Attaque 3")) {
            return "mramen_ball_projectile";
        }
        return null;
    }

    /**
     * Donne l'effet joué sur chaque cible quand l'action la touche.
     * @param action l'action jouée
     * @return l'id de l'animation de l'effet, ou null s'il n'y en a pas
     */
    public static String effect(Action action) {
        if (action instanceof SkillAction skillAction) {
            return switch (skillAction.getSkill().getName()) {
                case "Burgheal" -> "fx_burgheal";
                case "Cascade de sauce" -> "fx_sauce";
                case "Réanimation céleste" -> "fx_revive";
                case "Flamme ardente" -> "fx_ardente";
                case "Mur de flammes" -> "fx_mur";
                case "Prison de flammes" -> "fx_prison";
                default -> null;
            };
        }
        String prefix = prefixOf(action.getActor().getName());
        if (action instanceof EnemyAction enemyAction && prefix.equals("dritos")
                && enemyAction.getMove().name().equals("Laser")) {
            return "thunder_effect";
        }
        return null;
    }

    /**
     * Donne les persos visés : la cible de l'action, ou tout un camp pour un sort de groupe.
     * @param action l'action jouée, ou null pour la fin du tour
     * @param alive les persos vivants à l'écran, pour les sorts de groupe
     * @return les persos visés (vide pour un soin sur soi ou une invocation)
     */
    public static List<Combatant> targets(Action action, List<Combatant> alive) {
        List<Combatant> targets = new ArrayList<>();
        if (action instanceof AttackAction attack) {
            targets.add(attack.getTarget());
        } else if (action instanceof ItemAction item) {
            targets.add(item.getTarget());
        } else if (action instanceof EnemyAction enemyAction && enemyAction.getTarget() != null) {
            targets.add(enemyAction.getTarget());
        } else if (action instanceof SkillAction skillAction) {
            TargetType type = skillAction.getSkill().getTargetType();
            if (type == TargetType.ALL_ALLIES || type == TargetType.ALL_ENEMIES) {
                // Tout le camp visé : les héros pour ALL_ALLIES, les ennemis sinon
                boolean wantHeroes = type == TargetType.ALL_ALLIES;
                for (Combatant fighter : alive) {
                    if ((fighter instanceof Hero) == wantHeroes) {
                        targets.add(fighter);
                    }
                }
            } else {
                targets.add(skillAction.getTarget());
            }
        }
        return targets;
    }

    /**
     * Donne les persos qui prennent un coup : les cibles d'une attaque ou d'un sort offensif.
     * @param action l'action jouée, ou null pour la fin du tour
     * @param alive les persos vivants à l'écran ; les ennemis sont touchés par un sort de groupe
     * @return les persos qui doivent jouer hit (vide pour un soin ou une potion)
     */
    public static List<Combatant> hitTargets(Action action, List<Combatant> alive) {
        List<Combatant> hits = new ArrayList<>();
        for (Combatant target : targets(action, alive)) {
            // Un coup vient toujours de l'autre camp (un soin ou une potion vise son camp)
            if ((target instanceof Hero) != (action.getActor() instanceof Hero)) {
                hits.add(target);
            }
        }
        return hits;
    }

    // Une compétence, reconnue par son nom dans le model
    private static String forSkill(String heroName, String skillName) {
        return switch (skillName) {
            case "Cascade de sauce" -> "chef_sauce";
            case "Burgheal" -> "chef_burgheal";
            case "Réanimation céleste" -> "chef_revive";
            case "Flamme ardente" -> "sorcier_ardente";
            case "Mur de flammes" -> "sorcier_mur";
            case "Prison de flammes" -> "sorcier_prison";
            case "Super attaque" -> "dragon_charge";
            case "Cri strident" -> "dragon_cry";
            case "Sonicboom", "Mégaphone" -> "dragon_wave";
            default -> attack(heroName, false);
        };
    }

    // Une potion : le héros joue une de ses animations de compétence
    private static String forPotion(String heroName) {
        return switch (prefixOf(heroName)) {
            case "chef" -> "chef_burgheal";
            case "sorcier" -> "sorcier_mur";
            case "dragon" -> "dragon_cry";
            default -> attack(heroName, false);
        };
    }

    // Le coup d'un ennemi, reconnu par son nom dans l'IA
    private static String forEnemyMove(String enemyName, EnemyMove move, boolean phaseTwo) {
        String prefix = prefixOf(enemyName);
        if (prefix.equals("troll")) {
            if (move.type() == MoveType.SUMMON) {
                return "troll_p2_summon";
            }
            if (move.name().equals("Attaque 2") || move.name().equals("Attaque 3")) {
                return base(enemyName, phaseTwo) + "spell";
            }
            return base(enemyName, phaseTwo) + "punch";
        }
        return switch (prefix + " / " + move.name()) {
            case "dritos / Laser" -> "dritos_thunder";
            case "dritos / Soin" -> "dritos_heal";
            case "mramen / Attaque 2" -> "mramen_combo";
            case "mramen / Attaque 3" -> "mramen_ball";
            default -> attack(enemyName, phaseTwo);
        };
    }

    // Début des ids : "troll_p2_" pour le Troll en phase 2, sinon "<préfixe>_"
    private static String base(String name, boolean phaseTwo) {
        String prefix = prefixOf(name);
        if (prefix.equals("troll") && phaseTwo) {
            return "troll_p2_";
        }
        return prefix + "_";
    }
}