public class CollisionHelper {
    public static boolean rectRect(float ax, float ay, float aw, float ah, float bx, float by, float bw, float bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    public static boolean rectRect(Bounds a, Bounds b) {
        if (a == null || b == null) {
            return false;
        }
        return rectRect(a.x, a.y, a.w, a.h, b.x, b.y, b.w, b.h);
    }

    public static boolean rectCircle(float rx, float ry, float rw, float rh, float cx, float cy, float radius) {
        float closestX = Math.max(rx, Math.min(cx, rx + rw));
        float closestY = Math.max(ry, Math.min(cy, ry + rh));
        float dx = cx - closestX;
        float dy = cy - closestY;
        return (dx * dx + dy * dy) <= radius * radius;
    }

    public static boolean rectCircle(Bounds rect, float cx, float cy, float radius) {
        if (rect == null) {
            return false;
        }
        return rectCircle(rect.x, rect.y, rect.w, rect.h, cx, cy, radius);
    }

    public static boolean rectPolygon(float rx, float ry, float rw, float rh, float[] polygonX, float[] polygonY) {
        if (polygonX == null || polygonY == null || polygonX.length != polygonY.length || polygonX.length < 3) {
            return false;
        }

        if (rectRect(rx, ry, rw, rh, getMinX(polygonX), getMinY(polygonY), getMaxX(polygonX) - getMinX(polygonX), getMaxY(polygonY) - getMinY(polygonY))) {
            if (pointInRect(polygonX[0], polygonY[0], rx, ry, rw, rh)) {
                return true;
            }
            for (int i = 0; i < polygonX.length; i++) {
                int next = (i + 1) % polygonX.length;
                if (lineRect(polygonX[i], polygonY[i], polygonX[next], polygonY[next], rx, ry, rw, rh)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean rectPolygon(Bounds rect, float[] polygonX, float[] polygonY) {
        if (rect == null) {
            return false;
        }
        return rectPolygon(rect.x, rect.y, rect.w, rect.h, polygonX, polygonY);
    }

    public static boolean rectLine(float rx, float ry, float rw, float rh, float x1, float y1, float x2, float y2) {
        return lineRect(x1, y1, x2, y2, rx, ry, rw, rh);
    }

    public static boolean rectLine(Bounds rect, float x1, float y1, float x2, float y2) {
        if (rect == null) {
            return false;
        }
        return rectLine(rect.x, rect.y, rect.w, rect.h, x1, y1, x2, y2);
    }

    public static boolean circleCircle(float x1, float y1, float r1, float x2, float y2, float r2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float distance = dx * dx + dy * dy;
        float radiusSum = r1 + r2;
        return distance <= radiusSum * radiusSum;
    }

    public static boolean circlePolygon(float cx, float cy, float radius, float[] polygonX, float[] polygonY) {
        if (polygonX == null || polygonY == null || polygonX.length != polygonY.length || polygonX.length < 3) {
            return false;
        }

        if (pointInPolygon(cx, cy, polygonX, polygonY)) {
            return true;
        }

        for (int i = 0; i < polygonX.length; i++) {
            int next = (i + 1) % polygonX.length;
            if (circleLine(cx, cy, radius, polygonX[i], polygonY[i], polygonX[next], polygonY[next])) {
                return true;
            }
        }

        return false;
    }

    public static boolean circleLine(float cx, float cy, float radius, float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float lengthSquared = dx * dx + dy * dy;

        if (lengthSquared == 0) {
            return distanceSquared(cx, cy, x1, y1) <= radius * radius;
        }

        float t = ((cx - x1) * dx + (cy - y1) * dy) / lengthSquared;
        t = Math.max(0, Math.min(1, t));
        float closestX = x1 + t * dx;
        float closestY = y1 + t * dy;
        return distanceSquared(cx, cy, closestX, closestY) <= radius * radius;
    }

    public static boolean polygonPolygon(float[] aX, float[] aY, float[] bX, float[] bY) {
        if (aX == null || aY == null || bX == null || bY == null || aX.length != aY.length || bX.length != bY.length || aX.length < 3 || bX.length < 3) {
            return false;
        }

        for (int i = 0; i < aX.length; i++) {
            int nextA = (i + 1) % aX.length;
            for (int j = 0; j < bX.length; j++) {
                int nextB = (j + 1) % bX.length;
                if (lineLine(aX[i], aY[i], aX[nextA], aY[nextA], bX[j], bY[j], bX[nextB], bY[nextB])) {
                    return true;
                }
            }
        }

        return pointInPolygon(aX[0], aY[0], bX, bY) || pointInPolygon(bX[0], bY[0], aX, aY);
    }

    public static boolean polygonLine(float[] polygonX, float[] polygonY, float x1, float y1, float x2, float y2) {
        if (polygonX == null || polygonY == null || polygonX.length != polygonY.length || polygonX.length < 3) {
            return false;
        }

        for (int i = 0; i < polygonX.length; i++) {
            int next = (i + 1) % polygonX.length;
            if (lineLine(polygonX[i], polygonY[i], polygonX[next], polygonY[next], x1, y1, x2, y2)) {
                return true;
            }
        }

        return pointInPolygon(x1, y1, polygonX, polygonY) || pointInPolygon(x2, y2, polygonX, polygonY);
    }

    public static boolean lineLine(float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4) {
        float d1 = direction(x3, y3, x4, y4, x1, y1);
        float d2 = direction(x3, y3, x4, y4, x2, y2);
        float d3 = direction(x1, y1, x2, y2, x3, y3);
        float d4 = direction(x1, y1, x2, y2, x4, y4);

        boolean hasIntersection = ((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0));
        if (d1 == 0 && onSegment(x3, y3, x4, y4, x1, y1)) return true;
        if (d2 == 0 && onSegment(x3, y3, x4, y4, x2, y2)) return true;
        if (d3 == 0 && onSegment(x1, y1, x2, y2, x3, y3)) return true;
        if (d4 == 0 && onSegment(x1, y1, x2, y2, x4, y4)) return true;
        return hasIntersection;
    }

    public static boolean lineRect(float x1, float y1, float x2, float y2, float rx, float ry, float rw, float rh) {
        return lineLine(x1, y1, x2, y2, rx, ry, rx + rw, ry)
                || lineLine(x1, y1, x2, y2, rx + rw, ry, rx + rw, ry + rh)
                || lineLine(x1, y1, x2, y2, rx + rw, ry + rh, rx, ry + rh)
                || lineLine(x1, y1, x2, y2, rx, ry + rh, rx, ry)
                || pointInRect(x1, y1, rx, ry, rw, rh)
                || pointInRect(x2, y2, rx, ry, rw, rh);
    }

    private static boolean pointInRect(float px, float py, float rx, float ry, float rw, float rh) {
        return px >= rx && px <= rx + rw && py >= ry && py <= ry + rh;
    }

    private static boolean pointInPolygon(float px, float py, float[] polygonX, float[] polygonY) {
        boolean inside = false;
        for (int i = 0, j = polygonX.length - 1; i < polygonX.length; j = i++) {
            boolean intersects = ((polygonY[i] > py) != (polygonY[j] > py))
                    && (px < (polygonX[j] - polygonX[i]) * (py - polygonY[i]) / (polygonY[j] - polygonY[i]) + polygonX[i]);
            if (intersects) {
                inside = !inside;
            }
        }
        return inside;
    }

    private static float direction(float x1, float y1, float x2, float y2, float px, float py) {
        return (x2 - x1) * (py - y1) - (y2 - y1) * (px - x1);
    }

    private static boolean onSegment(float x1, float y1, float x2, float y2, float px, float py) {
        return Math.min(x1, x2) <= px && px <= Math.max(x1, x2)
                && Math.min(y1, y2) <= py && py <= Math.max(y1, y2);
    }

    private static float distanceSquared(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        return dx * dx + dy * dy;
    }

    private static float getMinX(float[] values) {
        float min = values[0];
        for (float value : values) {
            min = Math.min(min, value);
        }
        return min;
    }

    private static float getMinY(float[] values) {
        float min = values[0];
        for (float value : values) {
            min = Math.min(min, value);
        }
        return min;
    }

    private static float getMaxX(float[] values) {
        float max = values[0];
        for (float value : values) {
            max = Math.max(max, value);
        }
        return max;
    }

    private static float getMaxY(float[] values) {
        float max = values[0];
        for (float value : values) {
            max = Math.max(max, value);
        }
        return max;
    }
}
