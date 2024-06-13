
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

public class ExactPathCalculatorTest {
    private ExactPathCalculator calculator;

    @Before
    public void setUp() {
        calculator = new ExactPathCalculator(); // Initialize your calculator here
    }


    
    @Test
    public void testDijkstraDirectPath() {
        // Create nodes and adjacency lists
        Node node1 = new Node(1L, new ArrayList<>(), new Geometry()); // Replace with actual node structure
        Node node2 = new Node(2L, new ArrayList<>(), new Geometry());
        Node node3 = new Node(3L, new ArrayList<>(), new Geometry());

        node1.adjList.add(new Pair<>(node2, 5.0)); // Example adjacency with weight 5.0
        node2.adjList.add(new Pair<>(node3, 10.0));
        node1.adjList.add(new Pair<>(node3, 15.0));

        // Assuming node1 is source and node3 is destination
        Pair<ArrayList<Long>, Double> result = calculator.dijkstra(node1, node3);

        assertNotNull("Result should not be null", result);
        assertFalse("Path list should not be empty", result.first.isEmpty());
        assertTrue("Distance should be non-negative", result.second >= 0);

        // Validate the path and distance
        assertEquals("Unexpected path length", 2, result.first.size()); // Expecting node1 -> node3
        assertEquals("Unexpected distance", 15.0, result.second, 0.001); // Verify the computed distance
    }
    
        @Test
    public void testGetPath() {
        Pair<Double, Double> start = new Pair<>(50.9272391, 5.6877452);
        Pair<Double, Double> dest = new Pair<>(50.7760463, 5.7882736);

        Pair<ArrayList<Pair<Double, Double>>, Double> path = calculator.getPath(start, dest);

        assertNotNull(path);
        assertFalse(path.first.isEmpty());
        assertTrue(path.second >= 0);
    }

}
