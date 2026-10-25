package thek.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import thek.ai.EnemyFactory;
import thek.ai.EnemyUnit;
import thek.battle.Action;
import thek.battle.AttackAction;
import thek.battle.Battle;
import thek.battle.SkillAction;
import thek.model.Chef;
import thek.model.Combatant;
import thek.model.Dragon;
import thek.model.Hero;
import thek.model.MadSorcerer;

@DisplayName("ActionText")
class ActionTextTest {

    private final Chef chef = new Chef();
    private final MadSorcerer sorcerer = new MadSorcerer();
    private final List<Hero> heroes = List.of(chef, sorcerer, new Dragon());
    private final EnemyUnit dritos = EnemyFactory.createDritos();
    private final Battle battle = new Battle(heroes, List.of(dritos), new Random(1));
    private final Map<Combatant, String> names = new HashMap<>();

    @Nested
    @DisplayName("Phrases")
    class Sentences {

        @Test
        @DisplayName("utilise le nom affiché des persos")
        void attackSentence() {
            names.put(dritos.enemy(), "Dritos 1");

            Action attack = AttackAction.basic(chef, dritos.enemy());

            assertEquals("Le Chef attaque le Dritos 1", ActionText.sentence(attack, names));
        }

        @Test
        @DisplayName("nomme la compétence et sa cible")
        void skillSentence() {
            Action heal = new SkillAction(battle, chef, chef.getSkill("Burgheal"), chef);
            Action onSorcerer = new SkillAction(battle, chef, chef.getSkill("Burgheal"), sorcerer);

            assertEquals("Le Chef utilise Burgheal sur lui-même",
                    ActionText.sentence(heal, names));
            assertEquals("Le Chef utilise Burgheal sur le Sorcier fou",
                    ActionText.sentence(onSorcerer, names));
        }
    }

    @Nested
    @DisplayName("Noms numérotés")
    class Numbered {

        @Test
        @DisplayName("la place 0 donne « Dritos 1 », la place 1 donne « Figlin 2 »")
        void numbered() {
            assertEquals("Dritos 1", ActionText.numbered("Dritos", 0));
            assertEquals("Figlin 2", ActionText.numbered("Figlin", 1));
        }
    }
}