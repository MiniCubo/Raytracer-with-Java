package edu.up.isgc.raytracer.Objects.Light;

import java.awt.Color;

import edu.up.isgc.raytracer.Objects.Vector3;

/**
 * Represents a generic light source in the ray tracer.
 * This is an abstract base class that provides common properties like position,
 * color, and intensity, and defines the required methods for concrete light types.
 */
public abstract class Light {
    private Vector3 centre;
    private Color colorLight;
    private double lightIntensity;

    public Light(Vector3 centre, Color colorLight, double lightIntensity){
        setCentre(centre);
        setColorLight(colorLight);
        setLightIntensity(lightIntensity);
    }

    public Vector3 getCentre() {
        return centre;
    }

    public void setCentre(Vector3 centre) {
        this.centre = centre;
    }

    public abstract Vector3 getLightDirection(Vector3 collision);
    public abstract double getDistance(Vector3 collision);

    public Color getColorLight() {
        return colorLight;
    }

    public void setColorLight(Color colorLight) {
        this.colorLight = colorLight;
    }

    public double getLightIntensity() {
        return lightIntensity;
    }

    public void setLightIntensity(double lightIntensity) {
        this.lightIntensity = lightIntensity;
    }

    
}
