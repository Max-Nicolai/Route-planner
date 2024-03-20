import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

import javax.swing.*;
import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MapViewerWithRoadsExample {

    static JXMapViewer mapViewer = new JXMapViewer();
    static JPanel mapPanel = new JPanel();

    public static void main(String[] args) {
        initializeMap();
    }

    public static JPanel initializeMap() {
        SwingUtilities.invokeLater(() -> {
            mapViewer.setTileFactory(new DefaultTileFactory(new OSMTileFactoryInfo()));
            mapViewer.setZoom(6);
            GeoPosition maastricht = new GeoPosition(50.8513682, 5.6909725);
            mapViewer.setAddressLocation(maastricht);

            // Map controls
            MouseInputListener mm = new PanMouseInputListener(mapViewer);
            mapViewer.addMouseListener(mm);
            mapViewer.addMouseMotionListener(mm);
            mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(mapViewer));
            // This call should be replaced with the actual coordinates you wish to draw
            // For demonstration, it's set to static coordinates

            // drawPath(DistanceCalculator.getlat1(), DistanceCalculator.getlon1(),
            // DistanceCalculator.getlat2(),
            // DistanceCalculator.getlon2());

            System.out.println("Distance between the two postal codes: "
                    + DistanceCalculator.calculateDistance(DistanceCalculator.getlat1(), DistanceCalculator.getlon1(),
                            DistanceCalculator.getlat2(), DistanceCalculator.getlon2())
                    + " km");

            // Add mapViewer to mapPanel
            mapPanel.setLayout(new BorderLayout());
            mapPanel.add(mapViewer, BorderLayout.CENTER);
        });
        return mapPanel;
    }

    public static class RoadPainter implements Painter<JXMapViewer> {
        private List<GeoPosition> track;

        public RoadPainter(List<GeoPosition> track) {
            this.track = track;
        }

        @Override
        public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
            g = (Graphics2D) g.create();
            Rectangle rect = map.getViewportBounds();
            g.translate(-rect.x, -rect.y);
            g.setColor(Color.RED);
            g.setStroke(new BasicStroke(2));
            drawTrack(g, map);
            g.dispose();
        }

        private void drawTrack(Graphics2D g, JXMapViewer map) {
            int lastX = 0;
            int lastY = 0;
            boolean first = true;
            for (GeoPosition gp : track) {
                Point2D pt = map.getTileFactory().geoToPixel(gp, map.getZoom());
                if (!first) {
                    g.drawLine(lastX, lastY, (int) pt.getX(), (int) pt.getY());
                } else {
                    first = false;
                }
                lastX = (int) pt.getX();
                lastY = (int) pt.getY();
            }
        }
    }

    public static void drawPath(double lat1, double lon1, double lat2, double lon2) {
        GeoPosition waypoint1 = new GeoPosition(lat1, lon1);
        GeoPosition waypoint2 = new GeoPosition(lat2, lon2);
        Set<Waypoint> waypoints = new HashSet<>();
        waypoints.add(new DefaultWaypoint(waypoint1));
        waypoints.add(new DefaultWaypoint(waypoint2));

        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(waypoints);

        List<GeoPosition> roadTrack = Arrays.asList(waypoint1, waypoint2);
        RoadPainter roadPainter = new RoadPainter(roadTrack);
        CompoundPainter<JXMapViewer> painter = new CompoundPainter<>(waypointPainter, roadPainter);
        mapViewer.setOverlayPainter(painter);
        // Center the map to be in between the two points
        double middleLat = (lat1 + lat2) / 2;
        double middleLong = (lon1 + lon2) / 2;
        GeoPosition middlepoint = new GeoPosition(middleLat, middleLong);
        mapViewer.setAddressLocation(middlepoint);
    }
}
