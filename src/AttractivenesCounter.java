import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttractivenesCounter
{
    static GeoJsonProcessor processor = new GeoJsonProcessor();
    static final String amenityFilePath = "resources/amenity.geojson";
    static final String shopFilePath = "resources/shop.geojson";
    static final String tourismFilePath = "resources/tourism.geojson";
    static DistanceCalculator distanceCalculator = new DistanceCalculator();

    public AttractivenesCounter()
    {

    }

    public static Map<String, Double> countAttractive(List<Amenity> amenityInfo, double lat, double lon) throws IOException
    {
        double attractiveness = 0.0;
        double[] startCoord = {lat, lon};

        Map<String, Double> attractivenessMap = new HashMap<>();
        attractivenessMap.put("Essential Services", 0.0);
        attractivenessMap.put("Food and Drink", 0.0);
        attractivenessMap.put("Retail and Shopping", 0.0);
        attractivenessMap.put("Entertainment and Leisure", 0.0);
        attractivenessMap.put("Finance and Business", 0.0);
        List<GeoJsonItem> geoJsonItems = processor.processGeoJson(amenityFilePath);

        for (GeoJsonItem g : geoJsonItems)
        {
            int amountOfType = 0;
            String category = null;
            for (Amenity a : amenityInfo)
            {
                System.out.println(g.getType() + " " + a.getType());
                if (g.getType().equals(a.getType()))
                {
                    amountOfType = a.count();
                    category = a.getCategory();
                    break;
                }
            }
            if (category != null)
            {
                double[] endCoord = {g.getLatitude(), g.getLongitude()};
                System.out.println(g.getLatitude() + " " + g.getLongitude());
                //   double distance = distanceCalculator.calculateDistancePath(startCoord, endCoord);
                double distance = distanceCalculator.calculateDistance(lat, lon, g.getLatitude(), g.getLongitude());
                System.out.println(distance);
                attractiveness += (1 / amountOfType) / distance; //distance needs to be modified according to a formula which i still have to choose
                System.out.println(amountOfType);
                System.out.println((1 / amountOfType) / distance);
                System.out.println(attractiveness);
                System.out.println(category);
                attractivenessMap.put(category, attractivenessMap.get(category) + attractiveness);
            }
        }
        return attractivenessMap;
    }

    public static void main(String[] args) throws IOException
    {
        AmenityCreator.createAllAmenities();
        List<Amenity> amenities = AmenityCreator.getAllAmenities();
        Map<String, Double> attractiveness = countAttractive(amenities, 50.851368, 5.690973);
        System.out.println(attractiveness);
    }
}
