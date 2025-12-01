package edu.up.isgc.raytracer.Physics.Intersections;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Physics.Ray;

/**
 * Represents an axis-aligned bounding box (AABB) used for spatial partitioning
 * and intersection optimizations in ray tracing.
 */
public class BoundingBox {
    private Vector3 min, max;

    /**
     * Constructs a bounding box given its minimum and maximum corner points.
     *
     * @param min The minimum corner of the bounding box
     * @param max The maximum corner of the bounding box
     */
    public BoundingBox(Vector3 min, Vector3 max) {
        setMax(max);
        setMin(min);
    }

    /**
     * Checks if a ray intersects the bounding box using the slab method.
     *
     * @param ray The ray to check against the box
     * @param box The bounding box
     * @return True if the ray intersects the box; false otherwise
     */
    public static boolean checkBoundingBox(Ray ray, BoundingBox box) {
        double tmin = Double.NEGATIVE_INFINITY;
        double tmax = Double.POSITIVE_INFINITY;

        Vector3 min = box.getMin();
        Vector3 max = box.getMax();

        for (int i = 0; i < 3; i++) {
            double invD = 1.0 / ray.getDirection().get(i);
            double t0 = (min.get(i) - ray.getOrigin().get(i)) * invD;
            double t1 = (max.get(i) + 1e-3 - ray.getOrigin().get(i)) * invD; // Epsilon to handle floating point errors

            if (invD < 0.0) {
                // Swap t0 and t1 if direction is negative
                double temp = t0;
                t0 = t1;
                t1 = temp;
            }

            tmin = Math.max(t0, tmin);
            tmax = Math.min(t1, tmax);

            if (tmax <= tmin) {
                return false;
            }
        }

        return true;
    }

    public static double rayBoundingBoxDist(Ray ray, BoundingBox box){
        Vector3 min = box.getMin();
        Vector3 max = box.getMax();
        Vector3 rayOrigin = ray.getOrigin();
        Vector3 inv = Vector3.invVector(ray.getDirection());

        Vector3 tMin = Vector3.multiply(Vector3.substractVector(min, rayOrigin), inv);
        Vector3 tMax = Vector3.multiply(Vector3.substractVector(max, rayOrigin), inv);
        Vector3 t0 = Vector3.minVector(tMax, tMin);
        Vector3 t1 = Vector3.maxVector(tMax, tMin);
        double dstFar = Math.min(Math.min(t1.getX(), t1.getY()), t1.getZ());
        double dstNear = Math.max(Math.max(t0.getX(), t0.getY()), t0.getZ());
        boolean didHit = dstFar >= dstNear && dstFar > 0;
        return didHit ? dstNear : Double.POSITIVE_INFINITY;
    }

     public double getSurfaceArea() {
        Vector3 size = Vector3.substractVector(max, min);
        return 2 * (size.x * size.y + size.x * size.z + size.y * size.z);
    }
    
    public void expand(BoundingBox other) {
        this.min = Vector3.minVector(this.min, other.min);
        this.max = Vector3.maxVector(this.max, other.max);
    }

    /**
     * Checks if the box could possibly contain an intersection
     * that is closer than a given distance.
     *
     * @param ray The ray being traced
     * @param currentDistance The closest known intersection distance
     * @return True if the box might contain a closer intersection
     */
    public boolean couldContainCloserIntersection(Ray ray, double currentDistance) {
        Vector3 origin = ray.getOrigin();
        Vector3 closestPoint = getClosestPoint(origin);
        double distanceToBox = Vector3.substractVector(closestPoint, origin).magnitude();
        return distanceToBox < currentDistance;
    }

    /**
     * Returns the closest point on the bounding box to a given point.
     *
     * @param point The reference point
     * @return The closest point within or on the box to the given point
     */
    private Vector3 getClosestPoint(Vector3 point) {
        return new Vector3(
            Math.max(getMin().getX(), Math.min(point.getX(), getMax().getX())),
            Math.max(getMin().getY(), Math.min(point.getY(), getMax().getY())),
            Math.max(getMin().getZ(), Math.min(point.getZ(), getMax().getZ()))
        );
    }

    public Vector3 getMin() {
        return min;
    }

    public void setMin(Vector3 min) {
        this.min = min;
    }

    public Vector3 getMax() {
        return max;
    }

    public void setMax(Vector3 max) {
        this.max = max;
    }

    /**
     * Returns the center point of the bounding box.
     *
     * @return A vector representing the center of the box
     */
    public Vector3 getCenter() {
        return Vector3.scalarMultiplication(Vector3.sumVector(min, max), 0.5);
    }
}
