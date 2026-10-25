package thek.view;

import java.util.Map;

import thek.ai.EnemyMove;
import thek.ai.MoveType;
import thek.battle.Action;
import thek.battle.AttackAction;
import thek.battle.EnemyAction;
import thek.battle.ItemAction;
import thek.battle.SkillAction;
import thek.model.Combatant;

/** Les textes du combat : la phrase de chaque action et les noms numérotés (sans JavaFX). */
public final class ActionText {

    // Classe utilitaire : on ne crée pas d'objet ActionText
    private ActionText() {
    }

    /**
     * Donne le nom affiché d'un perso quand il y en a plusieurs du même nom.
     * @param name le nom du perso dans le model, par exemple "Dritos"
     * @param index sa place, à partir de 0
     * @return le nom numéroté, par exemple « Dritos 2 »
     */
    public static String numbered(String name, int index) {
        return name + " " + (index + 1);
    }

    /**
     * Écrit la phrase de l'action, par exemple « Le Chef attaque le Dritos 1 ».
     * @param action l'action jouée
     * @param names le nom affiché de chaque perso, par exemple « Dritos 1 »
     * @return la phrase
     */
    public static String sentence(Action action, Map<Combatant, String> names) {
        Combatant actor = action.getActor();
        String start = "Le " + nameOf(actor, names);
        if (action instanceof AttackAction attack) {
            return start + " attaque le " + nameOf(attack.getTarget(), names);
        }
        if (action instanceof SkillAction skillAction) {
            return start + " utilise " + skillAction.getSkill().getName()
                    + onTarget(actor, skillAction.getTarget(), names);
        }
        if (action instanceof ItemAction item) {
            return start + " utilise " + item.getPotion().getDisplayName()
                    + onTarget(actor, item.getTarget(), names);
        }
        if (action instanceof EnemyAction enemyAction) {
            EnemyMove move = enemyAction.getMove();
            if (move.type() == MoveType.HEAL_SELF) {
                return start + " se soigne";
            }
            if (move.type() == MoveType.SUMMON) {
                return start + " invoque un Figlin";
            }
            String target = nameOf(enemyAction.getTarget(), names);
            if (move.name().startsWith("Attaque")) {
                return start + " attaque le " + target;
            }
            return start + " utilise " + move.name() + " sur le " + target;
        }
        return start + " agit";
    }

    // « sur le Dragon », « sur lui-même », ou rien pour une compétence de groupe
    private static String onTarget(Combatant actor, Combatant target,
            Map<Combatant, String> names) {
        if (target == null) {
            return "";
        }
        if (target == actor) {
            return " sur lui-même";
        }
        return " sur le " + nameOf(target, names);
    }

    // Le nom affiché, ou le nom du model si on ne le connaît pas
    private static String nameOf(Combatant combatant, Map<Combatant, String> names) {
        return names.getOrDefault(combatant, combatant.getName());
    }
}