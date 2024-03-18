import java.lang.Math;


public class DistanceCalculator {

    // Radius of the Earth in kilometers
    private static final double EARTH_RADIUS = 6371; 

    // Function to calculate distance using Haversine formula
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // Convert latitude and longitude from degrees to radians
        lat1 = Math.toRadians(lat1);
        lon1 = Math.toRadians(lon1);
        lat2 = Math.toRadians(lat2);
        lon2 = Math.toRadians(lon2);

        // Haversine formula
        double dlon = lon2 - lon1;
        double dlat = lat2 - lat1;
        double a = Math.pow(Math.sin(dlat / 2), 2) + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dlon / 2), 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = EARTH_RADIUS * c;

        return distance;
    }

    public static void main(String[] args) {
        // Example coordinates for two postal codes in Maastricht
        long lat1 = (long) 50.8499; // Latitude of first postal code
        long lon1 = (long)5.6873; // Longitude of first postal code
        long lat2 = (long)51.8483; // Latitude of second postal code
        long lon2 = (long)5.7843; // Longitude of second postal code

        // Calculate distance
        double distance = calculateDistance(lat1, lon1, lat2, lon2);

        MapViewerWithRoadsExample.RoadPainter.drawPath(lat1, lon1, lat2, lon2);

        // Output distance
        System.out.println("Distance between the two postal codes: " + distance + " km");
    }
}