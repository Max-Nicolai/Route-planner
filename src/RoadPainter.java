import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.List;

public class RoadPainter implements Painter<JXMapViewer> {
    private final List<GeoPosition> track;
    private final boolean isWalkingPath;

    public RoadPainter(List<GeoPosition> track, boolean isWalkingPath) {
        this.track = track;
        this.isWalkingPath = isWalkingPath;
    }

    @Override
    public void paint(Graphics2D g, JXMapViewer map, int width, int height) {
        g = (Graphics2D) g.create();
        Path2D path = new Path2D.Double();
        boolean first = true;

        for (GeoPosition gp : track) {
            Point2D pt = map.getTileFactory().geoToPixel(gp, map.getZoom());
            if (first) {
                path.moveTo(pt.getX(), pt.getY());
                first = false;
            } else {
                path.lineTo(pt.getX(), pt.getY());
            }
        }

        if (isWalkingPath) {
            float[] dash = { 10.0f };
            g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10.0f, dash, 0.0f));
            g.setColor(Color.GRAY);
        } else {
            g.setStroke(new BasicStroke(2.0f));
            g.setColor(Color.BLUE);
        }

        g.draw(path);
        g.dispose();
    }
}

