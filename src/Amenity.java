public class Amenity
{
    private String type;
    private int count;
    private String category;

    public Amenity(String type, String category, int count)
    {
        this.type = type;
        this.category = category;
        this.count = count;
    }

    public String getType()
    {
        return type;
    }

    public String getCategory()
    {
        return category;
    }

    public int count()
    {
        return count;
    }
}
