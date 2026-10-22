package thek.level;

import java.util.ArrayList;
import java.util.List;

/** La carte entière : trois nœuds en ligne, du Dritos jusqu'au boss. */
public class WorldMap {

    private final List<MapNode> nodes = new ArrayList<>();

    /** Crée la carte avec seul le premier nœud disponible. */
    public WorldMap() {
        nodes.add(new MapNode(1, "Dritos", false));
        nodes.add(new MapNode(2, "Mramen", false));
        nodes.add(new MapNode(3, "Troll de Voralf", true));
        reset();
    }

    /** Remet la carte comme au début, pour une nouvelle partie. */
    public void reset() {
        for (MapNode node : nodes) {
            node.lock();
        }
        nodes.get(0).unlock();
    }

    /** {@return une copie non modifiable des nœuds, dans l'ordre} */
    public List<MapNode> getNodes() {
        return List.copyOf(nodes);
    }

    /**
     * Cherche un nœud par son numéro.
     * @param id le numéro du nœud, de 1 à 3
     * @return le nœud trouvé
     * @throws IllegalArgumentException si le nœud n'existe pas
     */
    public MapNode getNode(int id) {
        for (MapNode node : nodes) {
            if (node.getId() == id) {
                return node;
            }
        }
        throw new IllegalArgumentException("Nœud inconnu : " + id);
    }

    /** {@return les nœuds que l'équipe peut jouer maintenant} */
    public List<MapNode> getAvailableNodes() {
        List<MapNode> available = new ArrayList<>();
        for (MapNode node : nodes) {
            if (node.isAvailable()) {
                available.add(node);
            }
        }
        return available;
    }

    /**
     * Termine un nœud quand l'équipe a gagné son combat, puis débloque le suivant.
     * @param id le numéro du nœud gagné
     * @throws IllegalArgumentException si le nœud n'existe pas
     * @throws IllegalStateException si le nœud n'est pas disponible
     */
    public void complete(int id) {
        MapNode node = getNode(id);
        node.complete();
        // Le nœud suivant est juste après dans la liste
        int index = nodes.indexOf(node);
        if (index + 1 < nodes.size()) {
            nodes.get(index + 1).unlock();
        }
    }

    /** {@return true si le boss a été vaincu} */
    public boolean isFinished() {
        for (MapNode node : nodes) {
            if (node.isBoss() && node.isCompleted()) {
                return true;
            }
        }
        return false;
    }

    /** {@return le nombre de nœuds terminés} */
    public int getCompletedCount() {
        int count = 0;
        for (MapNode node : nodes) {
            if (node.isCompleted()) {
                count++;
            }
        }
        return count;
    }
}
