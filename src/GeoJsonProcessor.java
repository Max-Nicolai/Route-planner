
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class GeoJsonProcessor
{

    public static List<GeoJsonItem> processGeoJson(String filePath) throws IOException
    {
        List<GeoJsonItem> items = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(new File(filePath));
        JsonNode features = rootNode.get("features");

        if (features.isArray())
        {
            for (JsonNode feature : features)
            {
                JsonNode properties = feature.get("properties");
                JsonNode geometry = feature.get("geometry");

                if (properties != null && geometry != null)
                {
                    Map<String, String> attributes = new HashMap<>();
                    Iterator<Map.Entry<String, JsonNode>> fields = properties.fields();
                    while (fields.hasNext())
                    {
                        Map.Entry<String, JsonNode> field = fields.next();
                        attributes.put(field.getKey(), field.getValue().asText());
                    }

                    if (geometry.has("coordinates"))
                    {
                        JsonNode coordinates = geometry.get("coordinates");
                        double lon = coordinates.get(0).asDouble();
                        double lat = coordinates.get(1).asDouble();

                        GeoJsonItem item = new GeoJsonItem(attributes, lat, lon);
                        items.add(item);
                    }
                }
            }
        }

        return items;
    }


    public static void main(String[] args)
    {
        try
        {
            String filePath = "path/to/your/geojson/file.geojson";
            List<GeoJsonItem> result = processGeoJson(filePath);

            // Output the results
            for (GeoJsonItem item : result)
            {
                System.out.println(item);
            }

        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }
}
