package edu.up.isgc.raytracer.Objects.Light;

import edu.up.isgc.raytracer.Objects.Vector3;

import java.awt.Color;

/**
 * Represents a point light source that emits light in all directions from a specific location.
 * The intensity decreases with distance and is affected by occlusion and shading.
 */
public class PointLight extends Light {

    /**
     * Constructs a PointLight with a specified position, color, and intensity.
     *
     * @param centre         The position of the light in 3D space.
     * @param colorLight     The color of the light.
     * @param lightIntensity The intensity (brightness) of the light.
     */
    public PointLight(Vector3 centre, Color colorLight, double lightIntensity) {
        super(centre, colorLight, lightIntensity);
    }

    /**
     * Calculates the direction from the light to the collision point.
     *
     * @param collision The point in space where the ray intersects an object.
     * @return A vector pointing from the light's position to the collision point.
     */
    @Override
    public Vector3 getLightDirection(Vector3 collision) {
        return Vector3.substractVector(collision, getCentre());
    }

    /**
     * Calculates the distance from the light to the collision point.
     *
     * @param collision The point in space where the ray intersects an object.
     * @return The scalar distance from the light to the collision point.
     */
    @Override
    public double getDistance(Vector3 collision) {
        return getLightDirection(collision).magnitude();
    }
}
