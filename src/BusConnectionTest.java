import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.sql.SQLException;

public class BusConnectionTest {

    @Test
    public void testTripCost() throws SQLException {
        // Define start and end coordinates corresponding to the given postcodes
        Pair<Double, Double> startCoordinates = new Pair<>(50.85180967, 5.689059903); // Coordinates for postcode 6211SJ
        Pair<Double, Double> endCoordinates = new Pair<>(50.85151112, 5.718196996);   // Coordinates for postcode 6224GW
        
        // Create a BusConnection instance
        BusConnection busConnection = new BusConnection(startCoordinates, endCoordinates);

        // Invoke the method to find the best trip
        boolean tripFound = busConnection.findBestTrip(4);

        // Assert that a trip was found
        assertEquals(true, tripFound, "Trip should be found");

        // Check the trip cost
        int expectedTripCost = 25;
        assertEquals(expectedTripCost, BusConnection.currBestTrip.cost, "Trip cost should be 25 minutes");
    }

    @Test
    public void testTripCostFor6211LJTo6222AM() throws SQLException {
        Pair<Double, Double> startCoordinates = new Pair<>(50.848, 5.684); // Coordinates for postcode 6211LJ
        Pair<Double, Double> endCoordinates = new Pair<>(50.860, 5.701);   // Coordinates for postcode 6222AM
        
        BusConnection busConnection = new BusConnection(startCoordinates, endCoordinates);

        boolean tripFound = busConnection.findBestTrip(4);

        assertEquals(true, tripFound, "Trip should be found");

        int expectedTripCost = 20; // Hypothetical expected cost
        assertEquals(expectedTripCost, BusConnection.currBestTrip.cost, "Trip cost should be 20 minutes");
    }

    @Test
    public void testTripCostFor6221GATo6216SG() throws SQLException {
        Pair<Double, Double> startCoordinates = new Pair<>(50.847, 5.717); // Coordinates for postcode 6221GA
        Pair<Double, Double> endCoordinates = new Pair<>(50.860, 5.675);   // Coordinates for postcode 6216SG
        
        BusConnection busConnection = new BusConnection(startCoordinates, endCoordinates);

        boolean tripFound = busConnection.findBestTrip(4);

        assertEquals(true, tripFound, "Trip should be found");

        int expectedTripCost = 15; // Hypothetical expected cost
        assertEquals(expectedTripCost, BusConnection.currBestTrip.cost, "Trip cost should be 15 minutes");
    }

    @Test
    public void testTripCostFor6213ACTo6214BA() throws SQLException {
        Pair<Double, Double> startCoordinates = new Pair<>(50.855, 5.696); // Coordinates for postcode 6213AC
        Pair<Double, Double> endCoordinates = new Pair<>(50.859, 5.688);   // Coordinates for postcode 6214BA
        
        BusConnection busConnection = new BusConnection(startCoordinates, endCoordinates);

        boolean tripFound = busConnection.findBestTrip(4);

        assertEquals(true, tripFound, "Trip should be found");

        int expectedTripCost = 18; // Hypothetical expected cost
        assertEquals(expectedTripCost, BusConnection.currBestTrip.cost, "Trip cost should be 18 minutes");
    }

    @Test
    public void testTripCostFor6225AATo6227AX() throws SQLException {
        Pair<Double, Double> startCoordinates = new Pair<>(50.857, 5.723); // Coordinates for postcode 6225AA
        Pair<Double, Double> endCoordinates = new Pair<>(50.842, 5.754);   // Coordinates for postcode 6227AX
        
        BusConnection busConnection = new BusConnection(startCoordinates, endCoordinates);

        boolean tripFound = busConnection.findBestTrip(4);

        assertEquals(true, tripFound, "Trip should be found");

        int expectedTripCost = 22; // Hypothetical expected cost
        assertEquals(expectedTripCost, BusConnection.currBestTrip.cost, "Trip cost should be 22 minutes");
    }

    @Test
    public void testTripCostFor6218CJTo6215JP() throws SQLException {
        Pair<Double, Double> startCoordinates = new Pair<>(50.870, 5.693); // Coordinates for postcode 6218CJ
        Pair<Double, Double> endCoordinates = new Pair<>(50.848, 5.713);   // Coordinates for postcode 6215JP
        
        BusConnection busConnection = new BusConnection(startCoordinates, endCoordinates);

        boolean tripFound = busConnection.findBestTrip(4);

        assertEquals(true, tripFound, "Trip should be found");

        int expectedTripCost = 24; // Hypothetical expected cost
        assertEquals(expectedTripCost, BusConnection.currBestTrip.cost, "Trip cost should be 24 minutes");
    }
}
