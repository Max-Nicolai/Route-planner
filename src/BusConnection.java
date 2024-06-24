import java.sql.*;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JOptionPane;

import io.github.cdimascio.dotenv.Dotenv;

public class BusConnection
{
    // Database setting
    Dotenv dotenv = Dotenv.load();
    String URL = dotenv.get("DB_URL");
    String USER = dotenv.get("DB_USER");
    String PASSWORD = dotenv.get("DB_PASSWORD");
    static Trip currBestTrip;
    Pair<Double, Double> startLocation;
    Pair<Double, Double> endLocation;
    ArrayList<Pair<Double, Double>> pathCoordinates = new ArrayList<>();
    ArrayList<Trip> trips = new ArrayList<>();
    HashMap<Integer, Pair> stopToCoordinates = new HashMap<>();
    HashSet<Integer> usedRoutes = new HashSet<>();

    int searchLimitForTest = 4;
    String startTime;
    String endTime;
    Time bestTripArrivalTime = Time.valueOf("12:00:00");

    // list of acceptable start and destination bus stops' ids
//    public static ArrayList<Integer> startStopIds;
//    public static ArrayList<Integer> endStopIds;
    ArrayList<Integer> startStopIds = new ArrayList<>();
    ArrayList<Integer> endStopIds = new ArrayList<>();

    // distance from a destination bus stop to the destination point in meters
    HashMap<Integer, Integer> distanceToEndStop = new HashMap<>();

    // distance from starting location to a start bus stop
    HashMap<Integer, Integer> distanceToStartStop = new HashMap<>();
    HashMap<Integer, Integer> routeToStartStop = new HashMap<>();
    HashMap<Integer, Integer> routeToEndStop = new HashMap<>();
    HashMap<Integer, Integer> routeToTrip = new HashMap<>();
    ArrayList<Trip> possibleTrips = new ArrayList<>();
    static HashMap<Integer, BusInfo> busInfo = new HashMap<>();
    HashMap<Integer, Trip> stopToTransfer = new HashMap<>();
    HashMap<Integer, Trip> tripToTransfer = new HashMap<>();

    static boolean isTooLate = false;
    static boolean isTesting = false;

    public BusConnection(Pair<Double, Double> startCoordinates, Pair<Double, Double> endCoordinates, String startTime, String endTime, int searchLimitForTest)
            throws SQLException
    {
        startLocation = startCoordinates;
        endLocation = endCoordinates;
        this.searchLimitForTest = searchLimitForTest;

        startStopIds = new ArrayList<>();
        endStopIds = new ArrayList<>();

        this.startTime = startTime;
        this.endTime = endTime;

        DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
    }

    public Time getBestTripArrrivalTime()
    {
        return bestTripArrivalTime;
    }

