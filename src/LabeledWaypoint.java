import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;

class LabeledWaypoint extends DefaultWaypoint {
    private final String label;
    private final Color color;

    public LabeledWaypoint(GeoPosition coord, String label, Color color) {
        super(coord);
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public Color getColor() {return color;}
}
