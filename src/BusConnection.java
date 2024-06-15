import java.sql.*;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import io.github.cdimascio.dotenv.Dotenv;

public class BusConnection {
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



    // list of acceptable start and destination bus stops' ids
    public static ArrayList<Integer> startStopIds;
    public static ArrayList<Integer> endStopIds;
    // ArrayList<Integer> startStopIds = new ArrayList<>();
    // ArrayList<Integer> endStopIds = new ArrayList<>();

    // distance from a destination bus stop to the destination point in meters
    HashMap<Integer, Integer> distanceToEndStop = new HashMap<>();

    // distance from starting location to a start bus stop
    HashMap<Integer, Integer> distanceToStartStop = new HashMap<>();
    HashMap<Integer, Integer> routeToStartStop = new HashMap<>();
    HashMap<Integer, Integer> routeToEndStop = new HashMap<>();
    HashMap<Integer, Integer> routeToTrip = new HashMap<>();
    ArrayList<Trip> possibleTrips = new ArrayList<>();
    static HashMap<Integer, BusInfo> busInfo = new HashMap<>();

    static boolean isTooLate = false;
    static boolean isTesting = false;

    public BusConnection(Pair<Double, Double> startCoordinates, Pair<Double, Double> endCoordinates, int searchLimitForTest)
            throws SQLException
    {
        startLocation = startCoordinates;
        endLocation = endCoordinates;
        this.searchLimitForTest = searchLimitForTest;

        startStopIds = new ArrayList<>();
        endStopIds = new ArrayList<>();

        DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
    }

