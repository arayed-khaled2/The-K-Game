package thek.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import thek.model.Enemy;
import thek.model.Hero;

/** Cerveau d'un ennemi (pattern Strategy) : chaque type d'ennemi a sa propre façon de choisir. */
public interface EnemyBehavior {

    /**
     * Choisit le coup que l'ennemi va jouer ce tour-ci.
     * @param self l'ennemi qui joue
     * @param allies les autres ennemis encore sur le terrain
     * @param random le générateur aléatoire
     * @return le coup choisi
     */
    EnemyMove chooseMove(Enemy self, List<Enemy> allies, Random random);

    /**
     * Choisit au hasard la cible d'une attaque parmi les héros encore en vie.
     * @param heroes tous les héros de l'équipe
     * @param random le générateur aléatoire
     * @return le héros visé
     * @throws IllegalStateException si aucun héros n'est en vie
     */
    default Hero chooseTarget(List<Hero> heroes, Random random) {
        // On garde seulement les héros encore debout
        List<Hero> alive = new ArrayList<>();
        for (Hero hero : heroes) {
            if (hero.isAlive()) {
                alive.add(hero);
            }
        }
        if (alive.isEmpty()) {
            throw new IllegalStateException("Aucun héros en vie");
        }
        return alive.get(random.nextInt(alive.size()));
    }
}