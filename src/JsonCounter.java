
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;

public class JsonCounter
{

    public static void main(String[] args)
    {
        String amenityFilePath = "counter/src/main/resources/amenity.geojson";
        String shopFilePath = "counter/src/main/resources/shop.geojson";
        String tourismFilePath = "counter/src/main/resources/tourism.geojson";
        String outputFilePath = "counter/src/main/resources/counter.txt";

        try
        {
            Map<String, Integer> amenityCounts = processGeoJson(amenityFilePath, "amenity");
            Map<String, Integer> shopCounts = processGeoJson(shopFilePath, "shop");
            Map<String, Integer> tourismCounts = processGeoJson(tourismFilePath, "tourism");

            StringBuilder output = new StringBuilder();
            output.append("Amenity Counts: ").append(amenityCounts).append(System.lineSeparator());
            output.append("Shop Counts: ").append(shopCounts).append(System.lineSeparator());
            output.append("Tourism Counts: ").append(tourismCounts).append(System.lineSeparator());

            writeToFile(outputFilePath, output.toString());

            System.out.println("Results written to " + outputFilePath);

        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    public static Map<String, Integer> processGeoJson(String filePath, String attributeName) throws IOException
    {
        Map<String, Integer> counts = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(new File(filePath));
        JsonNode features = rootNode.get("features");

        if (features.isArray())
        {
            for (JsonNode feature : features)
            {
                JsonNode properties = feature.get("properties");
                if (properties != null)
                {
                    JsonNode attributeNode = properties.get(attributeName);
                    if (attributeNode != null)
                    {
                        String attributeValue = attributeNode.asText();
                        counts.put(attributeValue, counts.getOrDefault(attributeValue, 0) + 1);
                    }
                }
            }
        }

        return counts;
    }

    public static void writeToFile(String filePath, String content) throws IOException
    {
        Files.write(Paths.get(filePath), content.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}