    void closestBusStops(double lat, double lon, int searchLimit, boolean isStartIds,
                         HashMap<Integer, Integer> aerialDistanceToStop) throws SQLException
    {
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
                "  distance\n" +
                "LIMIT\n "
                + searchLimit + ";";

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

                // add the coordinates of the bus stops to the hashmap
                stopToCoordinates.put(stopId,
                        new Pair<Double, Double>(rs.getDouble("stop_lat"), rs.getDouble("stop_lon")));

                if(isStartIds){
                    startStopIds.add(stopId);
                } else {
                    endStopIds.add(stopId);
                }
        
                aerialDistanceToStop.put(stopId, distance);
            }
        } catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    // void closestBusStops(double lat, double lon, int searchLimit, ArrayList<Integer> idList,
    //                      HashMap<Integer, Integer> aerialDistanceToStop) throws SQLException
    // {
    //     String query = "SELECT \n" +
    //             "  stop_id,\n" +
    //             "  stop_lat ,\n" +
    //             "  stop_lon,\n" +
    //             "  (\n" +
    //             "    6371000 * 2 * acos( sqrt( \n" +
    //             "      cos(radians( " + lat + ")) * cos(radians(stop_lat)) -- FIRST param IN radians your latitude\n" +
    //             "      * cos(radians(stop_lon) - radians(" + lon + ")) -- SECOND PARAMETER in radians your longitude\n"
    //             +
    //             "      + sin(radians(" + lat + ")) * sin(radians(stop_lat)) -- FIRST param IN radians your latitude\n" +
    //             "    ))\n" +
    //             "  ) AS distance\n" +
    //             "FROM\n" +
    //             "  stops \n" +
    //             "ORDER BY\n" +
    //             "  distance\n" +
    //             "LIMIT\n "
    //             + searchLimit + ";";

    //     DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());

    //     try (
    //             Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
    //             PreparedStatement ps = conn.prepareStatement(query);
    //             ResultSet rs = ps.executeQuery())
    //     {
    //         while (rs.next())
    //         {
    //             int stopId = rs.getInt("stop_id");
    //             int distance = rs.getInt("distance");

    //             // add the coordinates of the bus stops to the hashmap
    //             stopToCoordinates.put(stopId,
    //                     new Pair<Double, Double>(rs.getDouble("stop_lat"), rs.getDouble("stop_lon")));

    //             idList.add(stopId);

    //             aerialDistanceToStop.put(stopId, distance);
    //         }
    //     } catch (SQLException e)
    //     {
    //         e.printStackTrace();
    //     }
    // }


    void getRoutesFromStopId(int stopId, HashSet<Integer> routes, boolean isStart, String startTime, String endTime) throws SQLException
    {
        String query = "SELECT stop_times.stop_id, trips.trip_id, stop_times.stop_sequence, " +
                "stop_times.arrival_time, stop_times.departure_time, trips.trip_headsign, routes.route_short_name FROM stop_times " +
                "LEFT JOIN trips ON stop_times.trip_id = trips.trip_id " +
                "LEFT JOIN routes ON routes.route_id = trips.route_id " +
                "WHERE stop_id = ? " +
                "AND stop_times.departure_time > time(?) " +
                "AND stop_times.departure_time <= time(?) " +
                "ORDER BY stop_times.departure_time ASC;";

        DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());

        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(query))
        {
            ps.setInt(1, stopId);
            ps.setString(2, startTime);
            ps.setString(3, endTime);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    int tripID = rs.getInt("trips.trip_id");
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
                    if (isStart)
                    {
                        routeToStartStop.putIfAbsent(tripID, stopId);
                    }
                    else
                    {
                        routeToEndStop.putIfAbsent(tripID, stopId);
                    }

                    routes.add(tripID);
                }
            }
        }
    }


    void getAllAcceptedRoutes(ArrayList<Integer> busStops, HashSet<Integer> availableRoutes, boolean isStart)
            throws SQLException
    {
        String startTime;
        String endTime;

        if(!isTesting){
            startTime = TimeSelector.getStartingTime();
            endTime = TimeSelector.getEndingTime();
        } else{
            startTime = "13:00:00";
            endTime = "14:30:00";
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        LocalTime startLocalTime = LocalTime.parse(startTime, formatter);
        LocalTime thresholdTime = LocalTime.parse("05:00:00", formatter);
        LocalTime lateTime = LocalTime.parse("21:59:59", formatter);

        if (startLocalTime.isBefore(thresholdTime)) {
            startTime = "05:00:00";
            endTime = "06:00:00";
        }
        if (startLocalTime.isAfter(lateTime)) {
            endTime = "23:59:59";
        }

        System.out.println(startTime + " " + endTime);

        if(isTooLate){
            for (Integer stopId : busStops)
            {
                getRoutesFromStopId(stopId, availableRoutes, isStart, "01:00:00", "07:00:00");
            }
        } else{
            for (Integer stopId : busStops)
            {
                getRoutesFromStopId(stopId, availableRoutes, isStart, startTime, endTime);
            }
        }
    }

    void calculateRoutes() throws SQLException
    {

        HashSet<Integer> availableStartRoutes = new HashSet<>();
        getAllAcceptedRoutes(startStopIds, availableStartRoutes, true);

        HashSet<Integer> availableEndRoutes = new HashSet<>();
        getAllAcceptedRoutes(endStopIds, availableEndRoutes, false);

        List<Integer> acceptedRoutes = availableStartRoutes.stream()
                .filter(availableEndRoutes::contains)
                .toList();

        for (int i = 0; i < acceptedRoutes.size(); i++)
        {
            Integer route = acceptedRoutes.get(i);

            Trip trip = new Trip(routeToStartStop.get(route), routeToEndStop.get(route), route);
            trips.add(trip);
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
        
        Pair<Double, Double> s1 = new Pair<>(50.87289896, 5.724601474);
        Pair<Double, Double> e1 = new Pair<>(50.84616523, 5.687592983);

        BusConnection x = new BusConnection(s1, e1, 4);
        // x.findBestTrip(30);
        
        // BusConnection x1 = new BusConnection(s1, e1);
        // x1.findBestTrip(30);

        
        for(int i = 0; i < 2; i++){
            x.testObjectCreation(s1, e1);
            // recursive(2, s1, e1);
        }   

    }

    public void testObjectCreation(Pair<Double, Double> s, Pair<Double, Double> e){
        boolean tripFound = false;
        
        while (!tripFound && searchLimitForTest <= 32) {
            BusConnection x;
            System.out.println(searchLimitForTest);
            try {
                    x = new BusConnection(s, e, 4);

                    tripFound = x.findBestTrip(searchLimitForTest);
            } catch (SQLException e1) {
                    e1.printStackTrace();
            }
            searchLimitForTest *= 2;
        }
    }

    public static void recursive(int searchLimit, Pair<Double, Double> s, Pair<Double, Double> e) {
        try {
            BusConnection x = new BusConnection(s, e, 4);
            boolean tripFound = x.findBestTrip(searchLimit);

            if(tripFound){
                return;
            } else{
                recursive(searchLimit * 2, s, e);
            }
        } catch (SQLException e1) {
            e1.printStackTrace();
        }        
    }

    volatile static Pair<ArrayList<Pair<Double, Double>>, Double> startWalk;
    volatile static Pair<ArrayList<Pair<Double, Double>>, Double> endWalk;

    boolean findBestTrip(int searchLimit) throws SQLException
    {
        closestBusStops(startLocation.first, startLocation.second, searchLimit, true, distanceToStartStop);
        closestBusStops(endLocation.first, endLocation.second, searchLimit, false, distanceToEndStop);
        calculateRoutes();

        if (currBestTrip == null)
        {
            return false;
        }
        System.out.println("currBestTrip: " + currBestTrip + " Start id: " + currBestTrip.startId + " End id: " + currBestTrip.endId);
        System.out.println(stopToCoordinates.containsKey(currBestTrip.startId));
        System.out.println(stopToCoordinates.containsKey(currBestTrip.endId));

        // stopToCoordinates doesn't have keys of currBestTrip startId and endId
        ////////////////////////////////////////////////////////////////////////////////////////

        Thread t1 = new Thread(() ->
        {
            startWalk = new ExactPathCalculator().getPath(startLocation, stopToCoordinates.get(currBestTrip.startId));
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
        } catch (InterruptedException e)
        {
            throw new RuntimeException(e);
        }

        double exactWalkingDistance = endWalk.second;

        currBestTrip.cost -= currBestTrip.walkingTimeMinutes;
        currBestTrip.cost += (int) Math.ceil((exactWalkingDistance / 5000D) * 60D);


        displayPath(startWalk.first, true, true, 0, true);
        getTripPathAndDisplay();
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

    void getTripPathAndDisplay() throws SQLException
    {
        // get shapeId, shapeDistTravelled of the starting bus stop
        // get shapeDistTravelled of the ending bus stop

        // query all shapes between shapeDistTravelled of the starting bus stop and
        // shapeDistTravelled of the ending bus stop

        String query = "SELECT * FROM shapes s WHERE " + "s.shape_id = " + getShapeIdOfTrip(currBestTrip) +
                " AND s.shape_dist_traveled " +
                "BETWEEN " +
                "(SELECT s1.shape_dist_traveled FROM stop_times s1 WHERE stop_id = " + currBestTrip.startId +
                " AND s1.trip_id = " + currBestTrip.tripId + " LIMIT 1) " +
                "AND " +
                "(SELECT s2.shape_dist_traveled FROM stop_times s2 WHERE stop_id = " + currBestTrip.endId +
                " AND s2.trip_id = " + currBestTrip.tripId + " LIMIT 1) ORDER BY s.shape_dist_traveled";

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

    public static String getTripDetails(Trip currBestTrip, HashMap<Integer, BusInfo> busInfo, Pair<ArrayList<Pair<Double, Double>>, Double> startWalk2, Pair<ArrayList<Pair<Double, Double>>, Double> endWalk2) {
        // Calculate the adjusted departure time by subtracting the walking time
        LocalTime departureTime = currBestTrip.departureTimeSql.toLocalTime();
        int walkingTimeToBus = (int) Math.ceil(startWalk2.second / 80.0); // Assuming an average walking speed of 80 meters per minute
        LocalTime adjustedDepartureTime = departureTime.minusMinutes(walkingTimeToBus);

        // Calculate the arrival time by adding the trip cost to the adjusted departure time
        LocalTime arrivalTime = adjustedDepartureTime.plusMinutes(currBestTrip.cost);

        // Format the arrival time
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String formattedArrivalTime = arrivalTime.format(timeFormatter);

        String detailsText = "<html>"
                + "Details:<br/>"
                + "Departure time: " + adjustedDepartureTime + "<br/><br/>"
                + "&#128694&nbsp;&nbsp;&nbsp; " + Math.round(startWalk2.second) + " meters<br/><br/>"
                + "&#128652&nbsp;&nbsp;&nbsp;" + busInfo.get(currBestTrip.tripId).busNumber + ", " + busInfo.get(currBestTrip.tripId).headsign + "<br/><br/>"
                + "&#128339&nbsp;&nbsp;&nbsp;" + currBestTrip.cost + " min<br/><br/>"
                + "&#128694&nbsp;&nbsp;&nbsp; " + Math.round(endWalk2.second) + " meters<br/><br/>"
                + "Arrival time: " + formattedArrivalTime
                + "</html>";

        return detailsText;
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

        public Trip(int s, int e, int t) throws SQLException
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
            calculateCost();
        }

        void calculateCost()
        {

            LocalTime departureTime = departureTimeSql.toLocalTime();
            int startingHour;
            int startingMinute;
            
            if(!isTesting){
                startingHour = Integer.parseInt(TimeSelector.getStartingHour());
                startingMinute = Integer.parseInt(TimeSelector.getStartingMinute());
            } else{
                startingHour = 13;
                startingMinute = 0;
            }

            // /////////////////////////////////////////////////////////////////////////////////////////////CHANGED 12 TO 10
            /////////////////////// if fixed time is 11, it doesn't reach the lower part of the function
            ////////////////////// if fixed time is 10, it reaches it but curre best trip is still null at the end
            LocalTime fixedTime = LocalTime.of(startingHour,
                    (int) Math.ceil(((double) distanceToStartStop.get(startId) / 3600D) * 60D));
            if(isTooLate){
                fixedTime = LocalTime.of(1,
                    (int) Math.ceil(((double) distanceToStartStop.get(startId) / 3600D) * 60D));
            }

            // System.out.println(departureTime + " " + fixedTime);
            // System.out.println("End stop seq: " + departureTime + " Start stop seq: " + fixedTime);

            // check if it's possible to get to the bus stop before bus's departure time
            if (Duration.between(fixedTime, departureTime).isNegative() || endStopSeq < startStopSeq)
            {
                cost = Integer.MAX_VALUE;

                // System.out.println("HI");
                return;
            }

            // doesn't reach this point
            // System.out.println("NEVER");


            LocalTime arrivalTime = arrivalTimeSql.toLocalTime();
            // System.out.println("Arrival time: " + arrivalTime + " Fixed time: " + fixedTime);
            // /////////////////////////////////////////////////////////////////////////////////////////////CHANGED 12 TO 10
            fixedTime = LocalTime.of(startingHour, startingMinute);
            if(isTooLate){
                fixedTime = LocalTime.of(1, 0);
            }
            Duration duration = Duration.between(fixedTime, arrivalTime);

            cost = (int) duration.getSeconds() / 60 + (int) Math.ceil(((double) distanceToEndStop.get(endId) / 3600D) * 60D);

            if (currBestTrip == null || currBestTrip.cost > cost)
            {
                currBestTrip = this;
                walkingTimeMinutes = (int) Math.ceil(((double) distanceToEndStop.get(endId) / 3600D) * 60D);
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

    class Location
    {
        double lat;
        double lon;

        public Location(double lat, double lon)
        {
            this.lat = lat;
            this.lon = lon;
        }
    }
}
