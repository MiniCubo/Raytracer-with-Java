package edu.up.isgc.raytracer.Objects.Light;

import edu.up.isgc.raytracer.Objects.Vector3;
import java.awt.Color;
import java.util.Random;

/**
 * Represents a spot light source that emits light in a cone-shaped area from a given direction and position.
 * It supports soft edges using a circular radius to jitter the origin within a defined area.
 */
public class SpotLight extends Light implements IDirection {
    private static final double EPSILON = 1e-6;
    private double rotationX, rotationY;
    private double radius, angle;
    private Vector3 direction;
    private Vector3 up, right;
    private Random rand;

    /**
     * Constructs a SpotLight with the given position, color, intensity, orientation, cone angle, and radius.
     *
     * @param position     The origin position of the spot light.
     * @param color        The color of the light.
     * @param intensity    The brightness of the light.
     * @param rotationXdegrees    The X-axis rotation angle in degrees.
     * @param rotationYdegrees    The Y-axis rotation angle in degrees.
     * @param angledegrees        The angle (in degrees) of the light cone.
     * @param radius       The soft radius used for random sampling within the beam.
     */
    public SpotLight(Vector3 position, Color color, double intensity, double rotationXdegrees, double rotationYdegrees, double angledegrees, double radius) {
        super(position, color, intensity);
        this.rotationX = Math.toRadians(rotationXdegrees);
        this.rotationY = Math.toRadians(rotationYdegrees);
        this.angle = Math.toRadians(angledegrees);
        setRadius(radius);
        this.rand = new Random();
        defineLight();
    }

    /**
     * Defines the forward (direction), up, and right vectors based on the current rotation.
     * This helps in constructing the cone and jittering within the spot radius.
     */
    @Override
    public void defineLight() {
        // Calculate direction vector from rotation angles
        this.direction = new Vector3(
            Math.sin(rotationY) * Math.cos(rotationX),
            -Math.sin(rotationX), // Fixed sign for proper Y rotation
            Math.cos(rotationY) * Math.cos(rotationX)
        ).normalize();

        // Create orthonormal basis
        Vector3 globalUp = new Vector3(0, 1, 0);
        
        // Handle case where direction is parallel to global up
        if (Math.abs(Vector3.dotProduct(direction, globalUp)) > 0.99) {
            globalUp = new Vector3(1, 0, 0); // Use right vector instead
        }
        
        this.right = Vector3.crossProduct(direction, globalUp).normalize();
        this.up = Vector3.crossProduct(right, direction).normalize();
    }

    /**
     * Returns the direction of light from the spotlight to the point.
     * If the point is outside the cone of the spotlight, returns null.
     * If the radius is greater than 0, applies jitter to simulate area light behavior.
     *
     * @param point The point in the scene where the ray intersects.
     * @return A vector representing the direction from the light to the point, or null if outside the cone.
     */
    @Override
    public Vector3 getLightDirection(Vector3 point) {
        Vector3 lightPos = getCentre();
        
        // Apply jitter to light position if radius > 0
        if (radius > EPSILON) {
            double r = radius * Math.sqrt(rand.nextDouble()); // Use sqrt for uniform distribution
            double theta = 2 * Math.PI * rand.nextDouble();
            Vector3 offset = Vector3.sumVector(
                Vector3.scalarMultiplication(right, r * Math.cos(theta)),
                Vector3.scalarMultiplication(up, r * Math.sin(theta))
            );
            lightPos = Vector3.sumVector(lightPos, offset);
        }
        
        // Calculate direction from light to point
        Vector3 lightToPoint = Vector3.substractVector(point, lightPos).normalize();
        
        // Check if point is within the spotlight cone
        double cosAngle = Vector3.dotProduct(lightToPoint, direction);
        if (cosAngle < Math.cos(angle)) {
            return null; // Point is outside the cone
        }

        // Return direction from point to light (for lighting calculations)
        return Vector3.substractVector(lightPos, point);
    }

    /**
     * Returns the distance from the spotlight to a collision point.
     *
     * @param collision The point in the scene where the ray intersects.
     * @return The distance to the light, or infinity if outside the cone.
     */
    @Override
    public double getDistance(Vector3 collision) {
        Vector3 lightDirection = getLightDirection(collision);
        return lightDirection != null ? lightDirection.magnitude() : Double.POSITIVE_INFINITY;
    }

    // Getters and setters
    public double getAngle() {
        return angle;
    }

    /**
     * Sets the spotlight's cone angle, clamped between 0 and π/2 radians.
     *
     * @param angle The spotlight cone angle in radians.
     */
    public void setAngle(double angle) {
        this.angle = Math.max(0, Math.min(Math.PI/2, angle));
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = Math.max(0, radius);
    }

    public Vector3 getDirection() {
        return direction;
    }

    public double getRotationX() {
        return rotationX;
    }

    public void setRotationX(double rotationX) {
        this.rotationX = rotationX;
        defineLight(); // Update direction vectors
    }

    public double getRotationY() {
        return rotationY;
    }

    public void setRotationY(double rotationY) {
        this.rotationY = rotationY;
        defineLight(); // Update direction vectors
    }

    public void setDirection(Vector3 direction) {
        this.direction = direction.normalize();
        // Update basis vectors when direction changes
        Vector3 globalUp = new Vector3(0, 1, 0);
        if (Math.abs(Vector3.dotProduct(this.direction, globalUp)) > 0.99) {
            globalUp = new Vector3(1, 0, 0);
        }
        this.right = Vector3.crossProduct(this.direction, globalUp).normalize();
        this.up = Vector3.crossProduct(right, this.direction).normalize();
    }

    public Vector3 getUp() {
        return up;
    }

    public void setUp(Vector3 up) {
        this.up = up;
    }

    public Vector3 getRight() {
        return right;
    }

    public void setRight(Vector3 right) {
        this.right = right;
    }

    public Random getRand() {
        return rand;
    }

    public void setRand(Random rand) {
        this.rand = rand;
    }
}