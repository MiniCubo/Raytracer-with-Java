package edu.up.isgc.raytracer.Objects.Light;

import edu.up.isgc.raytracer.Objects.Vector3;

import java.awt.Color;

/**
 * Represents an ambient light source in the ray tracer.
 * Ambient light is uniform and directionless, contributing a constant illumination to all surfaces.
 * This class inherits from the Light base class.
 */
public class AmbientLight extends Light{
    /**
     * Constructs an AmbientLight object with the given color, and intensity.
     *
     * @param colorLight     The color of the ambient light.
     * @param lightIntensity The intensity or strength of the ambient light.
     */
    public AmbientLight(Color colorLight, double lightIntensity){
        super(null, colorLight, lightIntensity);
    }

     /**
     * Returns the direction from the light to a given point.
     * For ambient light, this is arbitrary but implemented here to conform to the Light abstract class.
     *
     * @param other The point to which the direction is calculated.
     * @return      A vector pointing from the light's center to the given point.
     */
    @Override
    public Vector3 getLightDirection(Vector3 other){
        return Vector3.substractVector(other, getCentre());
    }

    /**
     * Returns the distance from the light to the collision point.
     * Since ambient light affects all objects equally regardless of distance, this always returns 1.
     *
     * @param collision The collision point (ignored).
     * @return          Constant value 1.
     */

    @Override
    public double getDistance(Vector3 collision){
        return 1;
    }
}
