import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.*;

import javax.swing.*;
import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MapViewer {

    static JXMapViewer mapViewer = new JXMapViewer();
    static JPanel mapPanel = new JPanel();
    static Set<Waypoint> waypoints = new HashSet<>();
    static List<RoadPainter> roadPainters = new ArrayList<>();
    static double exactPathDistance;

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

            // Add mapViewer to mapPanel
            mapPanel.setLayout(new BorderLayout());
            mapPanel.add(mapViewer, BorderLayout.CENTER);
        });

        return mapPanel;
    }


    public static class RoadPainter implements Painter<JXMapViewer> {
        private List<GeoPosition> track;
        private Color color;
        private Stroke stroke;

        public RoadPainter(List<GeoPosition> track, Color color, Stroke stroke) {
            this.track = track;
            this.color = color;
            this.stroke = stroke;
        }

        @Override
        public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
            g = (Graphics2D) g.create();
            Rectangle rect = map.getViewportBounds();
            g.translate(-rect.x, -rect.y);
            g.setColor(color);
            g.setStroke(stroke);
            drawTrack(g, map);
            g.dispose();
        }

        // Draws the line between waypoints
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


    public static void drawPath(double lat1, double lon1, double lat2, double lon2, boolean isFirstIndex,
                                boolean isLastIndex, boolean isBusStop1, boolean isBusStop2, int color, boolean dashed) {

        GeoPosition waypoint1 = new GeoPosition(lat1, lon1);
        GeoPosition waypoint2 = new GeoPosition(lat2, lon2);

        if (isFirstIndex) {
            if (isBusStop1) {
                waypoints.add(new LabeledWaypoint(waypoint1, "B", Color.BLUE)); // Bus stop
            } else {
                waypoints.add(new LabeledDefaultWaypoint(waypoint1, "S")); // Start point with label "S"
            }
        }

        if (isLastIndex) {
            if (isBusStop2) {
                waypoints.add(new LabeledWaypoint(waypoint2, "B", Color.BLUE)); // Bus stop
            } else {
                waypoints.add(new LabeledDefaultWaypoint(waypoint2, "E")); // End point with label "E"
            }
        }

        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(waypoints);
        WaypointRenderer<Waypoint> defaultRenderer = new DefaultWaypointRenderer();
        waypointPainter.setRenderer(new LabeledWaypointRenderer(defaultRenderer));

        // Create a new list of waypoints for this segment
        List<GeoPosition> newWaypoints = Arrays.asList(waypoint1, waypoint2);

        // stroke for solid or dashed lines
        Stroke stroke;
        if (dashed) {
            float[] dashPattern = {10, 13}; // 10 pixels on, 13 pixels off
            stroke = new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, dashPattern, 0);
        } else {
            stroke = new BasicStroke(2); // Solid line
        }
        final Color Dark_green = new Color(21,150,32);

        // Create a new RoadPainter for this segment
        RoadPainter roadPainter;
        if (color == 0) {
            roadPainter = new RoadPainter(newWaypoints, Dark_green, stroke);
        } else if (color == 1) {
            roadPainter = new RoadPainter(newWaypoints, Color.BLUE, stroke);
        } else if (color == 2) {
            roadPainter = new RoadPainter(newWaypoints, Color.RED, stroke);
        } else if (color == 3){
            roadPainter = new RoadPainter(newWaypoints, Color.MAGENTA, stroke);
        }
        else {
            // Default color in case of an unexpected value
            roadPainter = new RoadPainter(newWaypoints, Color.BLACK, stroke);
        }

        // Add the new RoadPainter to the list
        roadPainters.add(roadPainter);

        // Create a CompoundPainter with all RoadPainters
        List<Painter<JXMapViewer>> painters = new ArrayList<>(roadPainters);
        painters.add(waypointPainter);
        CompoundPainter<JXMapViewer> compoundPainter = new CompoundPainter<>(painters);
        mapViewer.setOverlayPainter(compoundPainter);

        // Center the map to be in between the two points
        double middleLat = (lat1 + lat2) / 2;
        double middleLong = (lon1 + lon2) / 2;
        GeoPosition middlepoint = new GeoPosition(middleLat, middleLong);
        mapViewer.setAddressLocation(middlepoint);
    }

    // Overloaded method for float parameters
    public static void drawPath(float lat1, float lon1, float lat2, float lon2, boolean isFirstIndex,
                                boolean isLastIndex, boolean isBusStop1, boolean isBusStop2, int color, boolean isStroked) {
        drawPath((double) lat1, (double) lon1, (double) lat2, (double) lon2, isFirstIndex, isLastIndex, isBusStop1, isBusStop2, color, isStroked);
    }

    // Draws path between two points
    public static void drawStraightPath() {
        MapViewer.drawPath(DistanceCalculator.getlat1(),
                DistanceCalculator.getlon1(),
                DistanceCalculator.getlat2(),
                DistanceCalculator.getlon2(), true, true, false, false, 1, false); // not a walking path
    }

    // Draws path between multiple points
    public static void drawExactPath(double[] coordinates0, double[] coordinates1, int color) {
        ExactPathCalculator exactPath = new ExactPathCalculator();
        Pair<ArrayList<Pair<Double, Double>>, Double> res = exactPath.getPath(
                new Pair<>(coordinates0[0], coordinates0[1]),
                new Pair<>(coordinates1[0], coordinates1[1]));

        exactPathDistance = res.second;

        for (int i = 0; i < res.first.size() - 1; i++) {
            boolean isFirstIndex = i == 0;
            boolean isLastIndex = i == res.first.size() - 2;

            MapViewer.drawPath(
                    res.first.get(i).first,
                    res.first.get(i).second,
                    res.first.get(i + 1).first,
                    res.first.get(i + 1).second, isFirstIndex, isLastIndex, false, false, color, false);
        }
    }

    public static void clearWaypoints() {
        waypoints = new HashSet<>();
        roadPainters = new ArrayList<>();
    }
}
