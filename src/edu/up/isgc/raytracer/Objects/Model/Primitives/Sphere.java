package edu.up.isgc.raytracer.Objects.Model.Primitives;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Model.Object3D;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Physics.Intersections.BoundingBox;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;
import edu.up.isgc.raytracer.Objects.Model.Material.Texture;

/**
 * Represents a 3D sphere primitive in the ray tracing system.
 * Extends Object3D and implements all necessary methods for sphere-ray intersection,
 * bounding box calculation, and texture mapping.
 */
public class Sphere extends Object3D{
    private double radius;

    /**
     * Constructs a new Sphere with specified parameters.
     * 
     * @param radius The radius of the sphere (must be positive)
     * @param centre The center position of the sphere in 3D space
     * @param color The base color of the sphere
     * @param material The material properties of the sphere
     * @param texture The texture to apply to the sphere (can be null)
     */
    public Sphere(double radius, Vector3 centre, Color color, Material material, Texture texture){
        super(centre, color, material, texture);
        setRadius(radius);
        setTexture(texture);
        setBoundingBox();
    }

    /**
     * Calculates the distance from the camera to the sphere's center.
     * 
     * @param camera The camera position
     * @return The Euclidean distance from camera to sphere center
     */
    @Override
    public double getDistance(Camera camera){
        Vector3 cameraOrigin = camera.getOrigin();
        Vector3 vectorDistance = Vector3.substractVector(getCentre(), cameraOrigin);

        return vectorDistance.magnitude();
    }

    /**
     * Calculates and sets the axis-aligned bounding box (AABB) for this sphere.
     * The bounding box is sized to completely contain the sphere.
     */
    @Override
    public void setBoundingBox(){
        // Create vectors representing the radius in all directions
        Vector3 minusVector = new Vector3(-radius, -radius, -radius);
        Vector3 plusVector = new Vector3(radius, radius, radius);

        // Offset from center by radius to get min and max points
        minusVector = Vector3.sumVector(getCentre(), minusVector);
        plusVector = Vector3.sumVector(getCentre(), plusVector);

        setBoundingBox(new BoundingBox(minusVector, plusVector));
    }

    /**
     * Calculates the intersection between a ray and this sphere using geometric solution.
     * Implements texture mapping if a texture is assigned.
     * 
     * @param ray The ray to test for intersection
     * @param epsilon The tolerance value for intersection calculations
     * @return Intersection object if ray hits the sphere, null otherwise
     */
    @Override
    public Intersection getIntersection(Ray ray, double epsilon) {
        Vector3 rayOrigin = ray.getOrigin();
        Vector3 rayDirection = ray.getDirection();
        Vector3 centre = getCentre();
        double radius = getRadius();

        Vector3 distanceFromCamera = Vector3.substractVector(centre, rayOrigin);
        double tCA = Vector3.dotProduct(distanceFromCamera, rayDirection);

        // Early exit if sphere is behind the ray origin
        if (tCA < 0) return null;

        double d = Math.sqrt(Vector3.dotProduct(distanceFromCamera, distanceFromCamera) - Math.pow(tCA, 2));

        // Check if ray misses the sphere
        if(Double.isNaN(d) || d > radius) return null;

        // Calculate intersection distances along the ray
        double tHC = Math.sqrt(Math.pow(radius, 2) - Math.pow(d, 2));
        double t0 = tCA - tHC;  // First intersection
        double t1 = tCA + tHC;  // Second intersection

        double tHit;
        boolean isInnerFace = false;

        // Determine which intersection point to use
        if (t0 > epsilon) {
            tHit = t0;  // Front face intersection
        } else if (t1 > epsilon) {
            tHit = t1;  // Back face intersection
            isInnerFace = true; 
        } else {
            return null;  // Both intersections behind ray origin
        }

        // Calculate collision point and normal
        Vector3 collision = Vector3.sumVector(rayOrigin, Vector3.scalarMultiplication(rayDirection, tHit));
        Vector3 normal = Vector3.scalarMultiplication(Vector3.substractVector(collision, centre), 1/getRadius());
        if (isInnerFace) {
            normal = Vector3.scalarMultiplication(normal, -1);  // Flip normal for inner faces
        }

        // Apply texture mapping if texture exists
        Color color = getColor();
        if(getTexture() != null){
            double x = normal.getX(), y = normal.getY();

            // Convert normal to UV coordinates for spherical mapping
            double u = Math.asin(x) / Math.PI + 0.5;
            double v = Math.asin(y) / Math.PI + 0.5;

            color = getTexture().getUVColor(u, v);
        }

        return new Intersection(ray, collision, normal, tHit, color, isInnerFace, getMaterial());
    }

    @Override
    public List<Object3D> getNode(){
        return Arrays.asList(this);
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

}