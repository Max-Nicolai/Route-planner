import java.lang.Math;

public class DistanceCalculator {

    static double lat1 = 50.8513682; // Latitude of first postal code
    static double lon1 = 5.6909725; // Longitude of first postal code
    static double lat2 = 50.47898; // Latitude of second postal code
    static double lon2 = 5.590973;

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
        DistanceCalculator distanceCalculator = new DistanceCalculator();
        distanceCalculator.findCoordinates("6221VA");
    }

    public double[] findCoordinates(String postcode) {
        // PostalCodeFinder finder = new
        // PostalCodeFinder("resources/MassZipLatLon.csv");
        AddressFinder finder = new AddressFinder("resources/MassZipLatLon.csv");

        String[] latLng = finder.findLatLngByPostalCode(postcode);
        if (latLng.length == 2) {
            System.out.println("Latitude: " + latLng[0] + ", Longitude: " + latLng[1]);
        }

        double result[] = new double[2];
        result[0] = Double.parseDouble(latLng[0]);
        result[1] = Double.parseDouble(latLng[1]);

        return result;
    }

    public static void init(double latitude0, double longitude0, double latitude1, double longitude1) {
        // Example coordinates for two postal codes in Maastricht
        // Longitude of second postal code
        lat1 = latitude0;
        lat2 = latitude1;
        lon1 = longitude0;
        lon2 = longitude1;

        // Calculate distance
        double distance = calculateDistance(latitude0, longitude0, latitude1, longitude1);

        MapViewerWithRoadsExample.initializeMap();
        MapViewerWithRoadsExample.drawPath(latitude0, longitude0, latitude1, longitude1);

        // Output distance
    }

    public static double getlat1() {
        return lat1;
    }

    public static double getlat2() {
        return lat2;
    }

    public static double getlon1() {
        return lon1;
    }

    public static double getlon2() {
        return lon2;
    }
}