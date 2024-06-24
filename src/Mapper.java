import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import javax.swing.*;
import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.geom.Point2D;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class Mapper {
    private static Map<String, GeoPosition> geoData;
    private static List<CategoryData> categoryDataList;
    private static MapViewer mapViewer;
    private static Map<String, HeatmapWaypointPainter> heatmapPainters = new HashMap<>();
    private static HeatmapWaypointPainter totalHeatmapPainter;
    private static String[] categories = {
            "Essential Services", 
            "Food and Drink", 
            "Entertainment and Leisure", 
            "Finance and Business", 
            "Retail and Shopping"
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Heatmap Example");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);

            // Load data
            String geoDataPath = "resources/MassZipLatLon.csv";
            String categoryDataPath = "resources/Percentile_Ranked_Data.csv";

            geoData = loadGeoData(geoDataPath);
            System.out.println("Geo Data Loaded: " + geoData.size() + " entries.");
            categoryDataList = loadCategoryData(categoryDataPath);
            System.out.println("Category Data Loaded: " + categoryDataList.size() + " entries.");

            // Initialize MapViewer
            mapViewer = new MapViewer();
            JPanel mapPanel = mapViewer.initializeMap();

            // Create heatmaps for each category
            for (String category : categories) {
                System.out.println("Creating heatmap for category: " + category);
                HeatmapWaypointPainter painter = createHeatmap(mapViewer.mapViewer, geoData, categoryDataList, category);
                heatmapPainters.put(category, painter);
            }

            // Create total heatmap
            totalHeatmapPainter = createTotalHeatmap(mapViewer.mapViewer, geoData, categoryDataList);
            heatmapPainters.put("Total Score", totalHeatmapPainter);

            // Create JComboBox for category selection
            JComboBox<String> categoryComboBox = new JComboBox<>(categories);
            categoryComboBox.addItem("Total Score"); // Add total score option
            categoryComboBox.addActionListener(e -> {
                String selectedCategory = (String) categoryComboBox.getSelectedItem();
                System.out.println("Selected category: " + selectedCategory);
                mapViewer.mapViewer.setOverlayPainter(heatmapPainters.get(selectedCategory));
            });

            // Add components to frame
            frame.setLayout(new BorderLayout());
            frame.add(categoryComboBox, BorderLayout.NORTH);
            frame.add(mapPanel, BorderLayout.CENTER);
            frame.setVisible(true);

            // Set initial heatmap
            categoryComboBox.setSelectedIndex(0);
        });
    }

    private static Map<String, GeoPosition> loadGeoData(String filePath) {
        Map<String, GeoPosition> geoData = new HashMap<>();
        try (FileReader reader = new FileReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withDelimiter(';').withFirstRecordAsHeader())) {
            for (CSVRecord csvRecord : csvParser) {
                String postalCode = csvRecord.get(0);
                double latitude = Double.parseDouble(csvRecord.get(1).replace(',', '.'));
                double longitude = Double.parseDouble(csvRecord.get(2).replace(',', '.'));
                geoData.put(postalCode, new GeoPosition(latitude, longitude));
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
        return geoData;
    }

    private static List<CategoryData> loadCategoryData(String filePath) {
        List<CategoryData> categoryDataList = new ArrayList<>();
        try (FileReader reader = new FileReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            System.out.println("Headers: " + csvParser.getHeaderNames());
            for (CSVRecord csvRecord : csvParser) {
                try {
                    System.out.println("CSV Record: " + csvRecord);
                    String postalCode = csvRecord.get("Postal Code");
                    int essentialServices = parseIntSafe(csvRecord.get("Essential Services"));
                    int foodAndDrink = parseIntSafe(csvRecord.get("Food and Drink"));
                    int entertainmentAndLeisure = parseIntSafe(csvRecord.get("Entertainment and Leisure"));
                    int financeAndBusiness = parseIntSafe(csvRecord.get("Finance and Business"));
                    int retailAndShopping = parseIntSafe(csvRecord.get("Retail and Shopping"));

                    categoryDataList.add(new CategoryData(postalCode, essentialServices, foodAndDrink, entertainmentAndLeisure, financeAndBusiness, retailAndShopping));
                } catch (NumberFormatException e) {
                    System.err.println("Skipping invalid record: " + csvRecord);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return categoryDataList;
    }

    private static int parseIntSafe(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            System.err.println("Invalid integer value: " + value);
            throw e;
        }
    }

    private static HeatmapWaypointPainter createHeatmap(JXMapViewer mapViewer, Map<String, GeoPosition> geoData, List<CategoryData> categoryDataList, String category) {
        List<GeoPosition> geoPositions = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();

        for (CategoryData data : categoryDataList) {
            GeoPosition position = geoData.get(data.getPostalCode());
            if (position != null) {
                geoPositions.add(position);
                scores.add(data.getScore(category));
            }
        }

        // Normalize scores
        int maxScore = scores.stream().max(Integer::compareTo).orElse(1);
        List<Double> normalizedScores = scores.stream().map(score -> score / (double) maxScore).collect(Collectors.toList());

        // Create waypoints
        Set<HeatmapWaypoint> waypoints = new HashSet<>();
        for (int i = 0; i < geoPositions.size(); i++) {
            waypoints.add(new HeatmapWaypoint(geoPositions.get(i), normalizedScores.get(i)));
        }

        // Create a waypoint painter
        return new HeatmapWaypointPainter(waypoints);
    }

    private static HeatmapWaypointPainter createTotalHeatmap(JXMapViewer mapViewer, Map<String, GeoPosition> geoData, List<CategoryData> categoryDataList) {
        Map<GeoPosition, Double> totalScores = new HashMap<>();

        // Aggregate scores for each geo position
        for (CategoryData data : categoryDataList) {
            GeoPosition position = geoData.get(data.getPostalCode());
            if (position != null) {
                double currentScore = totalScores.getOrDefault(position, 0.0);
                double categoryScore = (double) data.getTotalScore();
                totalScores.put(position, currentScore + categoryScore);
            }
        }

        // Normalize total scores
        double maxTotalScore = totalScores.values().stream().max(Double::compareTo).orElse(1.0);
        Set<HeatmapWaypoint> totalWaypoints = totalScores.entrySet().stream()
                .map(entry -> new HeatmapWaypoint(entry.getKey(), entry.getValue() / maxTotalScore))
                .collect(Collectors.toSet());

        // Create a waypoint painter for total heatmap
        return new HeatmapWaypointPainter(totalWaypoints);
    }
}

// CategoryData class to hold the category scores for each postal code
class CategoryData {
    private final String postalCode;
    private final int essentialServices;
    private final int foodAndDrink;
    private final int entertainmentAndLeisure;
    private final int financeAndBusiness;
    private final int retailAndShopping;

    public CategoryData(String postalCode, int essentialServices, int foodAndDrink, int entertainmentAndLeisure, int financeAndBusiness, int retailAndShopping) {
        this.postalCode = postalCode;
        this.essentialServices = essentialServices;
        this.foodAndDrink = foodAndDrink;
        this.entertainmentAndLeisure = entertainmentAndLeisure;
        this.financeAndBusiness = financeAndBusiness;
        this.retailAndShopping = retailAndShopping;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public int getScore(String category) {
        switch (category) {
            case "Essential Services":
                return essentialServices;
            case "Food and Drink":
                return foodAndDrink;
            case "Entertainment and Leisure":
                return entertainmentAndLeisure;
            case "Finance and Business":
                return financeAndBusiness;
            case "Retail and Shopping":
                return retailAndShopping;
            default:
                return 0;
        }
    }

    public int getTotalScore() {
        return essentialServices + foodAndDrink + entertainmentAndLeisure + financeAndBusiness + retailAndShopping;
    }
}

// Custom waypoint class for heatmap visualization
class HeatmapWaypoint implements Waypoint {
    private final GeoPosition geoPosition;
    private final double normalizedScore;

    public HeatmapWaypoint(GeoPosition geoPosition, double normalizedScore) {
        this.geoPosition = geoPosition;
        this.normalizedScore = normalizedScore;
    }

    public GeoPosition getGeoPosition() {
        return geoPosition;
    }

    public double getNormalizedScore() {
        return normalizedScore;
    }

    @Override
    public GeoPosition getPosition() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPosition'");
    }
}

// Custom waypoint painter for heatmap visualization
class HeatmapWaypointPainter implements Painter<JXMapViewer> {
    private final Set<HeatmapWaypoint> waypoints;

    public HeatmapWaypointPainter(Set<HeatmapWaypoint> waypoints) {
        this.waypoints = waypoints;
    }

    @Override
    public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
        Rectangle rect = map.getViewportBounds();
        for (HeatmapWaypoint waypoint : waypoints) {
            Point2D point = map.getTileFactory().geoToPixel(waypoint.getGeoPosition(), map.getZoom());
            int x = (int) (point.getX() - rect.getX());
            int y = (int) (point.getY() - rect.getY());

            // Draw heatmap point
            float alpha = (float) waypoint.getNormalizedScore();
            g.setColor(new Color(1.0f - alpha, alpha, 0.0f, 0.5f)); // Color gradient from red to green
            g.fillOval(x - 5, y - 5, 10, 10);
        }
    }
}