    void closestBusStops(double lat, double lon, int searchLimit, boolean isStartIds,
                         HashMap<Integer, Integer> aerialDistanceToStop) throws SQLException
    {
        int i = 0;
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
                "ORDER BY\n" +
                "  distance;";

        DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                int stopId = rs.getInt("stop_id");
                int distance = rs.getInt("distance");

                if (i < searchLimit)
                {
                    if (isStartIds)
                    {
                        startStopIds.add(stopId);
                    }
                    else
                    {
                        endStopIds.add(stopId);
                    }
                }
                // add the coordinates of the bus stops to the hashmap
                stopToCoordinates.put(stopId,
                        new Pair<Double, Double>(rs.getDouble("stop_lat"), rs.getDouble("stop_lon")));

                aerialDistanceToStop.put(stopId, distance);
                i++;
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    void getRoutesFromStopId(String stopIds, HashSet<Integer> routes, int isStart, String startTime, String endTime) throws SQLException
    {
        String query = "SELECT stop_times.stop_id, trips.trip_id, stop_times.stop_sequence, " +
                "stop_times.arrival_time, stop_times.departure_time, trips.trip_headsign, routes.route_short_name FROM stop_times " +
                "LEFT JOIN trips ON stop_times.trip_id = trips.trip_id " +
                "LEFT JOIN routes ON routes.route_id = trips.route_id " +
                "WHERE stop_times.stop_id IN (" + stopIds + ") " +
                "AND stop_times.departure_time > time(?) " +
                "AND stop_times.departure_time <= time(?);";
        if (isStart == -1)
        {
            query = "SELECT stop_times.stop_id, trips.trip_id, stop_times.stop_sequence, " +
                    "stop_times.arrival_time, stop_times.departure_time, trips.trip_headsign, routes.route_short_name FROM stop_times " +
                    "LEFT JOIN trips ON stop_times.trip_id = trips.trip_id " +
                    "LEFT JOIN routes ON routes.route_id = trips.route_id " +
                    "WHERE stop_times.stop_id IN (" + stopIds + ") " +
                    "AND stop_times.departure_time > time(?) " +
                    "AND stop_times.departure_time <= time('23:59:59');";
        }

        DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query))
        {
            ps.setString(1, startTime);
            if (isStart != -1) ps.setString(2, endTime);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    int tripID = rs.getInt("trips.trip_id");
                    int stopId = rs.getInt("stop_times.stop_id");
                    if (!busInfo.containsKey(tripID))
                    {
                        String hs = rs.getString("trips.trip_headsign");
                        String no = rs.getString("routes.route_short_name");
                        BusInfo binf = new BusInfo(hs, no);
                        busInfo.put(tripID, binf);
                    }
                    if (busInfo.containsKey(tripID) && !busInfo.get(tripID).stopInfoHashMap.containsKey(stopId))
                    {
                        int stopSeq = rs.getInt("stop_times.stop_sequence");
                        Time arrivalTimeSql = rs.getTime("stop_times.arrival_time");
                        Time departureTimeSql = rs.getTime("stop_times.departure_time");
                        StopInfo si = new StopInfo(departureTimeSql, arrivalTimeSql, stopSeq);
                        busInfo.get(tripID).stopInfoHashMap.put(stopId, si);
                    }

                    // stop ids are sorted by distance, therefore first bus stop which contains
                    // given route is the closest to the start/end location
                    if (isStart == 1)
                    {
                        routeToStartStop.putIfAbsent(tripID, stopId);
                        if (distanceToStartStop.get(stopId) < distanceToStartStop.get(routeToStartStop.get(tripID)))
                        {
                            routeToStartStop.replace(tripID, stopId);
                        }
                    }
                    else if (isStart == 0)
                    {
                        routeToEndStop.putIfAbsent(tripID, stopId);
                        if (distanceToEndStop.get(stopId) < distanceToEndStop.get(routeToEndStop.get(tripID)))
                        {
                            routeToEndStop.replace(tripID, stopId);
                        }
                    }
                    else if (isStart == -1)
                    {
                        tripToTransfer.put(tripID, stopToTransfer.get(stopId));
                    }

                    routes.add(tripID);
                }
            }
        }
    }


    void getAllAcceptedRoutes(ArrayList<Integer> busStops, HashSet<Integer> availableRoutes, int isStart)
            throws SQLException
    {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        LocalTime startLocalTime = LocalTime.parse(startTime, formatter);
        LocalTime thresholdTime = LocalTime.parse("05:00:00", formatter);
        LocalTime lateTime = LocalTime.parse("21:59:59", formatter);

        if (startLocalTime.isBefore(thresholdTime))
        {
            startTime = "05:00:00";
            endTime = "06:30:00";
        }
        if (startLocalTime.isAfter(lateTime))
        {
            endTime = "23:59:59";
        }

        System.out.println(startTime + " " + endTime);

        String busStopsList = busStops.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));

        if (isTooLate)
        {
            getRoutesFromStopId(busStopsList, availableRoutes, isStart, "01:00:00", "07:00:00");
        }
        else
        {
            getRoutesFromStopId(busStopsList, availableRoutes, isStart, startTime, endTime);
        }
    }

    void calculateRoutes() throws SQLException
    {

        HashSet<Integer> availableStartRoutes = new HashSet<>();
        getAllAcceptedRoutes(startStopIds, availableStartRoutes, 1);

        HashSet<Integer> availableEndRoutes = new HashSet<>();
        getAllAcceptedRoutes(endStopIds, availableEndRoutes, 0);

        List<Integer> acceptedRoutes = availableStartRoutes.stream()
                .filter(availableEndRoutes::contains)
                .toList();

        HashSet<Integer> otherRoutes = new HashSet<>(availableStartRoutes);

        List<Integer> immutableReducedRoutes = otherRoutes.stream()
                .filter(el -> !acceptedRoutes.contains(el))
                .toList();

        ArrayList<Integer> reducedRoutes = new ArrayList<>(immutableReducedRoutes);

        HashSet<Integer> additionalStops = new HashSet<>();
        generateAccessibleTrips(reducedRoutes, additionalStops, acceptedRoutes);
        List<Integer> list = additionalStops.stream()
                .filter(el -> !startStopIds.contains(el))
                .toList();

        HashSet<Integer> availableTransfers = new HashSet<>();
        getAllAcceptedRoutes(new ArrayList<>(list), availableTransfers, -1);

        List<Integer> acceptedTransfers = availableTransfers.stream()
                .filter(availableEndRoutes::contains)
                .filter(el -> tripToTransfer.containsKey(el))
                .filter(el -> !acceptedRoutes.contains(el))
                .toList();
        System.out.println(acceptedTransfers);


        for (int i = 0; i < acceptedRoutes.size(); i++)
        {
            Integer route = acceptedRoutes.get(i);

            Trip trip = new Trip(routeToStartStop.get(route), routeToEndStop.get(route), route, false);
            trip.calculateCost();
            trips.add(trip);
        }
        for (Integer tripId : acceptedTransfers)
        {
            Trip transfer = tripToTransfer.get(tripId);
            Trip trip = new Trip(transfer.endId, routeToEndStop.get(tripId), tripId, false);
            trip.setTransfer(transfer);
            trip.calculateCost();
            if (trip.cost != Integer.MAX_VALUE ) System.out.println(trip.cost);
            trips.add(trip);
        }
    }

    private void generateAccessibleTrips(List<Integer> routes, HashSet<Integer> stops, List<Integer> acceptedRoutes) throws SQLException
    {
        String routesString = routes.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));

        String query = "SELECT stop_times.stop_id, trips.trip_id, stop_times.stop_sequence, " +
                "stop_times.arrival_time, stop_times.departure_time, trips.trip_headsign, routes.route_short_name FROM stop_times " +
                "LEFT JOIN trips ON stop_times.trip_id = trips.trip_id " +
                "LEFT JOIN routes ON routes.route_id = trips.route_id " +
                "WHERE trips.trip_id IN (" + routesString + ") " +
                "AND departure_time > time(?) " +
                "AND departure_time <= time(?) " +
                "ORDER BY departure_time";

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query)
        )
        {
            ps.setString(1, startTime);
            ps.setString(2, endTime);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
            {
                int stopId = rs.getInt("stop_times.stop_id");
                int tripId = rs.getInt("trips.trip_id");
                int stopSeq = rs.getInt("stop_times.stop_sequence");
                if (!busInfo.containsKey(tripId))
                {
                    String hs = rs.getString("trips.trip_headsign");
                    String no = rs.getString("routes.route_short_name");
                    BusInfo binf = new BusInfo(hs, no);
                    busInfo.put(tripId, binf);
                }
                if (!busInfo.get(tripId).stopInfoHashMap.containsKey(stopId))
                {
                    Time arrivalTimeSql = rs.getTime("stop_times.arrival_time");
                    Time departureTimeSql = rs.getTime("stop_times.departure_time");
                    StopInfo si = new StopInfo(departureTimeSql, arrivalTimeSql, stopSeq);
                    busInfo.get(tripId).stopInfoHashMap.put(stopId, si);
                }
                if (busInfo.get(tripId).stopInfoHashMap.get(routeToStartStop.get(tripId)).stopSeq < stopSeq)
                {
                    stops.add(stopId);
                    Trip transfer = new Trip(routeToStartStop.get(tripId), stopId, tripId, true);
                    transfer.calculateCost();
//                    System.out.println(transfer.cost);
//                    System.out.println(routeToStartStop.get(tripId));
//                    System.out.println(stopId);
//                    System.out.println(" ");
                    if (transfer.cost != Integer.MAX_VALUE) stopToTransfer.putIfAbsent(stopId, transfer);

                    // if current transfer is better than stored transfer then replace the transfer
                    if (transfer.cost != Integer.MAX_VALUE && Duration.between(stopToTransfer.get(stopId).arrivalTimeSql.toLocalTime(), transfer.arrivalTimeSql.toLocalTime()).isNegative())
                    {
                        stopToTransfer.replace(stopId, transfer);
                    }
                }
            }
        }
    }

    public static void main(String... args) throws SQLException
    {
        isTesting = true;

        // Pair<Double, Double> s = new Pair<>(50.842615, 5.702866);
        // start coordinates
        Pair<Double, Double> s = new Pair<>(50.842150, 5.686080);
        // dest coordinates
        Pair<Double, Double> e = new Pair<>(50.837029, 5.712795);
        // 50.842150, 5.686080

//        Pair<Double, Double> s1 = new Pair<>(50.87289896, 5.724601474);
//        Pair<Double, Double> e1 = new Pair<>(50.84616523, 5.687592983);
        Pair<Double, Double> s1 = new Pair<>(50.848922, 5.688830);
        Pair<Double, Double> e1 = new Pair<>(50.8755704, 5.6899777);

        String startTimeTest = "13:00:00";
        String endTimeTest = "15:00:00";

        BusConnection x = new BusConnection(null, null, null, null, 4);


        BusConnection y = x.createBusConnection(s1, e1, startTimeTest, endTimeTest);
        //System.out.println(y.getBestTripArrrivalTime());
    }

    public BusConnection createBusConnection(Pair<Double, Double> s, Pair<Double, Double> e, String startTime, String endTime)
    {
        boolean tripFound = false;
        BusConnection res = null;

        while (!tripFound && searchLimitForTest <= 32)
        {
            BusConnection x;
            System.out.println(searchLimitForTest);
            try
            {
                x = new BusConnection(s, e, startTime, endTime, 4);

                tripFound = x.findBestTrip(searchLimitForTest);

                if (tripFound)
                {
                    searchLimitForTest = 4;
                    res = x;
                }
            }
            catch (SQLException e1)
            {
                e1.printStackTrace();
            }
            searchLimitForTest *= 2;
        }

        return res;
    }

    public void createBusConnectionTest(Pair<Double, Double> s, Pair<Double, Double> e, String startTime, String endTime)
    {
        boolean tripFound = false;

        while (!tripFound && searchLimitForTest <= 32)
        {
            BusConnection x;
            try
            {
                x = new BusConnection(s, e, startTime, endTime, 4);

                tripFound = x.findBestTrip(searchLimitForTest);

                if (tripFound)
                {
                    searchLimitForTest = 4;
                }
            }
            catch (SQLException e1)
            {
                e1.printStackTrace();
            }
            searchLimitForTest *= 2;
        }
    }

    volatile static Pair<ArrayList<Pair<Double, Double>>, Double> startWalk;
    volatile static Pair<ArrayList<Pair<Double, Double>>, Double> endWalk;

    boolean findBestTrip(int searchLimit) throws SQLException
    {
        closestBusStops(startLocation.first, startLocation.second, searchLimit, true, distanceToStartStop);
        closestBusStops(endLocation.first, endLocation.second, searchLimit, false, distanceToEndStop);

        calculateRoutes();
        // try {
        // } catch (Exception e) {
        //     e.printStackTrace();
        //     JOptionPane.showMessageDialog(null, "Could not find a trip, if time is late, try setting it over midnight",
        //                         "Error", JOptionPane.WARNING_MESSAGE);
        // }

        if (currBestTrip == null)
        {
            return false;
        }
        System.out.println("currBestTrip: " + currBestTrip + " Start id: " + currBestTrip.startId + " End id: " + currBestTrip.endId);
        System.out.println(currBestTrip.transfer);
        System.out.println(stopToCoordinates.containsKey(currBestTrip.startId));
        System.out.println(stopToCoordinates.containsKey(currBestTrip.endId));
        System.out.println(currBestTrip.arrivalTimeSql.toLocalTime());

        // stopToCoordinates doesn't have keys of currBestTrip startId and endId
        ////////////////////////////////////////////////////////////////////////////////////////

        Thread t1 = new Thread(() ->
        {
            if (currBestTrip.transfer != null) startWalk = new ExactPathCalculator().getPath(startLocation, stopToCoordinates.get(currBestTrip.transfer.startId));
            else startWalk = new ExactPathCalculator().getPath(startLocation, stopToCoordinates.get(currBestTrip.startId));
        });
        Thread t2 = new Thread(() ->
        {
            endWalk = new ExactPathCalculator().getPath(stopToCoordinates.get(currBestTrip.endId), endLocation);
        });

        t1.start();
        t2.start();

        try
        {
            t1.join();
            t2.join();
        }
        catch (InterruptedException e)
        {
            throw new RuntimeException(e);
        }

        double exactWalkingDistance = endWalk.second;

        currBestTrip.cost -= currBestTrip.walkingTimeMinutes;
        currBestTrip.cost += (int) Math.ceil((exactWalkingDistance / 5000D) * 60D);


        displayPath(startWalk.first, true, true, 0, true);
        getTripPathAndDisplay(currBestTrip);
        displayPath(endWalk.first, false, true, 2, true);

        // displayPath(startWalk.first, true, true, 0, true);
        // getTripPathAndDisplay();
        // displayPath(endWalk.first, false, true, 2, true);

        System.out.println("The trip takes: " + currBestTrip.cost + " min");

        System.out.println("Trip's id: " + currBestTrip.tripId);
        System.out.println("Starting bus stop's id: " + currBestTrip.startId);
        System.out.println("Destination bus stop's id: " + currBestTrip.endId);

        System.out.println("Bus Number: " + busInfo.get(currBestTrip.tripId).busNumber);
        System.out.println("Bus Headsign: " + busInfo.get(currBestTrip.tripId).headsign);
        System.out.println("Walking distance: " + (startWalk.second + endWalk.second));

        MainWindow.departureTime = currBestTrip.departureTimeSql;
        MainWindow.arrivalTime = currBestTrip.arrivalTimeSql;
        bestTripArrivalTime = currBestTrip.arrivalTimeSql;

        // if valid trip exists return true - Success code
        return true;
    }

    int getShapeIdOfTrip(Trip trip) throws SQLException
    {
        String query = "SELECT shape_id FROM trips WHERE trip_id = " + trip.tripId;

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                int shapeLat = rs.getInt("shape_id");
                return shapeLat;
            }
        }

        throw new IllegalStateException("Could not find shape id of specified trip");
    }

    void getTripPathAndDisplay(Trip trip) throws SQLException
    {
        if (trip.transfer != null) getTripPathAndDisplay(trip.transfer);
        // get shapeId, shapeDistTravelled of the starting bus stop
        // get shapeDistTravelled of the ending bus stop

        // query all shapes between shapeDistTravelled of the starting bus stop and
        // shapeDistTravelled of the ending bus stop

        String query = "SELECT * FROM shapes s WHERE " + "s.shape_id = " + getShapeIdOfTrip(trip) +
                " AND s.shape_dist_traveled " +
                "BETWEEN " +
                "(SELECT s1.shape_dist_traveled FROM stop_times s1 WHERE stop_id = " + trip.startId +
                " AND s1.trip_id = " + trip.tripId + " LIMIT 1) " +
                "AND " +
                "(SELECT s2.shape_dist_traveled FROM stop_times s2 WHERE stop_id = " + trip.endId +
                " AND s2.trip_id = " + trip.tripId + " LIMIT 1) ORDER BY s.shape_dist_traveled";

        // AND shape id equal to shape id in the best trip

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                double shapeLat = rs.getDouble("shape_pt_lat");
                double shapeLon = rs.getDouble("shape_pt_lon");
                Pair coordinates = new Pair(shapeLat, shapeLon);
                pathCoordinates.add(coordinates);
            }
        }

        displayPath(pathCoordinates, true, true, 1, false);
    }


    void displayPath(ArrayList<Pair<Double, Double>> coords, boolean showStart, boolean showStop, int color, boolean isStroked)
    {
        for (int i = 0; i < coords.size() - 1; i++)
        {
            boolean isFirstIndex = i == 0 ? true : false;
            boolean isLastIndex = i == coords.size() - 2 ? true : false;
            if (isFirstIndex) isFirstIndex = showStart;
            if (isLastIndex) isLastIndex = showStop;

            MapViewer.drawPath(
                    coords.get(i).first,
                    coords.get(i).second,
                    coords.get(i + 1).first,
                    coords.get(i + 1).second, isFirstIndex, isLastIndex, color, isStroked);

        }
    }

    public static String getTripDetails(Trip currBestTrip, HashMap<Integer, BusInfo> busInfo, Pair<ArrayList<Pair<Double, Double>>, Double> startWalk2, Pair<ArrayList<Pair<Double, Double>>, Double> endWalk2)
    {
        // Calculate the adjusted departure time by subtracting the walking time
        LocalTime departureTime = DepartureTime(currBestTrip);
        int walkingTimeToBus = walkTo(startWalk2.second);
        LocalTime adjustedDepartureTime = departureTime.minusMinutes(walkingTimeToBus);
        
        // Calculate the arrival time by adding the trip cost to the adjusted departure time
        LocalTime arrivalTime = currBestTrip.arrivalTimeSql.toLocalTime().plusMinutes(walkTo(endWalk2.second));
        int tripCost = (int) Duration.between(adjustedDepartureTime, arrivalTime).toMinutes();
        // Format the arrival time
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        String formattedArrivalTime = arrivalTime.format(timeFormatter);

        String detailsText = "<html>"
                + "Details:<br/>"
                + "Departure time: " + adjustedDepartureTime + "<br/><br/>"
                + "&#128694&nbsp;&nbsp;&nbsp; " + Math.round(startWalk2.second) + " meters<br/><br/>"//Walk distance to the station
                + transferdispay(currBestTrip) //Transfer acts as the first bus if exist
                + "Bus Departure:" + currBestTrip.departureTimeSql.toLocalTime() + "<br/>"//Bus Deperture
                + "&#128652&nbsp;&nbsp;&nbsp;" + busInfo.get(currBestTrip.tripId).busNumber + ":" + busInfo.get(currBestTrip.tripId).headsign + "<br/>"//Bus information
                + "Bus Arrival:" + currBestTrip.arrivalTimeSql.toLocalTime().toString() + "<br/><br/>" //Bus Arrival
                + "&#128694&nbsp;&nbsp;&nbsp; " + Math.round(endWalk2.second) + " meters<br/><br/>" //Walk from station to final destination
                + "Arrival time: " + formattedArrivalTime + "<br/><br/>" //Final arrival time
                + "&#128339&nbsp;&nbsp;&nbsp;" + tripCost + " min<br/>" //Whole Trip Duration          
                + "</html>";

        return detailsText;
    }
    private static int walkTo(double distance) {
        return (int) Math.ceil(distance / 80.0); // Assuming an average walking speed of 80 meters per minute
    }
    private static LocalTime DepartureTime(Trip trip) {
        if (trip.transfer != null) {
            return currBestTrip.transfer.departureTimeSql.toLocalTime();
         }
        return currBestTrip.departureTimeSql.toLocalTime();
    }
    private static LocalTime ArrivalTime(Trip trip) {
        if (trip.transfer != null) {
            return currBestTrip.transfer.arrivalTimeSql.toLocalTime();
         }
        return currBestTrip.arrivalTimeSql.toLocalTime();
    }
    private static String transferdispay(Trip trip) {
        if (trip.transfer != null) {
            return
               "Bus Departure:" + currBestTrip.transfer.departureTimeSql.toLocalTime().toString() + "<br/>"// Bus Departure
                + "&#128652&nbsp;&nbsp;&nbsp;" + currBestTrip.transfer.busNumber + ", " + currBestTrip.transfer.headSign + "<br/>"//Transit Bus information
                + "Bus Arrival:" + currBestTrip.transfer.arrivalTimeSql.toLocalTime().toString() + "<br/><br/>";// Bus Arrival
        }
        return "";
    }
    class Trip
    {
        int startId;
        int startStopSeq;
        int endStopSeq;
        int endId;
        int tripId;
        String headSign;
        String busNumber;
        Time departureTimeSql;
        Time arrivalTimeSql;
        int cost;
        int walkingTimeMinutes;
        Trip transfer;
        boolean isTransfer;

        public Trip(int s, int e, int t, boolean isTransfer)
        {
            startId = s;
            endId = e;
            tripId = t;
            startStopSeq = busInfo.get(tripId).stopInfoHashMap.get(startId).stopSeq;
            endStopSeq = busInfo.get(tripId).stopInfoHashMap.get(endId).stopSeq;
            headSign = busInfo.get(tripId).headsign;
            busNumber = busInfo.get(tripId).busNumber;
            departureTimeSql = busInfo.get(tripId).stopInfoHashMap.get(startId).departureTimeSql;
            arrivalTimeSql = busInfo.get(tripId).stopInfoHashMap.get(endId).arrivalTimeSql;
            this.isTransfer = isTransfer;
        }

        public void setTransfer(Trip transfer)
        {
            this.transfer = transfer;
        }

        void calculateCost()
        {

            LocalTime departureTime = departureTimeSql.toLocalTime();

            String[] timeParts = startTime.split(":");
            int startingHour = Integer.parseInt(timeParts[0]);
            int startingMinute = Integer.parseInt(timeParts[1]);

            // if(!isTesting){
            // startingHour = Integer.parseInt(TimeSelector.getStartingHour());
            // startingMinute = Integer.parseInt(TimeSelector.getStartingMinute());
            // } else{
            //     startingHour = 13;
            //     startingMinute = 0;
            // }

            // /////////////////////////////////////////////////////////////////////////////////////////////CHANGED 12 TO 10
            /////////////////////// if fixed time is 11, it doesn't reach the lower part of the function
            ////////////////////// if fixed time is 10, it reaches it but current best trip is still null at the end
            LocalTime fixedTime;
            if (transfer != null)
            {
                fixedTime = transfer.arrivalTimeSql.toLocalTime();
                System.out.println(fixedTime);
            }
            else
            {
                fixedTime = LocalTime.of(startingHour,
                        (int) Math.ceil(((double) distanceToStartStop.get(startId) / 3600D) * 60D));
                if (isTooLate)
                {
                    fixedTime = LocalTime.of(1,
                            (int) Math.ceil(((double) distanceToStartStop.get(startId) / 3600D) * 60D));
                }
            }


            // System.out.println(departureTime + " " + fixedTime);
            // System.out.println("End stop seq: " + departureTime + " Start stop seq: " + fixedTime);

            // check if it's possible to get to the bus stop before bus's departure time
            if (Duration.between(fixedTime, departureTime).isNegative() || endStopSeq < startStopSeq)
            {
                cost = Integer.MAX_VALUE;
                //System.out.println(transfer != null);
                return;
            }

            LocalTime arrivalTime = arrivalTimeSql.toLocalTime();
            // System.out.println("Arrival time: " + arrivalTime + " Fixed time: " + fixedTime);
            // /////////////////////////////////////////////////////////////////////////////////////////////CHANGED 12 TO 10
            fixedTime = LocalTime.of(startingHour, startingMinute);
            if (isTooLate)
            {
                fixedTime = LocalTime.of(1, 0);
            }
            Duration duration = Duration.between(fixedTime, arrivalTime);

            //don't calculate distance to the destination while calculating transfer's cost
            if (!isTransfer)
            {
                cost = (int) duration.getSeconds() / 60 + (int) Math.ceil(((double) distanceToEndStop.get(endId) / 3600D) * 60D);

                if (transfer != null) cost += transfer.cost;

                if (currBestTrip == null || currBestTrip.cost > cost)
                {
                    currBestTrip = this;
                    walkingTimeMinutes = (int) Math.ceil(((double) distanceToEndStop.get(endId) / 3600D) * 60D);
                }
            }
            else
            {
                cost = (int) duration.getSeconds() / 60;
            }


            // System.out.println("Best trip: " + currBestTrip.cost + " Cost:" + cost);
        }

    }

    class BusInfo
    {
        HashMap<Integer, StopInfo> stopInfoHashMap;
        String headsign;
        String busNumber;

        public BusInfo(String headsign, String busNumber)
        {
            this.headsign = headsign;
            this.busNumber = busNumber;
            stopInfoHashMap = new HashMap<>();
        }
    }

    class StopInfo
    {
        Time departureTimeSql;
        Time arrivalTimeSql;
        int stopSeq;

        public StopInfo(Time departureTimeSql, Time arrivalTimeSql, int stopSeq)
        {
            this.departureTimeSql = departureTimeSql;
            this.arrivalTimeSql = arrivalTimeSql;
            this.stopSeq = stopSeq;
        }
    }
}

