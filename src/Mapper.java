import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class Mapper {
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Heatmap Example");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);

            // Load data
            String geoDataPath = "resources/MassZipLatLon.csv";
            String categoryDataPath = "resources/Percentile_Ranked_Data.csv";

            Map<String, GeoPosition> geoData = loadGeoData(geoDataPath);
            System.out.println("Geo Data Loaded: " + geoData.size() + " entries.");
            List<CategoryData> categoryDataList = loadCategoryData(categoryDataPath);
            System.out.println("Category Data Loaded: " + categoryDataList.size() + " entries.");

            // Create a JXMapViewer instance
            JXMapViewer mapViewer = new JXMapViewer();

            // Set the tile factory (OpenStreetMap)
            TileFactoryInfo info = new TileFactoryInfo(1, 15, 17,
                    256, true, true,
                    "https://tile.openstreetmap.org",
                    "x", "y", "z") {
                @Override
                public String getTileUrl(int x, int y, int zoom) {
                    return this.baseURL + "/" + zoom + "/" + x + "/" + y + ".png";
                }
            };

            DefaultTileFactory tileFactory = new DefaultTileFactory(info);
            mapViewer.setTileFactory(tileFactory);

            // Set the initial zoom and center position
            mapViewer.setZoom(4);
            mapViewer.setAddressLocation(new GeoPosition(50.8503, 5.6908)); // Maastricht coordinates
            System.out.println("Map Centered at Maastricht coordinates.");

            // Create heatmaps for each category
            for (String category : new String[]{"Essential Services", "Food and Drink", "Entertainment and Leisure", "Finance and Business", "Retail and Shopping"}) {
                System.out.println("Creating heatmap for category: " + category);
                createHeatmap(mapViewer, geoData, categoryDataList, category);
            }

            frame.add(new JScrollPane(mapViewer));
            frame.setVisible(true);
        });
    }

    private static void createHeatmap(JXMapViewer mapViewer, Map<String, GeoPosition> geoData, List<CategoryData> categoryDataList, String category) {
        List<GeoPosition> geoPositions = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();

        for (CategoryData data : categoryDataList) {
            GeoPosition position = geoData.get(data.getPostalCode());
            if (position != null) {
                geoPositions.add(position);
                scores.add(data.getScore(category));
            }
        }

    //    System.out.println("GeoPositions size for category " + category + ": " + geoPositions.size());
    //    System.out.println("Scores size for category " + category + ": " + scores.size());

        // Normalize scores
        int maxScore = scores.stream().max(Integer::compareTo).orElse(1);
        List<Double> normalizedScores = scores.stream().map(score -> score / (double) maxScore).collect(Collectors.toList());

        // Create waypoints
        Set<HeatmapWaypoint> waypoints = new HashSet<>();
        for (int i = 0; i < geoPositions.size(); i++) {
            waypoints.add(new HeatmapWaypoint(geoPositions.get(i), normalizedScores.get(i)));
        }

     //   System.out.println("Waypoints size for category " + category + ": " + waypoints.size());

        // Create a waypoint painter
        HeatmapWaypointPainter painter = new HeatmapWaypointPainter(waypoints);
        mapViewer.setOverlayPainter(painter);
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
                throw new IllegalArgumentException("Unknown category: " + category);
        }
    }
}

// Custom waypoint class for heatmap points
class HeatmapWaypoint implements Waypoint {
    private final GeoPosition position;
    private final double normalizedScore;

    public HeatmapWaypoint(GeoPosition position, double normalizedScore) {
        this.position = position;
        this.normalizedScore = normalizedScore;
    }

    public GeoPosition getPosition() {
        return position;
    }

    public double getNormalizedScore() {
        return normalizedScore;
    }
}

// Custom painter for heatmap waypoints
class HeatmapWaypointPainter extends WaypointPainter<HeatmapWaypoint> {
    public HeatmapWaypointPainter(Set<HeatmapWaypoint> waypoints) {
        super();
        setWaypoints(waypoints);
    }

    @Override
    protected void doPaint(Graphics2D g, JXMapViewer map, int width, int height) {
        for (HeatmapWaypoint waypoint : getWaypoints()) {
            Point2D point = map.getTileFactory().geoToPixel(waypoint.getPosition(), map.getZoom());
            Rectangle rect = map.getViewportBounds();

            int x = (int) (point.getX() - rect.getX());
            int y = (int) (point.getY() - rect.getY());

            // Draw heatmap point
            float alpha = (float) waypoint.getNormalizedScore();
            g.setColor(new Color(1.0f - alpha, alpha, 0.0f, 0.5f)); // Color gradient from red to green
            g.fillOval(x - 5, y - 5, 10, 10);
        }
    }
}
