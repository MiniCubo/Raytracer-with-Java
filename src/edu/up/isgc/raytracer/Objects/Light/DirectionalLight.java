package edu.up.isgc.raytracer.Objects.Light;

import java.awt.Color;

import edu.up.isgc.raytracer.Objects.Vector3;

/**
 * Represents a directional light source in the ray tracer.
 * Directional lights simulate light coming from a distant source (like the sun),
 * where all rays are parallel and originate from a specific direction.
 */
public class DirectionalLight extends Light implements IDirection{
    private double rotationx, rotationy;
    private Vector3 directionLight;

    /**
     * Constructs a DirectionalLight with the given parameters.
     *
     * @param centre         Arbitrary position used for distance estimation (not used for direction).
     * @param colorLight     The color of the light.
     * @param lightIntensity The intensity of the light.
     * @param rotationx      Rotation around the X-axis in degrees.
     * @param rotationy      Rotation around the Y-axis in degrees.
     */
    public DirectionalLight(Vector3 centre, Color colorLight, double lightIntensity,double rotationx, double rotationy){
        super(centre, colorLight, lightIntensity);
        setRotationx(Math.toRadians(rotationx));
        setRotationy(Math.toRadians(rotationy));
        defineLight();
    }

    /**
     * Defines the direction vector of the light based on rotation values.
     * Converts rotation angles into a normalized direction vector.
     */
    @Override
    public void defineLight() {
        double rotationx = getRotationx();
        double rotationy = getRotationy();
        Vector3 directionalLight = new Vector3(Math.sin(rotationy)*Math.cos(rotationx), Math.sin(rotationx), Math.cos(rotationy)*Math.cos(rotationx)).normalize();
        setDirectionLight(directionalLight);
    }

    /**
     * Returns the fixed direction of the light.
     * All rays from this light are parallel.
     *
     * @param collision The point of collision (not used here).
     * @return A constant direction vector for this light.
     */
    @Override
    public Vector3 getLightDirection(Vector3 collision){
        return getDirectionLight();
    }

    /**
     * Estimates the distance from the light to the collision point.
     * Although not physically accurate for directional lights (which are at infinity),
     * this can be useful for shading or debug purposes.
     *
     * @param collision The point of surface interaction.
     * @return A scalar distance from the center to the collision.
     */
    @Override
    public double getDistance(Vector3 collision){
        return Vector3.substractVector(collision, getCentre()).magnitude();
    }

    public double getRotationx() {
        return rotationx;
    }

    public void setRotationx(double rotationx) {
        this.rotationx = rotationx;
    }

    public double getRotationy() {
        return rotationy;
    }

    public void setRotationy(double rotationy) {
        this.rotationy = rotationy;
    }

    public Vector3 getDirectionLight() {
        return directionLight;
    }

    public void setDirectionLight(Vector3 directionLight) {
        this.directionLight = directionLight;
    }
    
}
