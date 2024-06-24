import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttractivenesCounter
{
    static final String amenityFilePath = "resources/amenity.geojson";
    static DistanceCalculator distanceCalculator = new DistanceCalculator();

    public AttractivenesCounter()
    {
    }

    public static Map<String, Double> countAttractive(List<Amenity> amenityInfo, double lat, double lon) throws IOException
    {
        double[] startCoord = {lat, lon};

        Map<String, Double> attractivenessMap = new HashMap<>();
        attractivenessMap.put("Essential Services", 0.0);
        attractivenessMap.put("Food and Drink", 0.0);
        attractivenessMap.put("Retail and Shopping", 0.0);
        attractivenessMap.put("Entertainment and Leisure", 0.0);
        attractivenessMap.put("Finance and Business", 0.0);

        List<GeoJsonItem> geoJsonItems = GeoJsonProcessor.processGeoJson(amenityFilePath);

        for (GeoJsonItem g : geoJsonItems)
        {
            double attractiveness = 0.0;
            int amountOfType = 0;
            String category = null;
            for (Amenity a : amenityInfo)
            {
                //      System.out.println(g.getType());
                if (g.getType().equals(a.getType()))
                {
                    amountOfType = a.count();
                    category = a.getCategory();
                    //      System.out.println("lol");
                    break;
                }
            }
            if (category != null && amountOfType > 0)
            {
                double[] endCoord = {g.getLatitude(), g.getLongitude()};
                double distance = distanceCalculator.calculateDistance(lat, lon, g.getLatitude(), g.getLongitude());
                if (distance > 0)
                {
                    attractiveness = (1.0 / amountOfType) / distance;
                    attractivenessMap.put(category, attractivenessMap.get(category) + attractiveness);
                }

                // Debugging: Print intermediate values for all categories
                //             System.out.println("Type: " + g.getType());
                //           System.out.println("Category: " + category);
                //         System.out.println("Amount of Type: " + amountOfType);
                //       System.out.println("Distance: " + distance);
                //     System.out.println("Intermediate Attractiveness: " + attractiveness);
                //   System.out.println(attractivenessMap.toString());
            }
        }

        Map<String, Integer> categoryCounts = AmenityCreator.countAmenitiesByCategory();
        System.out.println("Category Counts: " + categoryCounts);

        for (Map.Entry<String, Double> entry : attractivenessMap.entrySet())
        {
            String category = entry.getKey();
            double totalAttractiveness = entry.getValue();
            int count = categoryCounts.getOrDefault(category, 1); // Default to 1 to avoid division by zero
            if (count > 0)
            {
                attractivenessMap.put(category, totalAttractiveness / count);
            }
        }

        // Debugging: Print final normalized attractiveness values
        System.out.println("Normalized Attractiveness Map: " + attractivenessMap);

        return attractivenessMap;
    }

    public static void main(String[] args) throws IOException
    {
  /*       AmenityCreator.createAllAmenities();
        List<Amenity> amenities = AmenityCreator.getAllAmenities();
        double lat = 50.8514;
        double lon = 5.6910;

        countAttractive(amenities, lat, lon);
    
*/
        AmenityCreator.createAllAmenities();
        List<Amenity> amenities = AmenityCreator.getAllAmenities();
        String csvFile = "resources/MassZipLatLon.csv";
        String outputFile = "resources/attractivenessMaastricht.txt";
        ArrayList<Pair<Double, Double>> coords = new ArrayList<>();
        ArrayList<String> codes = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile));
             BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile)))
        {

            String line;
            boolean header = true;

            // Read the CSV file line by line
            while ((line = br.readLine()) != null)
            {
                if (header)
                {
                    header = false;
                    continue; // Skip header line
                }

                String[] values = line.split(";");
                if (values.length < 3)
                {
                    continue; // Skip lines with insufficient data
                }

                String postalCode = values[0].trim();
                String latStr = values[1].trim().replace(" ", "").replace(",", ".");
                String lonStr = values[2].trim().replace(" ", "").replace(",", ".");

                double lat = Double.parseDouble(latStr);
                double lon = Double.parseDouble(lonStr);

                // Debug output to ensure values are read correctly
                System.out.println("Read values - Postal Code: " + postalCode + ", Latitude: " + lat + ", Longitude: " + lon);

                codes.add(postalCode);
                coords.add(new Pair<>(lat, lon));
            }

            for (int i = 0; i < codes.size(); i++)
            {

                double lat = coords.get(i).first;
                double lon = coords.get(i).second;
                String postalCode = codes.get(i);

                // Debug output to ensure values are read correctly
                System.out.println("Read values - Postal Code: " + postalCode + ", Latitude: " + lat + ", Longitude: " + lon);

                // Calculate attractiveness for the current postal code
                Map<String, Double> attractiveness = countAttractive(amenities, lat, lon);

                // Write the results to the output file
                bw.write("Postal Code: " + postalCode + "\n");
                for (Map.Entry<String, Double> entry : attractiveness.entrySet())
                {
                    bw.write(entry.getKey() + ": " + String.format("%.4f", entry.getValue()) + "\n");
                }
                bw.write("\n"); // Add a blank line between postal codes
            }
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }
}
    
