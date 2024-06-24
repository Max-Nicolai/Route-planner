import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointRenderer;

import java.awt.*;
import java.awt.geom.Point2D;

class LabeledWaypointRenderer implements WaypointRenderer<Waypoint> {
    private final WaypointRenderer<Waypoint> defaultRenderer;

    public LabeledWaypointRenderer(WaypointRenderer<Waypoint> defaultRenderer) {
        this.defaultRenderer = defaultRenderer;
    }

    @Override
    public void paintWaypoint(Graphics2D g, JXMapViewer map, Waypoint waypoint) {
        Point2D point = map.getTileFactory().geoToPixel(waypoint.getPosition(), map.getZoom());
        int x = (int) point.getX();
        int y = (int) point.getY();

        // Save original graphics context state
        Color originalColor = g.getColor();
        Font originalFont = g.getFont();

        if (waypoint instanceof LabeledWaypoint) {
            LabeledWaypoint lw = (LabeledWaypoint) waypoint;

            // Draw a larger circle at the waypoint with the waypoint's color
            g.setColor(lw.getColor());
            g.fillOval(x - 10, y - 10, 20, 20);

            // Draw the label centered on the waypoint
            g.setFont(new Font("Arial", Font.PLAIN, 14));
            g.setColor(Color.BLACK);
            FontMetrics fm = g.getFontMetrics();
            int labelWidth = fm.stringWidth(lw.getLabel());
            int labelHeight = fm.getHeight();
            g.drawString(lw.getLabel(), x - labelWidth / 2, y + labelHeight / 2);
        } else if (waypoint instanceof LabeledDefaultWaypoint) {
            // Use the default renderer to draw the DefaultWaypoint
            defaultRenderer.paintWaypoint(g, map, waypoint);

            // Draw the label slightly above the marker
            LabeledDefaultWaypoint labeledWaypoint = (LabeledDefaultWaypoint) waypoint;
            String label = labeledWaypoint.getLabel();

            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.PLAIN, 14));
            FontMetrics fm = g.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            g.drawString(label, x - labelWidth / 2, y - 18);
        }

        // Restore original graphics context state
        g.setColor(originalColor);
        g.setFont(originalFont);
    }
}
