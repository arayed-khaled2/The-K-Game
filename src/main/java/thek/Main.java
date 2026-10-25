package thek;

import javafx.application.Application;
import thek.view.TheKApp;

/** Point d'entrée du jeu : lance la fenêtre JavaFX. */
public final class Main {

    // Classe de lancement : on ne crée pas d'objet Main
    private Main() {
    }

    /**
     * Lance le jeu.
     * @param args les arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        Application.launch(TheKApp.class, args);
    }
}