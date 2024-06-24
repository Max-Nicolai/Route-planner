import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointRenderer;

import java.awt.*;
import java.awt.geom.Point2D;

class LabeledWaypointRenderer implements WaypointRenderer<Waypoint> {
    @Override
    public void paintWaypoint(Graphics2D g, JXMapViewer map, Waypoint waypoint) {
        if (waypoint instanceof LabeledWaypoint) {
            LabeledWaypoint lw = (LabeledWaypoint) waypoint;
            Point2D point = map.getTileFactory().geoToPixel(waypoint.getPosition(), map.getZoom());

            // Draw a larger circle at the waypoint with the waypoint's color
            g.setColor(lw.getColor());
            g.fillOval((int) point.getX() - 10, (int) point.getY() - 10, 20, 20);

            // Draw the label centered on the waypoint
            g.setFont(new Font("Arial", Font.PLAIN, 14)); // Set the font to the Graphics2D object
            g.setColor(lw.getColor().darker()); // Set the label color
            FontMetrics fm = g.getFontMetrics();
            int labelWidth = fm.stringWidth(lw.getLabel());
            int labelHeight = fm.getHeight();
            g.drawString(lw.getLabel(), (int) point.getX() - labelWidth / 2, (int) point.getY() + labelHeight / 2);
        } else if(waypoint instanceof LabeledDefaultWaypoint) {
            LabeledDefaultWaypoint labeledWaypoint = (LabeledDefaultWaypoint) waypoint;
            String label = labeledWaypoint.getLabel();

            // Draw the original marker (you need to customize this part based on your existing marker drawing code)
            // For example, draw a small circle as the marker
            g.setColor(Color.RED);
            g.fillOval(-5, -5, 10, 10);

            // Draw the label
            g.setColor(Color.BLACK);
            g.drawString(label, -5, -10);
        }
    }
}
