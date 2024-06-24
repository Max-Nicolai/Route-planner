import java.util.Map;

public class GeoJsonItem
{
    private Map<String, String> attributes;
    private double latitude;
    private double longitude;
    public Object getLatitude;

    public GeoJsonItem(Map<String, String> attributes, double latitude, double longitude)
    {
        this.attributes = attributes;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Map<String, String> getAttributes()
    {
        return attributes;
    }

    public double getLatitude()
    {
        return latitude;
    }

    public double getLongitude()
    {
        return longitude;
    }

    public String getType()
    {
        if (attributes.containsKey("shop"))
        {
            return attributes.get("shop");
        }
        else if (attributes.containsKey("amenity"))
        {
            return attributes.get("amenity");
        }
        else if (attributes.containsKey("tourism"))
        {
            return attributes.get("tourism");
        }
        return null;
    }

    @Override
    public String toString()
    {
        return "GeoJsonItem{" +
                "attributes=" + attributes +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                '}';
    }
}