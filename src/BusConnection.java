import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class BusConnection {
    // Database setting
    // private static final String URL = "jdbc:mysql://localhost:3306/gtfs";
    private static final String URL = "jdbc:mysql://localhost:3306/transitor";
    private static final String USER = "root";
    // private static final String PASSWORD = "root";
    // private static final String PASSWORD = "your_new_password";

    Trip currBestTrip;
    Pair<Double, Double> startLocation;
    Pair<Double, Double> endLocation;
    ArrayList<Pair> pathCoordinates = new ArrayList<Pair>();

    Connection con;

    ArrayList<Trip> trips = new ArrayList<>();
    HashMap<Integer, Pair> stopToCoordinates = new HashMap<>();
    HashSet<Integer> usedRoutes = new HashSet<>();

    // list of acceptable destination bus stops' ids
    ArrayList<Integer> endStopIds = new ArrayList<>();

    // list of acceptable start bus stops' ids
    ArrayList<Integer> startStopIds = new ArrayList<>();

    // distance from a destination bus stop to the destination point in meters
    HashMap<Integer, Integer> distanceToEndStop = new HashMap<>();

    // distance from starting location to a start bus stop
    HashMap<Integer, Integer> distanceToStartStop = new HashMap<>();
    HashMap<Integer, Integer> routeToStartStop = new HashMap<>();
    HashMap<Integer, Integer> routeToEndStop = new HashMap<>();
    HashMap<Integer, Integer> routeToTrip = new HashMap<>();
    ArrayList<Trip> possibleTrips = new ArrayList<>();

    public BusConnection(Pair<Double, Double> startCoordinates, Pair<Double, Double> endCoordinates)
            throws SQLException {
        startLocation = startCoordinates;
        endLocation = endCoordinates;
        DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
        // String connectionUrl = "jdbc:mysql://localhost:3306/GTFS";
        String connectionUrl = URL;

        try {
            con = DriverManager.getConnection(connectionUrl, "root", PASSWORD);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void closestBusStops(double lat, double lon, int searchLimit, ArrayList<Integer> idList,
            HashMap<Integer, Integer> aerialDistanceToStop) throws SQLException {
        String query = "SELECT \n" +
                "  stop_id,\n" +
                "  stop_lat ,\n" +
                "  stop_lon,\n" +
                "  (\n" +
                "    6371000 * 2 * acos( sqrt( \n" +
                "      cos(radians( " + lat + ")) * cos(radians(stop_lat)) -- FIRST param IN radians your latitude\n" +
                "      * cos(radians(stop_lon) - radians(" + lon + ")) -- SECOND PARAMETER in radians your longitude\n"
                +
                "      + sin(radians(" + lat + ")) * sin(radians(stop_lat)) -- FIRST param IN radians your latitude\n" +
                "    ))\n" +
                "  ) AS distance\n" +
                "FROM\n" +
                "  stops \n" +
                "HAVING distance <= 850 \n" +
                "ORDER BY\n" +
                "  distance\n" +
                "LIMIT\n "
                + searchLimit + ";";

        DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int stopId = rs.getInt("stop_id");
                int distance = rs.getInt("distance");

                // add the coordinates of the bus stops to the hashmap
                stopToCoordinates.put(stopId,
                        new Pair<Double, Double>(rs.getDouble("stop_lat"), rs.getDouble("stop_lon")));

                idList.add(stopId);
                aerialDistanceToStop.put(stopId, distance);

            }
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void getRoutesFromStopId(int stopId, HashSet<Integer> routes, boolean isStart) throws SQLException {
        String query = "SELECT stop_times.stop_id, trips.trip_id, trips.route_id FROM stop_times " +
        // "LEFT JOIN GTFS.trips ON stop_times.trip_id = trips.trip_id " +
                "LEFT JOIN trips ON stop_times.trip_id = trips.trip_id " +
                "WHERE stop_id = " + stopId
                + " AND stop_times.departure_time > time('12:00:00') AND stop_times.departure_time <= time('13:30:00') "
                +
                "ORDER BY stop_times.departure_time ASC;";

        DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {

                // int routeID = rs.getInt("trips.route_id");
                int routeID = rs.getInt("trips.trip_id");

                // stop ids are sorted by distance, therefore first bus stop which contains
                // given route is the closest to the start/end location
                if (isStart) {
                    routeToStartStop.putIfAbsent(routeID, stopId);
                } else {
                    routeToEndStop.putIfAbsent(routeID, stopId);
                }

                // int tripID = rs.getInt("trips.trip_id");
                // routeToTrip.putIfAbsent(routeID, tripID);

                routes.add(routeID);
            }
        }
    }

    void getAllAcceptedRoutes(ArrayList<Integer> busStops, HashSet<Integer> availableRoutes, boolean isStart)
            throws SQLException {
        for (Integer stopId : busStops) {
            getRoutesFromStopId(stopId, availableRoutes, isStart);
        }
    }

    void calculateRoutes() throws SQLException {

        HashSet<Integer> availableStartRoutes = new HashSet<>();
        getAllAcceptedRoutes(startStopIds, availableStartRoutes, true);

        HashSet<Integer> availableEndRoutes = new HashSet<>();
        getAllAcceptedRoutes(endStopIds, availableEndRoutes, false);

        List<Integer> acceptedRoutes = availableStartRoutes.stream()
                .filter(availableEndRoutes::contains)
                .toList();

        for (int i = 0; i < acceptedRoutes.size(); i++) {
            Integer route = acceptedRoutes.get(i);

            Trip trip = new Trip(routeToStartStop.get(route), routeToEndStop.get(route), route);
            trips.add(trip);
        }
    }

    public static void main(String... args) throws SQLException {
        // Pair<Double, Double> s = new Pair<>(50.842615, 5.702866);
        // start coordinates
        Pair<Double, Double> s = new Pair<>(50.842150, 5.686080);
        // dest coordinates
        Pair<Double, Double> e = new Pair<>(50.837029, 5.712795);
        // 50.842150, 5.686080
        BusConnection x = new BusConnection(s, e);
        x.findBestTrip();

    }

    void findBestTrip() throws SQLException {
        closestBusStops(startLocation.first, startLocation.second, 5, startStopIds, distanceToStartStop);
        closestBusStops(endLocation.first, endLocation.second, 5, endStopIds, distanceToEndStop);
        calculateRoutes();

        // Ensure currBestTrip is not null
        if (currBestTrip == null) {
            throw new IllegalStateException("No valid trip found. currBestTrip is null.");
        }

        double exactWalkingDistance = (double) new ExactPathCalculator()
                .getPath(stopToCoordinates.get(currBestTrip.endId), endLocation).second;

        currBestTrip.cost -= currBestTrip.walkingTimeMinutes;
        currBestTrip.cost += (int) Math.ceil((exactWalkingDistance / 4500D) * 60D);

        getTripPathAndDisplay();
        System.out.println("The trip takes: " + currBestTrip.cost + " min");

        System.out.println("Trip's id: " + currBestTrip.tripId);
        System.out.println("Starting bus stop's id: " + currBestTrip.startId);
        System.out.println("Destination bus stop's id: " + currBestTrip.endId);
    }

    int getShapeIdOfTrip(Trip trip) throws SQLException {
        String query = "SELECT shape_id FROM trips WHERE trip_id = " + trip.tripId;

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int shapeLat = rs.getInt("shape_id");
                return shapeLat;
            }
        }

        throw new IllegalStateException("Could not find shape id of specified trip");
    }

    void getTripPathAndDisplay() throws SQLException {
        // get shapeId, shapeDistTravelled of the starting bus stop
        // get shapeDistTravelled of the ending bus stop

        // query all shapes between shapeDistTravelled of the starting bus stop and
        // shapeDistTravelled of the ending bus stop

        String query = "SELECT * FROM shapes s WHERE s.shape_dist_traveled " +
                "BETWEEN " +
                "(SELECT s1.shape_dist_traveled FROM stop_times s1 WHERE stop_id = " + currBestTrip.startId +
                " AND s1.trip_id = " + currBestTrip.tripId + " LIMIT 1) " +
                "AND " +
                "(SELECT s2.shape_dist_traveled FROM stop_times s2 WHERE stop_id = " + currBestTrip.endId +
                " AND s2.trip_id = " + currBestTrip.tripId + " LIMIT 1) " +
                "AND s.shape_id = " + getShapeIdOfTrip(currBestTrip);
        // AND shape id equal to shape id in the best trip

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double shapeLat = rs.getDouble("shape_pt_lat");
                double shapeLon = rs.getDouble("shape_pt_lon");
                Pair coordinates = new Pair(shapeLat, shapeLon);
                pathCoordinates.add(coordinates);
            }
        }

        displayBusPath();
    }

    void displayBusPath() {
        for (int i = 0; i < pathCoordinates.size() - 1; i++) {
            boolean isFirstIndex = i == 1 ? true : false;
            boolean isLastIndex = i == pathCoordinates.size() - 2 ? true : false;

            MapViewer.drawPath(
                    (double) pathCoordinates.get(i).first,
                    (double) pathCoordinates.get(i).second,
                    (double) pathCoordinates.get(i + 1).first,
                    (double) pathCoordinates.get(i + 1).second, isFirstIndex, isLastIndex);
        }
    }

    class Trip {
        int startId;
        int startStopSeq;
        int endStopSeq;
        int endId;
        int tripId;
        int cost;
        int walkingTimeMinutes;

        public Trip(int s, int e, int t) throws SQLException {
            startId = s;
            endId = e;
            tripId = t;
            startStopSeq = Integer.MAX_VALUE;
            calculateCost();
        }

        void calculateCost() throws SQLException {

            String query = "SELECT stop_times.stop_id, stop_times.stop_sequence, stop_times.departure_time FROM stop_times WHERE stop_id = "
                    + startId + " AND trip_id = " + tripId + ";";

            try (
                    PreparedStatement ps = con.prepareStatement(query);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int stopId = rs.getInt("stop_times.stop_id");
                    startStopSeq = rs.getInt("stop_times.stop_sequence");
                    Time arrivalTimeSql = rs.getTime("stop_times.departure_time");

                    LocalTime arrivalTime = arrivalTimeSql.toLocalTime();

                    LocalTime fixedTime = LocalTime.of(12,
                            (int) Math.ceil(((double) distanceToStartStop.get(stopId) / 3600D) * 60D));

                    Duration duration = Duration.between(fixedTime, arrivalTime);

                    // check if it's possible to get to the bus stop before bus's departure time
                    if (duration.isNegative()) {
                        cost = Integer.MAX_VALUE;
                        return;
                    }
                }
            }

            query = "SELECT stop_times.stop_id, stop_times.stop_sequence, stop_times.arrival_time FROM stop_times WHERE stop_id = "
                    + endId + " AND trip_id = " + tripId + ";";
            try (
                    PreparedStatement ps = con.prepareStatement(query);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int stopId = rs.getInt("stop_times.stop_id");
                    endStopSeq = rs.getInt("stop_times.stop_sequence");
                    if (endStopSeq < startStopSeq) {
                        cost = Integer.MAX_VALUE;
                        return;
                    }
                    Time arrivalTimeSql = rs.getTime("stop_times.arrival_time");

                    LocalTime arrivalTime = arrivalTimeSql.toLocalTime();

                    LocalTime fixedTime = LocalTime.of(12, 0);

                    Duration duration = Duration.between(fixedTime, arrivalTime);
                    cost = (int) duration.getSeconds() / 60
                            + (int) Math.ceil(((double) distanceToEndStop.get(stopId) / 3600D) * 60D);
                    if (currBestTrip == null || currBestTrip.cost > cost) {
                        currBestTrip = this;
                        walkingTimeMinutes = (int) Math.ceil(((double) distanceToEndStop.get(stopId) / 3600D) * 60D);
                    }
                }
            }

        }
    }

    class Location {
        double lat;
        double lon;

        public Location(double lat, double lon) {
            this.lat = lat;
            this.lon = lon;
        }
    }
}
