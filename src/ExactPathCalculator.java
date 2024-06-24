import com.google.gson.Gson;

import java.io.FileReader;
import java.io.Reader;
import java.util.*;

public class ExactPathCalculator {
    Gson gson = new Gson();
    HashMap<Long, ArrayList<Long>> nodeAssignment;
    HashMap<Long, Node> idToNode;
    ArrayList<ArrayList<Node>> clusters;
    MapJson map;
    ArrayList<Node> nodes = new ArrayList<>();

    public static void main(String... args) {
        ExactPathCalculator m = new ExactPathCalculator();
        Pair<ArrayList<Pair<Double, Double>>, Double> path = m.getPath(new Pair<>(50.9272391, 5.6877452),
                new Pair<>(50.7760463, 5.7882736));
        System.out.println(path.second);
    }

    // deserializes the MapNodes.json file. Creates a graph from retrieved data
    public ExactPathCalculator() {
        try (Reader reader = new FileReader("resources/MapNodes.json")) {
            map = gson.fromJson(reader, MapJson.class);
            idToNode = new HashMap<>();
            clusters = new ArrayList<>();
            nodeAssignment = new HashMap<>();
            for (Cluster cluster : map.elements) {
                Node[] nodeArr = new Node[cluster.nodes.size()];
                ArrayList<Node> nodesInCluster = new ArrayList<>();

                for (int i = 0; i < cluster.nodes.size(); i++) {
                    Long locationId = cluster.nodes.get(i);
                    Node n;
                    if (!idToNode.containsKey(locationId)) {
                        n = new Node(locationId, new ArrayList<>(), new Geometry());
                        nodes.add(n);
                        idToNode.put(locationId, n);
                    } else {
                        n = idToNode.get(locationId);
                    }
                    nodeArr[i] = n;
                    nodesInCluster.add(n);

                    nodeAssignment.putIfAbsent(n.id, new ArrayList<>());
                    nodeAssignment.get(n.id).add(cluster.id);
                }
                for (int i = 0; i < cluster.geometry.size(); i++) {
                    nodeArr[i].location = cluster.geometry.get(i);
                }
                clusters.add(nodesInCluster);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }


        // links adjacent nodes
        for (int i = 0; i < clusters.size(); i++) {
            for (int j = 0; j < clusters.get(i).size(); j++) {
                ArrayList<Pair<Node, Double>> adj = new ArrayList<>();
                
                if (j == 0){
                    Double distance = calculateDistance(clusters.get(i).get(j).location, clusters.get(i).get(j + 1).location);

                    adj.add(new Pair<>(clusters.get(i).get(j + 1), distance));
                } else if(j == clusters.get(i).size() - 1){
                    Double distance = calculateDistance(clusters.get(i).get(j).location, clusters.get(i).get(j - 1).location);

                    adj.add(new Pair<>(clusters.get(i).get(j - 1), distance));
                } else {
                    Double distance0 = calculateDistance(clusters.get(i).get(j).location, clusters.get(i).get(j - 1).location);
                    Double distance1 = calculateDistance(clusters.get(i).get(j).location, clusters.get(i).get(j + 1).location);

                    adj.add(new Pair<>(clusters.get(i).get(j - 1), distance0));
                    adj.add(new Pair<>(clusters.get(i).get(j + 1), distance1));
                }

                clusters.get(i).get(j).adjList.addAll(adj);
            }
        }

        createConnectedGraph();
    }

    public void linkNodesByRadiusDeprecated(ArrayList<ArrayList<Node>> clusters){
        for (int i = 0; i < clusters.size(); i++) {
            for (int j = 0; j < clusters.get(i).size(); j++) {
                // if (nodeAssignment.get(clusters.get(i).get(j).id).size() == 1) continue;
                ArrayList<Pair<Node, Double>> adj = new ArrayList<>();
                for (int k = 0; k < clusters.get(i).size(); k++) {
                    if (clusters.get(i).get(j) == clusters.get(i).get(k))
                        continue;

                    Double distance = calculateDistance(clusters.get(i).get(j).location, clusters.get(i).get(k).location);

                    if (distance > 150D)
                        continue;
                    adj.add(new Pair<>(clusters.get(i).get(k), distance));
                }
                clusters.get(i).get(j).adjList.addAll(adj);
            }
        }
    }

    public double calculateDistance(Geometry loc0, Geometry loc1){
        Double distance = 6371000 * 2 * Math.asin(
                        Math.sqrt(
                                Math.pow(Math.sin(Math.toRadians(
                                        (loc0.lat - loc1.lat)
                                                / 2)),
                                        2) +
                                        Math.cos(Math.toRadians(loc0.lat))
                                                * Math.cos(Math.toRadians(loc1.lat)) *
                                                Math.pow(
                                                        Math.sin(Math.toRadians((loc0.lon
                                                                - loc1.lon) / 2)),
                                                        2)));

        return distance;                                                        
    }

    private Map<Long, Long> parentMap = new HashMap<>();
    private Map<Long, Double> distanceMap = new HashMap<>();

    // Implements dijkstra algorithm with priority queue
    // returns: List of node ids and distance between nodes
    public Pair<ArrayList<Long>, Double> dijkstra(Node source, Node destination) {
        PriorityQueue<Pair<Node, Double>> minHeap = new PriorityQueue<>(Comparator.comparingDouble(p -> p.second));
        distanceMap.put(source.id, 0.0);
        minHeap.offer(new Pair<>(source, 0.0));

        while (!minHeap.isEmpty()) {
            Pair<Node, Double> min = minHeap.poll();
            Node node = min.first;
            double distance = min.second;

            if (node == destination) {
                ArrayList<Long> path = new ArrayList<>();
                long current = destination.id;
                while (current != source.id) {
                    path.add(current);
                    current = parentMap.get(current);
                }
                path.add(source.id);
                Collections.reverse(path);
                return new Pair<>(path, distanceMap.get(destination.id));
            }

            for (Pair<Node, Double> neighborPair : node.adjList) {
                Node neighbor = neighborPair.first;
                double weight = neighborPair.second;
                double newDistance = distance + weight;

                if (!distanceMap.containsKey(neighbor.id) || newDistance < distanceMap.get(neighbor.id)) {
                    distanceMap.put(neighbor.id, newDistance);
                    parentMap.put(neighbor.id, node.id);
                    minHeap.offer(new Pair<>(neighbor, newDistance));
                }
            }
        }

        System.out.println("Graph is not connected");
        //if the search fails return empty pair
        return new Pair<>();
    }

    // calculates exact path between two coordinates
    // returns path(coordinates) and length of the path
    public Pair<ArrayList<Pair<Double, Double>>, Double> getPath(Pair<Double, Double> start,
            Pair<Double, Double> dest) {
        Long startId = getClosestNode(start);
        Long destId = getClosestNode(dest);

        Pair<ArrayList<Long>, Double> res = dijkstra(idToNode.get(startId), idToNode.get(destId));

        assert !res.equals(new Pair<>());

        ArrayList<Pair<Double, Double>> coordinates = new ArrayList<>();
        for (Long id : res.first) {
            coordinates.add(new Pair<>(idToNode.get(id).location.lat, idToNode.get(id).location.lon));
        }
        Double distance = res.second + getDistance(start, coordinates.get(0))
                + getDistance(dest, coordinates.get(coordinates.size() - 1));
        return new Pair<>(coordinates, distance);
    }

    private Double getDistance(Pair<Double, Double> start, Pair<Double, Double> end) {
        Double distance = 6371000 * 2 * Math.asin(
                Math.sqrt(
                        Math.pow(Math.sin(Math.toRadians((start.first - end.first) / 2)), 2) +
                        Math.cos(Math.toRadians(start.first)) * Math.cos(Math.toRadians(end.first)) *
                        Math.pow(Math.sin(Math.toRadians((start.second - end.second) / 2)), 2)));
        return distance;
    }

    // finds the closest node to a given coordinates
    private Long getClosestNode(Pair<Double, Double> point) {
        Node bestNode = clusters.get(0).get(0);
        Double bestValue = Double.MAX_VALUE;

        for (Node node : nodes) {
            Double value = Math.abs(point.first - node.location.lat) + Math.abs(point.second - node.location.lon);
            if (value < bestValue) {
                bestNode = node;
                bestValue = value;
            }
        }
        return bestNode.id;
    }

    //using this function we retrieved min edges which are used in createConnectedGraph method
    public void bfs_and_find_min_edges()
    {
        HashSet<List<Node>> graphs = new HashSet<>();
        //bfs
        for (int i = 0; i < nodes.size(); i++)
        {
            boolean alreadyVisited = false;
            for (List<Node> nodesList : graphs)
            {
                if (nodesList.contains(nodes.get(i))) alreadyVisited = true;
            }
            if (alreadyVisited) continue;

            int count = 0;
            HashSet<Node> visited = new HashSet<>();
            Queue<Node> q = new ArrayDeque<>();
            q.add(nodes.get(i));
            visited.add(nodes.get(i));
            while (!q.isEmpty())
            {
                Node n = q.poll();
                count++;
                for(Pair<Node, Double> edge : n.adjList)
                {
                    if (!visited.contains(edge.first))
                    {
                        visited.add(edge.first);
                        q.add(edge.first);
                    }
                }
            }
            graphs.add(visited.stream().toList());
        }
        System.out.println(graphs.size());

        ArrayList<Pair<Node, Node>> newEdges = new ArrayList<>();

        //min edges
        for (List<Node> graph : graphs)
        {
            Node n = graph.get(0);
            Node m = graph.get(1);
            double minDistance = Double.MAX_VALUE;

            for (int i = 0; i < graph.size(); i++)
            {

                for (List<Node> otherGraph : graphs)
                {
                    if (otherGraph == graph) continue;
                    for (int j = 0; j < otherGraph.size(); j++)
                    {
                        double distance = calculateDistance(graph.get(i).location, otherGraph.get(j).location);
                        if (distance < minDistance)
                        {
                            minDistance = distance;
                            n = graph.get(i);
                            m = otherGraph.get(j);
                        }
                    }
                }
            }
            System.out.println(n.id + " " + m.id + ", " + minDistance);
            newEdges.add(new Pair<>(n, m));
        }
        for (int i = 0; i < newEdges.size(); i++)
        {
            Node n = newEdges.get(i).first;
            Node m = newEdges.get(i).second;
            double distance = calculateDistance(n.location, m.location);
            n.adjList.add(new Pair<>(m, distance));
            m.adjList.add(new Pair<>(n, distance));
            System.out.println("idToNode.get("+ m.id +"L).adjList.add(new Pair<>(idToNode.get("+ n.id +"L), "+ distance +"D));");
            System.out.println("idToNode.get("+ n.id +"L).adjList.add(new Pair<>(idToNode.get("+ m.id +"L), "+ distance +"D));\n");
        }
    }

    //graph in the MapNode.json is not connected
    //createConnectedGraph method connects all sub-graphs using the lowest possible edge [ min( aerial_distance(node1, node2) ) ]
    private void createConnectedGraph()
    {
        idToNode.get(259068449L).adjList.add(new Pair<>(idToNode.get(8302396105L), 27.371386122917013D));
        idToNode.get(8302396105L).adjList.add(new Pair<>(idToNode.get(259068449L), 27.371386122917013D));

        idToNode.get(477373919L).adjList.add(new Pair<>(idToNode.get(8988645441L), 3.9433934305087766D));
        idToNode.get(8988645441L).adjList.add(new Pair<>(idToNode.get(477373919L), 3.9433934305087766D));

        idToNode.get(1364185466L).adjList.add(new Pair<>(idToNode.get(2190877510L), 2.815450602489326D));
        idToNode.get(2190877510L).adjList.add(new Pair<>(idToNode.get(1364185466L), 2.815450602489326D));

        idToNode.get(6401028576L).adjList.add(new Pair<>(idToNode.get(939599576L), 2.0530760964825236D));
        idToNode.get(939599576L).adjList.add(new Pair<>(idToNode.get(6401028576L), 2.0530760964825236D));

        idToNode.get(6260504269L).adjList.add(new Pair<>(idToNode.get(9623973398L), 61.085249272914645D));
        idToNode.get(9623973398L).adjList.add(new Pair<>(idToNode.get(6260504269L), 61.085249272914645D));

        idToNode.get(10008921880L).adjList.add(new Pair<>(idToNode.get(6096731212L), 0.8044100610240525D));
        idToNode.get(6096731212L).adjList.add(new Pair<>(idToNode.get(10008921880L), 0.8044100610240525D));

        idToNode.get(1435417192L).adjList.add(new Pair<>(idToNode.get(8947094294L), 13.922033104211078D));
        idToNode.get(8947094294L).adjList.add(new Pair<>(idToNode.get(1435417192L), 13.922033104211078D));

        idToNode.get(3818717039L).adjList.add(new Pair<>(idToNode.get(1399708862L), 109.27947631988225D));
        idToNode.get(1399708862L).adjList.add(new Pair<>(idToNode.get(3818717039L), 109.27947631988225D));

        idToNode.get(11296087870L).adjList.add(new Pair<>(idToNode.get(4944896229L), 78.6244130103135D));
        idToNode.get(4944896229L).adjList.add(new Pair<>(idToNode.get(11296087870L), 78.6244130103135D));

        idToNode.get(10699467870L).adjList.add(new Pair<>(idToNode.get(842656986L), 3.427855377728875D));
        idToNode.get(842656986L).adjList.add(new Pair<>(idToNode.get(10699467870L), 3.427855377728875D));

        idToNode.get(4760706808L).adjList.add(new Pair<>(idToNode.get(2218605018L), 26.247467936723616D));
        idToNode.get(2218605018L).adjList.add(new Pair<>(idToNode.get(4760706808L), 26.247467936723616D));

        idToNode.get(5834912393L).adjList.add(new Pair<>(idToNode.get(6376471839L), 6.339971287755759D));
        idToNode.get(6376471839L).adjList.add(new Pair<>(idToNode.get(5834912393L), 6.339971287755759D));

        idToNode.get(1391456674L).adjList.add(new Pair<>(idToNode.get(9513827163L), 24.34244063253228D));
        idToNode.get(9513827163L).adjList.add(new Pair<>(idToNode.get(1391456674L), 24.34244063253228D));

        idToNode.get(5118352705L).adjList.add(new Pair<>(idToNode.get(1399708696L), 6.272311281565602D));
        idToNode.get(1399708696L).adjList.add(new Pair<>(idToNode.get(5118352705L), 6.272311281565602D));

        idToNode.get(4072520429L).adjList.add(new Pair<>(idToNode.get(2533494223L), 10.759350396791563D));
        idToNode.get(2533494223L).adjList.add(new Pair<>(idToNode.get(4072520429L), 10.759350396791563D));

        idToNode.get(9053938570L).adjList.add(new Pair<>(idToNode.get(8640032771L), 3.6364767354021486D));
        idToNode.get(8640032771L).adjList.add(new Pair<>(idToNode.get(9053938570L), 3.6364767354021486D));

        idToNode.get(2802327313L).adjList.add(new Pair<>(idToNode.get(1391387524L), 17.802360409262004D));
        idToNode.get(1391387524L).adjList.add(new Pair<>(idToNode.get(2802327313L), 17.802360409262004D));

        idToNode.get(10001783993L).adjList.add(new Pair<>(idToNode.get(10001783988L), 26.43150319821677D));
        idToNode.get(10001783988L).adjList.add(new Pair<>(idToNode.get(10001783993L), 26.43150319821677D));

        idToNode.get(11163814874L).adjList.add(new Pair<>(idToNode.get(11631431702L), 7.321101092615672D));
        idToNode.get(11631431702L).adjList.add(new Pair<>(idToNode.get(11163814874L), 7.321101092615672D));

        idToNode.get(10870272582L).adjList.add(new Pair<>(idToNode.get(308923393L), 50.95185700291867D));
        idToNode.get(308923393L).adjList.add(new Pair<>(idToNode.get(10870272582L), 50.95185700291867D));

        idToNode.get(1012393829L).adjList.add(new Pair<>(idToNode.get(5118352491L), 17.23459503457776D));
        idToNode.get(5118352491L).adjList.add(new Pair<>(idToNode.get(1012393829L), 17.23459503457776D));

        idToNode.get(6055596704L).adjList.add(new Pair<>(idToNode.get(6055767543L), 11.172444019760976D));
        idToNode.get(6055767543L).adjList.add(new Pair<>(idToNode.get(6055596704L), 11.172444019760976D));

        idToNode.get(42082312L).adjList.add(new Pair<>(idToNode.get(6053250678L), 2.3385765434762305D));
        idToNode.get(6053250678L).adjList.add(new Pair<>(idToNode.get(42082312L), 2.3385765434762305D));

        idToNode.get(10822023656L).adjList.add(new Pair<>(idToNode.get(1391402950L), 60.13752581257947D));
        idToNode.get(1391402950L).adjList.add(new Pair<>(idToNode.get(10822023656L), 60.13752581257947D));

        idToNode.get(2157600625L).adjList.add(new Pair<>(idToNode.get(2157600612L), 9.29994139958966D));
        idToNode.get(2157600612L).adjList.add(new Pair<>(idToNode.get(2157600625L), 9.29994139958966D));

        idToNode.get(6171175034L).adjList.add(new Pair<>(idToNode.get(6171194726L), 13.10194593691973D));
        idToNode.get(6171194726L).adjList.add(new Pair<>(idToNode.get(6171175034L), 13.10194593691973D));

        idToNode.get(11163814882L).adjList.add(new Pair<>(idToNode.get(11631431700L), 5.933477748405543D));
        idToNode.get(11631431700L).adjList.add(new Pair<>(idToNode.get(11163814882L), 5.933477748405543D));

        idToNode.get(6945426116L).adjList.add(new Pair<>(idToNode.get(6945426137L), 2.9078345409219013D));
        idToNode.get(6945426137L).adjList.add(new Pair<>(idToNode.get(6945426116L), 2.9078345409219013D));

        idToNode.get(1833144752L).adjList.add(new Pair<>(idToNode.get(1391456554L), 8.112674280129905D));
        idToNode.get(1391456554L).adjList.add(new Pair<>(idToNode.get(1833144752L), 8.112674280129905D));

        idToNode.get(6629923329L).adjList.add(new Pair<>(idToNode.get(6629923333L), 29.78320500270108D));
        idToNode.get(6629923333L).adjList.add(new Pair<>(idToNode.get(6629923329L), 29.78320500270108D));

        idToNode.get(11613382670L).adjList.add(new Pair<>(idToNode.get(11414647152L), 14.500932609356969D));
        idToNode.get(11414647152L).adjList.add(new Pair<>(idToNode.get(11613382670L), 14.500932609356969D));

        idToNode.get(2091890183L).adjList.add(new Pair<>(idToNode.get(8302385309L), 16.142997460498D));
        idToNode.get(8302385309L).adjList.add(new Pair<>(idToNode.get(2091890183L), 16.142997460498D));

        idToNode.get(6222582933L).adjList.add(new Pair<>(idToNode.get(6222583086L), 69.45731410975827D));
        idToNode.get(6222583086L).adjList.add(new Pair<>(idToNode.get(6222582933L), 69.45731410975827D));

        idToNode.get(5118352644L).adjList.add(new Pair<>(idToNode.get(1399709031L), 4.2205944327730505D));
        idToNode.get(1399709031L).adjList.add(new Pair<>(idToNode.get(5118352644L), 4.2205944327730505D));

        idToNode.get(11146458116L).adjList.add(new Pair<>(idToNode.get(11146458118L), 3.9192984952859073D));
        idToNode.get(11146458118L).adjList.add(new Pair<>(idToNode.get(11146458116L), 3.9192984952859073D));

        idToNode.get(9057063507L).adjList.add(new Pair<>(idToNode.get(4452331095L), 3.6978971067994415D));
        idToNode.get(4452331095L).adjList.add(new Pair<>(idToNode.get(9057063507L), 3.6978971067994415D));

        idToNode.get(6329635864L).adjList.add(new Pair<>(idToNode.get(6504507184L), 15.849755219996828D));
        idToNode.get(6504507184L).adjList.add(new Pair<>(idToNode.get(6329635864L), 15.849755219996828D));

        idToNode.get(361146956L).adjList.add(new Pair<>(idToNode.get(8944333142L), 4.80307211408779D));
        idToNode.get(8944333142L).adjList.add(new Pair<>(idToNode.get(361146956L), 4.80307211408779D));

        idToNode.get(1497173794L).adjList.add(new Pair<>(idToNode.get(3885101019L), 5.9869968803608495D));
        idToNode.get(3885101019L).adjList.add(new Pair<>(idToNode.get(1497173794L), 5.9869968803608495D));

        idToNode.get(1391341771L).adjList.add(new Pair<>(idToNode.get(8302396099L), 5.878960028273041D));
        idToNode.get(8302396099L).adjList.add(new Pair<>(idToNode.get(1391341771L), 5.878960028273041D));

        idToNode.get(5118352669L).adjList.add(new Pair<>(idToNode.get(1399708894L), 31.992417085072386D));
        idToNode.get(1399708894L).adjList.add(new Pair<>(idToNode.get(5118352669L), 31.992417085072386D));

        idToNode.get(6124734908L).adjList.add(new Pair<>(idToNode.get(6124736646L), 14.51512431467863D));
        idToNode.get(6124736646L).adjList.add(new Pair<>(idToNode.get(6124734908L), 14.51512431467863D));

        idToNode.get(2804925785L).adjList.add(new Pair<>(idToNode.get(8018405900L), 15.620894897960788D));
        idToNode.get(8018405900L).adjList.add(new Pair<>(idToNode.get(2804925785L), 15.620894897960788D));

        idToNode.get(10001784002L).adjList.add(new Pair<>(idToNode.get(10001783990L), 15.272184883781101D));
        idToNode.get(10001783990L).adjList.add(new Pair<>(idToNode.get(10001784002L), 15.272184883781101D));

        idToNode.get(1435412703L).adjList.add(new Pair<>(idToNode.get(8947094255L), 5.2175392290290885D));
        idToNode.get(8947094255L).adjList.add(new Pair<>(idToNode.get(1435412703L), 5.2175392290290885D));

        idToNode.get(10000585408L).adjList.add(new Pair<>(idToNode.get(10000585347L), 4.7877445862052035D));
        idToNode.get(10000585347L).adjList.add(new Pair<>(idToNode.get(10000585408L), 4.7877445862052035D));

        idToNode.get(76472216L).adjList.add(new Pair<>(idToNode.get(2190877758L), 6.402986125620754D));
        idToNode.get(2190877758L).adjList.add(new Pair<>(idToNode.get(76472216L), 6.402986125620754D));

        idToNode.get(1391387317L).adjList.add(new Pair<>(idToNode.get(1391387466L), 5.032361527546576D));
        idToNode.get(1391387466L).adjList.add(new Pair<>(idToNode.get(1391387317L), 5.032361527546576D));

        idToNode.get(42054174L).adjList.add(new Pair<>(idToNode.get(6202094632L), 21.60304816383599D));
        idToNode.get(6202094632L).adjList.add(new Pair<>(idToNode.get(42054174L), 21.60304816383599D));

        idToNode.get(259068657L).adjList.add(new Pair<>(idToNode.get(1391364033L), 87.48374307054517D));
        idToNode.get(1391364033L).adjList.add(new Pair<>(idToNode.get(259068657L), 87.48374307054517D));

        idToNode.get(6452986374L).adjList.add(new Pair<>(idToNode.get(10781838439L), 162.15217880140676D));
        idToNode.get(10781838439L).adjList.add(new Pair<>(idToNode.get(6452986374L), 162.15217880140676D));

        idToNode.get(6780740039L).adjList.add(new Pair<>(idToNode.get(6783053280L), 11.422728600956816D));
        idToNode.get(6783053280L).adjList.add(new Pair<>(idToNode.get(6780740039L), 11.422728600956816D));

        idToNode.get(31152623L).adjList.add(new Pair<>(idToNode.get(10215791789L), 22.0912475079953D));
        idToNode.get(10215791789L).adjList.add(new Pair<>(idToNode.get(31152623L), 22.0912475079953D));

        idToNode.get(8560715522L).adjList.add(new Pair<>(idToNode.get(4439693254L), 1.535112510325986D));
        idToNode.get(4439693254L).adjList.add(new Pair<>(idToNode.get(8560715522L), 1.535112510325986D));

        idToNode.get(259068448L).adjList.add(new Pair<>(idToNode.get(1391403002L), 66.71948462589948D));
        idToNode.get(1391403002L).adjList.add(new Pair<>(idToNode.get(259068448L), 66.71948462589948D));

        idToNode.get(5356267576L).adjList.add(new Pair<>(idToNode.get(5356267594L), 14.307573022271624D));
        idToNode.get(5356267594L).adjList.add(new Pair<>(idToNode.get(5356267576L), 14.307573022271624D));

        idToNode.get(5241753846L).adjList.add(new Pair<>(idToNode.get(489403331L), 3.7901705920506172D));
        idToNode.get(489403331L).adjList.add(new Pair<>(idToNode.get(5241753846L), 3.7901705920506172D));

        idToNode.get(10721250144L).adjList.add(new Pair<>(idToNode.get(10737405232L), 1.628493071341232D));
        idToNode.get(10737405232L).adjList.add(new Pair<>(idToNode.get(10721250144L), 1.628493071341232D));

        idToNode.get(3808908023L).adjList.add(new Pair<>(idToNode.get(8947094221L), 5.93956669655471D));
        idToNode.get(8947094221L).adjList.add(new Pair<>(idToNode.get(3808908023L), 5.93956669655471D));

        idToNode.get(6382758863L).adjList.add(new Pair<>(idToNode.get(8019229135L), 23.52699713571775D));
        idToNode.get(8019229135L).adjList.add(new Pair<>(idToNode.get(6382758863L), 23.52699713571775D));

        idToNode.get(2796371887L).adjList.add(new Pair<>(idToNode.get(10791047720L), 16.77784828367946D));
        idToNode.get(10791047720L).adjList.add(new Pair<>(idToNode.get(2796371887L), 16.77784828367946D));

        idToNode.get(1391363805L).adjList.add(new Pair<>(idToNode.get(8302385283L), 3.517048995521612D));
        idToNode.get(8302385283L).adjList.add(new Pair<>(idToNode.get(1391363805L), 3.517048995521612D));

        idToNode.get(10878204991L).adjList.add(new Pair<>(idToNode.get(10878227963L), 5.865233381000397D));
        idToNode.get(10878227963L).adjList.add(new Pair<>(idToNode.get(10878204991L), 5.865233381000397D));

        idToNode.get(8652669171L).adjList.add(new Pair<>(idToNode.get(7176270544L), 2.467124267653044D));
        idToNode.get(7176270544L).adjList.add(new Pair<>(idToNode.get(8652669171L), 2.467124267653044D));

        idToNode.get(41958734L).adjList.add(new Pair<>(idToNode.get(1399708600L), 21.887025167573984D));
        idToNode.get(1399708600L).adjList.add(new Pair<>(idToNode.get(41958734L), 21.887025167573984D));

        idToNode.get(259067758L).adjList.add(new Pair<>(idToNode.get(8302385292L), 34.28788747647321D));
        idToNode.get(8302385292L).adjList.add(new Pair<>(idToNode.get(259067758L), 34.28788747647321D));

        idToNode.get(7350336549L).adjList.add(new Pair<>(idToNode.get(4439692651L), 2.1619885308856945D));
        idToNode.get(4439692651L).adjList.add(new Pair<>(idToNode.get(7350336549L), 2.1619885308856945D));

        idToNode.get(1391462131L).adjList.add(new Pair<>(idToNode.get(1391462142L), 7.8073043370530835D));
        idToNode.get(1391462142L).adjList.add(new Pair<>(idToNode.get(1391462131L), 7.8073043370530835D));

        idToNode.get(5135685065L).adjList.add(new Pair<>(idToNode.get(10878204990L), 8.50612672538034D));
        idToNode.get(10878204990L).adjList.add(new Pair<>(idToNode.get(5135685065L), 8.50612672538034D));

        idToNode.get(1478005388L).adjList.add(new Pair<>(idToNode.get(6221926566L), 3.067760088475959D));
        idToNode.get(6221926566L).adjList.add(new Pair<>(idToNode.get(1478005388L), 3.067760088475959D));

        idToNode.get(9986576629L).adjList.add(new Pair<>(idToNode.get(4177095287L), 21.591410229023698D));
        idToNode.get(4177095287L).adjList.add(new Pair<>(idToNode.get(9986576629L), 21.591410229023698D));

        idToNode.get(6096731212L).adjList.add(new Pair<>(idToNode.get(10008921880L), 0.8044100610240525D));
        idToNode.get(10008921880L).adjList.add(new Pair<>(idToNode.get(6096731212L), 0.8044100610240525D));

        idToNode.get(5402551607L).adjList.add(new Pair<>(idToNode.get(42005915L), 22.32142839451544D));
        idToNode.get(42005915L).adjList.add(new Pair<>(idToNode.get(5402551607L), 22.32142839451544D));
    }
}

class MapJson {
    ArrayList<Cluster> elements;
}

class Cluster {
    String type;
    long id;
    ArrayList<Long> nodes;
    ArrayList<Geometry> geometry;
}

class Geometry {
    Double lat;
    Double lon;
}

class Node {
    boolean visited;
    long val;
    long id;
    ArrayList<Pair<Node, Double>> adjList;
    Geometry location;

    public Node(long id, ArrayList<Pair<Node, Double>> adjList, Geometry location) {
        this.id = id;
        this.adjList = adjList;
        this.location = location;
        this.visited = false;
    }
}
