import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.WaypointPainter;
import org.jxmapviewer.viewer.Waypoint;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Set;

public class CustomWaypointPainter extends WaypointPainter<Waypoint> {
    @Override
    protected void doPaint(Graphics2D g, JXMapViewer map, int width, int height) {
        g = (Graphics2D) g.create();
        for (Waypoint w : getWaypoints()) {
            if (w instanceof CustomWaypoint) {
                CustomWaypoint cw = (CustomWaypoint) w;
                Point2D point = map.getTileFactory().geoToPixel(w.getPosition(), map.getZoom());

                g.setColor(cw.getColor());
                g.fill(new Ellipse2D.Double(point.getX() - 5, point.getY() - 5, 10, 10));
            }
        }
        g.dispose();
    }
}