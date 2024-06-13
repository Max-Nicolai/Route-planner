// DistanceCalculatorTest.java
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertArrayEquals;
import org.junit.Test;

public class DistanceCalculatorTest {

    @Test
    public void testCalculateDistance() {
        double lat1 = 34.0522;
        double lon1 = -118.2437;
        double lat2 = 40.7128;
        double lon2 = -74.0060;
        double expectedDistance = 3935.74; // The distance in kilometers between Los Angeles and New York City

        double distance = DistanceCalculator.calculateDistance(lat1, lon1, lat2, lon2);
        assertEquals(expectedDistance, distance, 0.01);
    }

    @Test
    public void testMinsToWalk() {
        double distance = 10; // 10 kilometers
        int expectedMinutes = 120; // 2 hours or 120 minutes at a pace of 5 km/hour

        int minutes = DistanceCalculator.minsToWalk(distance);
        assertEquals(expectedMinutes, minutes);
    }

    @Test
    public void testMinsToBike() {
        double distance = 30; // 30 kilometers
        int expectedMinutes = 120; // 2 hours or 120 minutes at a pace of 15 km/hour

        int minutes = DistanceCalculator.minsToBike(distance);
        assertEquals(expectedMinutes, minutes);
    }

    @Test
    public void testInit() {
        double lat1 = 34.0522;
        double lon1 = -118.2437;
        double lat2 = 40.7128;
        double lon2 = -74.0060;

        DistanceCalculator.init(lat1, lon1, lat2, lon2);

        assertEquals(lat1, DistanceCalculator.getlat1(), 0.001);
        assertEquals(lon1, DistanceCalculator.getlon1(), 0.001);
        assertEquals(lat2, DistanceCalculator.getlat2(), 0.001);
        assertEquals(lon2, DistanceCalculator.getlon2(), 0.001);
    }

    // Assuming you have implemented the findCoordinates method correctly and AddressFinder class is working.
    @Test
    public void testFindCoordinates() {
        // This is a mock test and may not work unless AddressFinder and the file are correctly implemented.
        String postcode = "6211AL";
        double[] expectedCoordinates = {50.85523285, 5.692237193}; // Replace with actual expected coordinates

        double[] coordinates = DistanceCalculator.findCoordinates(postcode);
        assertArrayEquals(expectedCoordinates, coordinates, 0.001);
    }
}