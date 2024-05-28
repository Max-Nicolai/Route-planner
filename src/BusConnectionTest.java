import org.junit.Test;
import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class BusConnectionTest {

        @Test
        public void closestBusStops() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));
                ArrayList<Integer> idList = new ArrayList<>();
                HashMap<Integer, Integer> aerialDistanceToStop = new HashMap<>();

                // Call the method
                busConnection.closestBusStops(50.842615, 5.702866, 5, idList, aerialDistanceToStop);

                // Assertions
                Assertions.assertNotNull(busConnection.stopToCoordinates);
                Assertions.assertFalse(busConnection.stopToCoordinates.isEmpty());
                Assertions.assertFalse(idList.isEmpty());
                Assertions.assertFalse(aerialDistanceToStop.isEmpty());
        }

        @Test
        public void getRoutesFromStopId() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));
                HashSet<Integer> routes = new HashSet<>();

                // Call the method
                busConnection.getRoutesFromStopId(123, routes, true);

                // Assertions
                Assertions.assertNotNull(routes);
                Assertions.assertFalse(routes.isEmpty());
        }

        @Test
        public void getAllAcceptedRoutes() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));
                ArrayList<Integer> busStops = new ArrayList<>();
                HashSet<Integer> availableRoutes = new HashSet<>();

                // Call the method
                busConnection.getAllAcceptedRoutes(busStops, availableRoutes, true);

                // Assertions
                Assertions.assertNotNull(availableRoutes);
                Assertions.assertFalse(availableRoutes.isEmpty());
        }

        @Test
        public void calculateRoutes() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));

                // Call the method
                busConnection.calculateRoutes();

                // Assertions
                Assertions.assertNotNull(busConnection.trips);
                Assertions.assertFalse(busConnection.trips.isEmpty());
        }

        @Test
        public void findBestTrip() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));
                busConnection.closestBusStops(50.842615, 5.702866, 5, busConnection.startStopIds,
                                busConnection.distanceToStartStop);
                busConnection.closestBusStops(50.837029, 5.712795, 5, busConnection.endStopIds,
                                busConnection.distanceToEndStop);
                busConnection.calculateRoutes();

                // Call the method
                busConnection.findBestTrip(5);

                // Assertions
                Assertions.assertNotNull(busConnection.currBestTrip);
                Assertions.assertTrue(busConnection.currBestTrip.cost > 0);
                Assertions.assertTrue(busConnection.currBestTrip.tripId > 0);
                Assertions.assertTrue(busConnection.currBestTrip.startId > 0);
                Assertions.assertTrue(busConnection.currBestTrip.endId > 0);
        }

        @Test
        public void calculateCost() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));
                BusConnection.Trip trip = busConnection.new Trip(123, 456, 789);

                // Call the method
                trip.calculateCost();

                // Assertions
                Assertions.assertTrue(trip.cost >= 0);
        }

        @Test
        public void findBestTrip_NoRoutesAvailable() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));
                busConnection.startStopIds.add(123); // Adding a start stop for testing
                busConnection.endStopIds.add(456); // Adding an end stop for testing
                // No routes available

                // Call the method
                busConnection.findBestTrip(5);

                // Assertions
                Assertions.assertNull(busConnection.currBestTrip);
        }

        @Test
        public void calculateCost_NegativeDuration() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));
                BusConnection.Trip trip = busConnection.new Trip(123, 456, 789);
                trip.startId = 123; // Set startId for testing
                trip.endId = 456; // Set endId for testing
                // Assuming duration is negative

                // Call the method
                trip.calculateCost();

                // Assertions
                Assertions.assertEquals(Integer.MAX_VALUE, trip.cost);
        }

        @Test
        public void calculateCost_ShortWalkingDistance() throws SQLException {
                // Test data
                BusConnection busConnection = new BusConnection(new Pair<>(50.842615, 5.702866),
                                new Pair<>(50.837029, 5.712795));
                BusConnection.Trip trip = busConnection.new Trip(123, 456, 789);
                trip.startId = 123; // Set startId for testing
                trip.endId = 456; // Set endId for testing
                // Assuming short walking distance

                // Call the method
                trip.calculateCost();

                // Assertions
                Assertions.assertTrue(trip.cost >= 0);
        }
}
