import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.CenterMapListener;
import org.jxmapviewer.input.PanKeyListener;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MapViewerWithRoadsExample {

    static JXMapViewer mapViewer = new JXMapViewer();
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Setup JXMapViewer
            
            mapViewer.setTileFactory(new DefaultTileFactory(new OSMTileFactoryInfo()));

            // Set the zoom level and center position
            mapViewer.setZoom(5);
            GeoPosition maastricht = new GeoPosition(50.8513682, 5.6909725);
            mapViewer.setAddressLocation(maastricht);


            // Setup JFrame
            JFrame frame = new JFrame("Map Viewer with Roads Example");
            frame.getContentPane().add(mapViewer);
            frame.setSize(800, 600);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            //RoadPainter roadPainter = new RoadPainter
            
        });
    }

    // RoadPainter class
    public static class RoadPainter implements Painter<JXMapViewer> {
        private List<GeoPosition> track;

        public RoadPainter(List<GeoPosition> track) {
            this.track = track;
        }

        @Override
        public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
            g = (Graphics2D) g.create();

            // Convert from viewport to world bitmap
            Rectangle rect = map.getViewportBounds();
            g.translate(-rect.x, -rect.y);

            g.setColor(Color.RED);
            g.setStroke(new BasicStroke(2));

            // Draw the track
            drawTrack(g, map);

            g.dispose();
        }

        private void drawTrack(Graphics2D g, JXMapViewer map) {
            int lastX = 0;
            int lastY = 0;
            boolean first = true;

            for (GeoPosition gp : track) {
                // Convert geo-coordinate to world bitmap pixel
                Point2D pt = map.getTileFactory().geoToPixel(gp, map.getZoom());

                if (first) {
                    first = false;
                } else {
                    g.drawLine(lastX, lastY, (int) pt.getX(), (int) pt.getY());
                }

                lastX = (int) pt.getX();
                lastY = (int) pt.getY();
            }
        }
        public static void drawPath(long lat1, long long1, long lat2, long long2) {
             // Define waypoints
             GeoPosition waypoint1 = new GeoPosition(lat1, long1);
             GeoPosition waypoint2 = new GeoPosition(lat2, long2);
             Set<Waypoint> waypoints = new HashSet<>();
             waypoints.add(new DefaultWaypoint(waypoint1));
             waypoints.add(new DefaultWaypoint(waypoint2));
 
             WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
             waypointPainter.setWaypoints(waypoints);
 
             // Define the road
             List<GeoPosition> roadTrack = Arrays.asList(waypoint1, waypoint2);
             RoadPainter roadPainter = new RoadPainter(roadTrack);
 
             // Combine waypoint and road painters
             CompoundPainter<JXMapViewer> painter = new CompoundPainter<>(waypointPainter, roadPainter);
             mapViewer.setOverlayPainter(painter);
            
        }
    }
}
