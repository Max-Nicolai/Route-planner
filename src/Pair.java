public class Pair<t, p> {
    t first;
    p second;

    public Pair(t first, p second) {
        this.first = first;
        this.second = second;
    }

    public Pair() {
    }

    public Pair(t[] coordinates)
    {
        first = coordinates[0];
        second = (p)coordinates[1];
    }
}
