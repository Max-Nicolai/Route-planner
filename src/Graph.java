import java.util.ArrayList;
import java.util.List;

public class Graph {
    private final List<Vertex> vertexes;
    private final List<Edge> edges;

    public Graph(List<Vertex> vertexes, List<Edge> edges) {
        this.vertexes = vertexes;
        this.edges = edges;
    }

    public List<Vertex> getVertexes() {
        return vertexes;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    // Returns true when there’s an edge from x to y
    public boolean adjacent(String x, String y) {
        // check if any edge matches with two vertices
        for (Edge edge : edges) {
            if (edge.getSource().getId() == x && edge.getDestination().getId() == y) {
                return true;
            }
        }

        return false;
    }

    // Returns all neighbours of a given vertex
    // !!!
    // out-neighbors are vertices that are reached by the given vertex
    // in-neighbors are vertices that reach the given vertex

    public List<Vertex> getNeighbours(String vertex) {
        List<Vertex> neighbors = new ArrayList<Vertex>();

        for (Edge edge : edges) {
            if (edge.getSource().getId() == vertex) {
                neighbors.add(edge.getSource());
            }
            if (edge.getDestination().getId() == vertex) {
                neighbors.add(edge.getDestination());
            }
        }

        if (!neighbors.isEmpty()) {
            return neighbors;
        }

        return null;
    }

}