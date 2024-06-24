import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;

public class LabeledDefaultWaypoint extends DefaultWaypoint {
    private String label;

    public LabeledDefaultWaypoint(GeoPosition position, String label) {
        super(position);
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

