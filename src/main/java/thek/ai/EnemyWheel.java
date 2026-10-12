package thek.ai;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Roue pondérée invisible utilisée par l'IA pour choisir une option au hasard.
 * @param <T> le type des options de la roue
 */
public class EnemyWheel<T> {

    // LinkedHashMap garde l'ordre d'ajout, pour des tirages reproductibles
    private final Map<T, Double> options = new LinkedHashMap<>();

    /** Crée une roue vide. */
    public EnemyWheel() {
    }

    /**
     * Ajoute une option avec son poids.
     * @param option l'option à ajouter
     * @param weight son poids, strictement positif
     * @throws IllegalArgumentException si le poids n'est pas positif ou si l'option existe déjà
     */
    public void add(T option, double weight) {
        Objects.requireNonNull(option, "option");
        if (weight <= 0) {
            throw new IllegalArgumentException("Le poids doit être positif : " + weight);
        }
        if (options.containsKey(option)) {
            throw new IllegalArgumentException("Option déjà présente : " + option);
        }
        options.put(option, weight);
    }

    /**
     * Tire une option parmi toutes celles de la roue.
     * @param random le générateur aléatoire
     * @return l'option tirée
     * @throws IllegalStateException si la roue est vide
     */
    public T spin(Random random) {
        return spin(random, Set.of());
    }

    /**
     * Tire une option en ignorant les options exclues.
     * @param random le générateur aléatoire
     * @param excluded les options à ignorer pour ce tirage
     * @return l'option tirée
     * @throws IllegalStateException si aucune option n'est disponible
     */
    public T spin(Random random, Set<T> excluded) {
        Objects.requireNonNull(random, "random");
        Objects.requireNonNull(excluded, "excluded");

        double total = totalWeight(excluded);
        if (total == 0) {
            throw new IllegalStateException("Aucune option disponible");
        }

        // On tire un nombre entre 0 et le total, puis on cherche la part où il tombe
        double roll = random.nextDouble() * total;
        T lastAvailable = null;
        for (Map.Entry<T, Double> entry : options.entrySet()) {
            if (excluded.contains(entry.getKey())) {
                continue;
            }
            lastAvailable = entry.getKey();
            roll -= entry.getValue();
            if (roll < 0) {
                return entry.getKey();
            }
        }
        // Sécurité contre les arrondis des nombres à virgule
        return lastAvailable;
    }

    /**
     * Calcule la probabilité d'une option une fois les exclusions retirées.
     * @param option l'option dont on veut la probabilité
     * @param excluded les options à ignorer
     * @return une probabilité entre 0 et 1
     */
    public double getProbability(T option, Set<T> excluded) {
        Objects.requireNonNull(excluded, "excluded");
        if (!options.containsKey(option) || excluded.contains(option)) {
            return 0;
        }
        return options.get(option) / totalWeight(excluded);
    }

    // Additionne les poids des options qui ne sont pas exclues
    private double totalWeight(Set<T> excluded) {
        double total = 0;
        for (Map.Entry<T, Double> entry : options.entrySet()) {
            if (!excluded.contains(entry.getKey())) {
                total += entry.getValue();
            }
        }
        return total;
    }
}