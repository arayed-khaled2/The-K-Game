package thek.view;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Les animations décrites dans animations.txt, lues une seule fois (sans JavaFX). */
public class AnimationCatalog {

    private static final String FILE = "/thek/assets/animations.txt";

    /**
     * Une animation : une bande horizontale d'images dans un fichier PNG.
     * @param id le nom de l'animation, par exemple "chef_idle"
     * @param file le chemin du PNG dans le dossier assets
     * @param width la largeur d'une image
     * @param height la hauteur d'une image
     * @param frames le nombre d'images
     * @param durations la durée de chaque image, en millisecondes
     * @param offsetX le décalage en x par rapport au sprite 100x100
     * @param offsetY le décalage en y par rapport au sprite 100x100
     */
    public record Animation(String id, String file, int width, int height, int frames,
            int[] durations, int offsetX, int offsetY) {

        /** {@return la durée totale de l'animation, en millisecondes} */
        public long totalDuration() {
            long total = 0;
            for (int duration : durations) {
                total += duration;
            }
            return total;
        }
    }

    private final Map<String, Animation> animations = new HashMap<>();

    /**
     * Lit le fichier animations.txt.
     * @throws IllegalStateException si le fichier manque ou si une ligne est fausse
     */
    public AnimationCatalog() {
        InputStream input = AnimationCatalog.class.getResourceAsStream(FILE);
        if (input == null) {
            throw new IllegalStateException("Fichier introuvable : " + FILE);
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                // On saute les lignes vides et les commentaires
                if (!line.isBlank() && !line.startsWith("#")) {
                    Animation animation = parse(line);
                    animations.put(animation.id(), animation);
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lecture impossible : " + FILE, e);
        }
    }

    /**
     * Cherche une animation.
     * @param id le nom de l'animation, par exemple "chef_idle"
     * @return l'animation
     * @throws IllegalArgumentException si elle n'existe pas
     */
    public Animation get(String id) {
        Animation animation = animations.get(id);
        if (animation == null) {
            throw new IllegalArgumentException("Animation inconnue : " + id);
        }
        return animation;
    }

    /**
     * Indique si une animation existe.
     * @param id le nom de l'animation
     * @return true si elle est dans animations.txt
     */
    public boolean has(String id) {
        return animations.containsKey(id);
    }

    // Une ligne : id;fichier;largeur;hauteur;images;durees_ms;decalage_x;decalage_y
    private static Animation parse(String line) {
        String[] parts = line.split(";");
        if (parts.length != 8) {
            throw new IllegalStateException("Ligne invalide : " + line);
        }
        int frames = Integer.parseInt(parts[4].trim());
        String[] times = parts[5].split(",");
        if (times.length != frames) {
            throw new IllegalStateException("Mauvais nombre de durées : " + line);
        }
        int[] durations = new int[frames];
        for (int i = 0; i < frames; i++) {
            durations[i] = Integer.parseInt(times[i].trim());
        }
        return new Animation(parts[0].trim(), parts[1].trim(),
                Integer.parseInt(parts[2].trim()), Integer.parseInt(parts[3].trim()),
                frames, durations,
                Integer.parseInt(parts[6].trim()), Integer.parseInt(parts[7].trim()));
    }
}