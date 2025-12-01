package edu.up.isgc.raytracer.Physics.Intersections;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Physics.Ray;

import java.awt.Color;


/**
 * Represents the result of a ray-object intersection in the ray tracing pipeline.
 * Stores the intersection point, surface normal, distance, material and other relevant data.
 */
public class Intersection {
    private Ray ray;
    private Vector3 collisionVector;
    private Vector3 normalVector;
    private double distance;
    private Color color;
    private boolean isInnerFace;
    private Material material;

    /**
     * Constructs an Intersection with all relevant data.
     *
     * @param ray The ray that caused the intersection
     * @param collision The point where the intersection occurred
     * @param normal The surface normal at the point of intersection
     * @param distance The distance from the ray's origin to the intersection point
     * @param color The color of the intersected object at that point
     * @param isInnerFace Indicates if the intersection occurred from inside the object
     * @param material The material properties of the intersected object
     */
    public Intersection(Ray ray,Vector3 collision, Vector3 normal, double distance, Color color, boolean isInnerFace,Material material){
        setRay(ray);
        setCollisionVector(collision);
        setNormalVector(normal);
        setDistance(distance);
        setColor(color);
        setInnerFace(isInnerFace);
        setMaterial(material);
    }
    
    public Vector3 getCollisionVector() {
        return collisionVector;
    }

    public void setCollisionVector(Vector3 collisionVector) {
        this.collisionVector = collisionVector;
    }

    public Vector3 getNormalVector() {
        return normalVector;
    }

    public void setNormalVector(Vector3 normalVector) {
        this.normalVector = normalVector;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public boolean isInnerFace() {
        return isInnerFace;
    }

    public void setInnerFace(boolean isInnerFace) {
        this.isInnerFace = isInnerFace;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public Ray getRay() {
        return ray;
    }

    public void setRay(Ray ray) {
        this.ray = ray;
    }
}
