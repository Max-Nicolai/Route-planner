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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MapViewer {

    static JXMapViewer mapViewer = new JXMapViewer();
    static JPanel mapPanel = new JPanel();
    static Set<Waypoint> waypoints = new HashSet<>();
    static List<GeoPosition> roadTrack;

    static double exactPathDistance;

    public static void main(String[] args) {
        initializeMap();
    }

    public static JPanel initializeMap() {
        roadTrack = new ArrayList<>();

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

    // public static class RoadPainter implements Painter<JXMapViewer> {
    //     private List<GeoPosition> track;

    //     public RoadPainter(List<GeoPosition> track) {
    //         this.track = track;
    //     }

    //     @Override
    //     public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
    //         g = (Graphics2D) g.create();
    //         Rectangle rect = map.getViewportBounds();
    //         g.translate(-rect.x, -rect.y);
    //         g.setColor(Color.RED);
    //         g.setStroke(new BasicStroke(2));
    //         drawTrack(g, map);
    //         g.dispose();
    //     }

    //     // draws the line between two
    //     private void drawTrack(Graphics2D g, JXMapViewer map) {
    //         int lastX = 0;
    //         int lastY = 0;
    //         boolean first = true;
    //         for (GeoPosition gp : track) {
    //             Point2D pt = map.getTileFactory().geoToPixel(gp, map.getZoom());
    //             if (!first) {
    //                 g.drawLine(lastX, lastY, (int) pt.getX(), (int) pt.getY());
    //             } else {
    //                 first = false;
    //             }
    //             lastX = (int) pt.getX();
    //             lastY = (int) pt.getY();
    //         }
    //     }
    // }

    public static class RoadPainter implements Painter<JXMapViewer> {
        private List<GeoPosition> track;
        private Color color;
    
        public RoadPainter(List<GeoPosition> track, Color color) {
            this.track = track;
            this.color = color;
        }
    
        @Override
        public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
            g = (Graphics2D) g.create();
            Rectangle rect = map.getViewportBounds();
            g.translate(-rect.x, -rect.y);
            g.setColor(color);
            g.setStroke(new BasicStroke(2));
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
                                boolean isLastIndex, boolean isWalkingPath) {

        GeoPosition waypoint1 = new GeoPosition(lat1, lon1);
        GeoPosition waypoint2 = new GeoPosition(lat2, lon2);
        if (isFirstIndex) {
            waypoints.add(new DefaultWaypoint(waypoint1));
        }
        if (isLastIndex) {
            waypoints.add(new DefaultWaypoint(waypoint2));
        }

        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(waypoints);

        // draw the line between waypoints
        List<GeoPosition> newWaypoints = Arrays.asList(waypoint1, waypoint2);
        if (roadTrack == null) roadTrack = new ArrayList<>();
        roadTrack.addAll(newWaypoints);

        RoadPainter roadPainter = new RoadPainter(roadTrack, Color.RED);
        if(isWalkingPath){
            roadPainter = new RoadPainter(roadTrack, Color.BLUE);
        } 

        CompoundPainter<JXMapViewer> painter = new CompoundPainter<>(waypointPainter, roadPainter);
        mapViewer.setOverlayPainter(painter);

        // Center the map to be in between the two points
        double middleLat = (lat1 + lat2) / 2;
        double middleLong = (lon1 + lon2) / 2;
        GeoPosition middlepoint = new GeoPosition(middleLat, middleLong);
        mapViewer.setAddressLocation(middlepoint);
    }



    public static void drawPath(float lat1, float lon1, float lat2, float lon2, boolean isFirstIndex,
            boolean isLastIndex, boolean isWalkingPath) {

        GeoPosition waypoint1 = new GeoPosition(lat1, lon1);
        GeoPosition waypoint2 = new GeoPosition(lat2, lon2);
        if (isFirstIndex) {
            waypoints.add(new DefaultWaypoint(waypoint1));
        }
        if (isLastIndex) {
            waypoints.add(new DefaultWaypoint(waypoint2));
        }

        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(waypoints);

        // draw the line between waypoints
        List<GeoPosition> newWaypoints = Arrays.asList(waypoint1, waypoint2);
        if (roadTrack == null) roadTrack = new ArrayList<>();
        roadTrack.addAll(newWaypoints);
        
        RoadPainter roadPainter = new RoadPainter(roadTrack, Color.RED);

        if(isWalkingPath){
            roadPainter = new RoadPainter(roadTrack, Color.BLUE);
        } 

        // RoadPainter roadPainter = new RoadPainter(roadTrack, Color.BLUE);
        // CompoundPainter<JXMapViewer> painter = new CompoundPainter<>(waypointPainter, roadPainter);
        // mapViewer.setOverlayPainter(painter);

        // Center the map to be in between the two points
        double middleLat = (lat1 + lat2) / 2;
        double middleLong = (lon1 + lon2) / 2;
        GeoPosition middlepoint = new GeoPosition(middleLat, middleLong);
        mapViewer.setAddressLocation(middlepoint);
    }

    // draws path between two points
    public static void drawStraightPath() {
        // DistanceCalculator dc = new DistanceCalculator();

        MapViewer.drawPath(DistanceCalculator.getlat1(),
                DistanceCalculator.getlon1(),
                DistanceCalculator.getlat2(),
                DistanceCalculator.getlon2(), true, true, false); // not a walking path
    }


    // draws path between multiple points
    public static void drawExactPath(double[] coordinates0, double[] coordinates1, boolean isWalkingPath) {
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
                    res.first.get(i + 1).second, isFirstIndex, isLastIndex, false);
        }
    }

    public static void clearWaypoints() {
        waypoints = new HashSet<>();
    }

}
