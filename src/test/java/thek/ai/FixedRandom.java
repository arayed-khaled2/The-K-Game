package thek.ai;

import java.util.Random;

// Outil pour les tests : crée de faux générateurs dont le tirage est connu à l'avance
final class FixedRandom {

    private FixedRandom() {
    }

    // Renvoie un Random dont nextDouble() donne toujours la même valeur
    static Random of(double value) {
        return new Random() {
            @Override
            public double nextDouble() {
                return value;
            }
        };
    }
}