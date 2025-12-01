package edu.up.isgc.raytracer.Objects.Model.Material;

import edu.up.isgc.raytracer.Objects.Vector3;

public class Material {
    // Coefficient controlling how much diffuse reflection the material has
    private double diffuseCoefficient;  
    // Coefficient controlling how much specular reflection the material has
    private double specularCoefficient; 
    // Coefficient controlling how reflective the material is (mirror-like)
    private double reflectionCoefficient; 
    // Controls the shininess of the specular highlight (higher = smaller highlight)
    private double shininess;
    // Transparency level of the material (0 = opaque, 1 = fully transparent)
    private double transparency;
    // Index of refraction for transparent materials (e.g., glass, water)
    private double refractiveIndex;

    // Common refractive indices for reference
    public static final double AIR_INDEX = 1.0;
    public static final double WATER_INDEX = 1.33;
    public static final double GLASS_INDEX = 1.5;
    public static final double DIAMOND_INDEX = 2.42;

    /**
     * Constructor to initialize all material properties.
     */

    public Material(double diffuseCoefficient, double specularCoefficient, double shininess, double reflectivity, double transparency,double refractiveIndex){
        setDiffuseCoefficient(diffuseCoefficient);
        setSpecularCoefficient(specularCoefficient);
        setReflectionCoefficient(reflectivity);
        setShininess(shininess);
        setTransparency(transparency);
        setRefractiveIndex(refractiveIndex);
    }

    // Predefined materials for convenience
    public static final Material MIRROR = new Material(
    0.0,
    0.1,
    1000.0,
    0.9,
    0.0,
    1.0);

    public static final Material SHINY = new Material(
    1.0,
    0.5,
    1000.0,
    0.2,
    0.0,
    1.0);

    public static final Material PLASTIC = new Material(
    0.9,
    0.1,
    50.0,
    0.0,
    0.0,
    1.0);

    public static final Material GLASS = new Material(
    0.0,
    0.05,
    100,
    0.05,
    0.9,
    Material.GLASS_INDEX
    );

    public static final Material CERAMIC = new Material(
    0.8,   // diffuseCoefficient: strong matte color reflection
    0.2,   // specularCoefficient: slight glossy highlight
    30.0,  // shininess: soft specular highlight
    0.0,   // reflectionCoefficient: no mirror-like reflection
    0.0,   // transparency: completely opaque
    Material.GLASS_INDEX  // refractiveIndex: ~1.5 for glazed ceramic
);

    public static final Material WINDOW = new Material(
    0.05,
    0.0,
    10,
    0.05,
    0.9,
    Material.AIR_INDEX
    );

    public static final Material GEM = new Material(
        1.0,
        0.3,
        1000,
        0.2,
        0.7,
        DIAMOND_INDEX
    );

    public static final Material METAL = new Material(
        1.0,
        0.1,
        1000,
        0.6,
        0.0,
        AIR_INDEX);

    public double getDiffuseCoefficient() {
        return diffuseCoefficient;
    }

    public void setDiffuseCoefficient(double diffuseCoefficient) {
        this.diffuseCoefficient = diffuseCoefficient;
    }

    public double getSpecularCoefficient() {
        return specularCoefficient;
    }

    public void setSpecularCoefficient(double specularCoefficient) {
        this.specularCoefficient = specularCoefficient;
    }

    public double getReflectionCoefficient() {
        return reflectionCoefficient;
    }

    public void setReflectionCoefficient(double reflectionCoefficient) {
        this.reflectionCoefficient = reflectionCoefficient;
    }

    public double getShininess() {
        return shininess;
    }

    public void setShininess(double shininess) {
        this.shininess = shininess;
    }

    public double getTransparency() {
        return transparency;
    }

    public void setTransparency(double transparency) {
        this.transparency = transparency;
    }

    public double getRefractiveIndex() {
        return refractiveIndex;
    }

    public void setRefractiveIndex(double refractiveIndex) {
        this.refractiveIndex = refractiveIndex;
    }

    /**
     * Calculates the Fresnel reflection coefficient using Schlick's approximation.
     * @param viewDir Direction from the surface point to the viewer (normalized).
     * @param normal Surface normal at the point (normalized).
     * @return Fresnel reflection coefficient in [0,1].
     */
    public double calculateFresnel(Vector3 viewDir, Vector3 normal) {
        double cosTheta = Math.abs(Vector3.dotProduct(viewDir, normal));
        double F0 = getReflectionCoefficient();
        return F0 + (1.0 - F0) * Math.pow(1.0 - cosTheta, 5.0);
    }

}