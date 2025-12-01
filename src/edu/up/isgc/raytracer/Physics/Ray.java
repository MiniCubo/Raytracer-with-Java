package edu.up.isgc.raytracer.Physics;

import java.util.Random;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;

/**
 * Represents a ray in 3D space, defined by an origin and a direction.
 * Rays are used to test for intersections with objects in ray tracing.
 */
public class Ray {
    private Vector3 direction;
    private Vector3 origin;

    /**
     * Constructs a ray from an origin point toward a direction vector.
     *
     * @param origin The starting point of the ray
     * @param destinationVector3 The direction in which the ray travels
     */
    public Ray(Vector3 origin, Vector3 destinationVector3) {
        setDirection(destinationVector3);
        setOrigin(origin);
    }

    /**
 * Generates a cosine-weighted random diffuse ray from a given intersection point.
 * This properly implements Lambert's cosine law for physically accurate global illumination.
 *
 * @param intersection The intersection from which to generate the ray
 * @param rand A random number generator
 * @return A cosine-weighted random ray in the hemisphere aligned with the surface normal
 */
public static Ray randomRay(Intersection intersection, Random rand) {
    // Generate cosine-weighted hemisphere sample
    double r1 = rand.nextDouble();
    double r2 = rand.nextDouble();
    
    // Convert to spherical coordinates with cosine weighting
    double cosTheta = Math.sqrt(r1);
    double sinTheta = Math.sqrt(1.0 - r1);
    double phi = 2.0 * Math.PI * r2;
    
    // Convert to Cartesian coordinates in local hemisphere space
    Vector3 localDirection = new Vector3(
        Math.cos(phi) * sinTheta,
        Math.sin(phi) * sinTheta,
        cosTheta
    );
    
    // Transform from local hemisphere space to world space
    Vector3 worldDirection = transformToWorldSpace(localDirection, intersection.getNormalVector());
    
    return new Ray(intersection.getCollisionVector(), worldDirection);
}

    /**
     * Transforms a vector from local hemisphere space (where +Z is up) to world space
     * aligned with the given normal vector.
     */
    private static Vector3 transformToWorldSpace(Vector3 localVector, Vector3 normal) {
        // Create an orthonormal basis with the normal as the Z-axis
        Vector3 up = normal;
        
        // Find a vector that's not parallel to the normal
        Vector3 temp = (Math.abs(up.getX()) > 0.9) ? 
            new Vector3(0, 1, 0) : new Vector3(1, 0, 0);
        
        // Create orthonormal basis
        Vector3 right = Vector3.crossProduct(up, temp).normalize();
        Vector3 forward = Vector3.crossProduct(right, up);
        
        // Transform local vector to world space
        return new Vector3(
            localVector.getX() * right.getX() + localVector.getY() * forward.getX() + localVector.getZ() * up.getX(),
            localVector.getX() * right.getY() + localVector.getY() * forward.getY() + localVector.getZ() * up.getY(),
            localVector.getX() * right.getZ() + localVector.getY() * forward.getZ() + localVector.getZ() * up.getZ()
        );
    }

    public Vector3 getDirection() {
        return direction.normalize();
    }

    private void setDirection(Vector3 direction) {
        this.direction = direction;
    }

    public Vector3 getOrigin() {
        return origin;
    }

    private void setOrigin(Vector3 origin) {
        this.origin = origin;
    }
}
