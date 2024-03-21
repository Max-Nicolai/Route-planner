import java.lang.Math;
import java.util.ArrayList;

public class DistanceCalculator {

    static double lat1; // Latitude of first postal code
    static double lon1; // Longitude of first postal code
    static double lat2;
    static double lon2;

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

    public static double[] findCoordinates(String postcode) {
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
        lat1 = latitude0;
        lat2 = latitude1;
        lon1 = longitude0;
        lon2 = longitude1;

        MapViewer.initializeMap();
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

    public static int minsToWalk(double distance) {
        double pace = 5; // assumes you walk 5 km/hour
        return (int) Math.ceil((distance / pace) * 60);
    }

    public static int minsToBike(double distance) {
        double pace = 15; // assumes you bike 15 km/hour
        return (int) Math.ceil((distance / pace) * 60);
    }

    public static double calculateDistancePath(double[] coordinates0, double[] coordinates1) {
        ExactPathCalculator exactPath = new ExactPathCalculator();
        double distance = 0;
        Pair<ArrayList<Pair<Double, Double>>, Double> res = exactPath.getPath(
                new Pair<>(coordinates0[0], coordinates0[1]),
                new Pair<>(coordinates1[0], coordinates1[1]));

        for (int i = 1; i < res.first.size() - 1; i++) {

            distance += calculateDistance(
                    res.first.get(i).first,
                    res.first.get(i).second,
                    res.first.get(i + 1).first,
                    res.first.get(i + 1).second);
        }
        return distance;
    }
}