package edu.up.isgc.raytracer.Objects.Light;

import edu.up.isgc.raytracer.Objects.Vector3;

import java.awt.Color;
import java.util.Random;

/**
 * Represents an area light source in the ray tracer.
 * Unlike point or ambient lights, area lights emit light from a rectangular surface defined by orientation and scale.
 * This allows for softer shadows and more realistic lighting.
 */
public class AreaLight extends Light implements IDirection{
    private double rotationx, rotationy, rotationz;
    private double scaleX, scaleY;
    private Vector3 edgeA, edgeB;
    private Random rand;

    /**
     * Constructs an AreaLight with the specified properties.
     *
     * @param centre         The position of the light source.
     * @param colorLight     The color of the emitted light.
     * @param lightIntensity The intensity of the light.
     * @param rotationxDegrees      Rotation around the X-axis in degrees.
     * @param rotationyDegrees      Rotation around the Y-axis in degrees.
     * @param rotationzDegrees      Rotation around the Z-axis in degrees.
     * @param scale          Array containing scaling along the X and Y directions.
     */
    public AreaLight(Vector3 centre, Color colorLight, double lightIntensity, double rotationxDegrees, double rotationyDegrees, double rotationzDegrees, double[] scale){
        super(centre, colorLight, lightIntensity);
        setRotationx(Math.toRadians(rotationx));
        setRotationy(Math.toRadians(rotationy));
        setRotationz(Math.toRadians(rotationz));

        setScaleX(scale[0]);
        setScaleY(scale[1]);

        setRand(new Random());
        defineLight();
    }

    /**
     * Defines the local coordinate axes of the rectangular light surface based on rotation and scale.
     * Computes the orthogonal vectors that span the light-emitting surface.
     */
    @Override
    public void defineLight() {
        double rotationx = getRotationx();
        double rotationy = getRotationy();
        double rotationz = getRotationz();

        Vector3 forward = new Vector3(Math.sin(rotationy)*Math.cos(rotationx), Math.sin(rotationx), Math.cos(rotationy)*Math.cos(rotationx)).normalize();
        Vector3 right = new Vector3(Math.cos(rotationy)*Math.cos(-rotationz), Math.sin(-rotationz), Math.sin(rotationy)*Math.cos(-rotationz)).normalize();
        Vector3 up = Vector3.crossProduct(forward, right).normalize();
        right = Vector3.crossProduct(up, forward).normalize();

        setEdgeA(Vector3.scalarMultiplication(right, getScaleX()));
        setEdgeB(Vector3.scalarMultiplication(up, getScaleY()));

        if (Math.abs(Vector3.dotProduct(getEdgeA(), getEdgeB())) > 1e-6) {
            throw new IllegalStateException("Edge vectors are not orthogonal!");
        }
    }

     /**
     * Computes the direction vector from a randomly sampled point on the area light to the collision point.
     *
     * @param collision The point where the ray hits a surface.
     * @return A vector from the sampled point on the light to the collision point.
     */
    @Override
    public Vector3 getLightDirection(Vector3 collision){
        Random rand = getRand();
        double e1 = rand.nextDouble();
        double e2 = rand.nextDouble();

        Vector3 r = Vector3.sumVector(
            Vector3.scalarMultiplication(getEdgeA(), e1), 
            Vector3.scalarMultiplication(getEdgeB(), e2));

        r = Vector3.sumVector(getCornerC(), r);

        return Vector3.substractVector(collision, r);
    }

     /**
     * Computes the distance from the sampled light point to the collision point.
     *
     * @param collision The point on the surface being lit.
     * @return The Euclidean distance between the collision point and the sampled light point.
     */
    @Override
    public double getDistance(Vector3 collision){
        return getLightDirection(collision).magnitude();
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

    public Vector3 getCornerC() {
        return getCentre();
    }

    public Vector3 getEdgeA() {
        return edgeA;
    }

    public void setEdgeA(Vector3 edgeA) {
        this.edgeA = edgeA;
    }

    public Vector3 getEdgeB() {
        return edgeB;
    }

    public void setEdgeB(Vector3 edgeB) {
        this.edgeB = edgeB;
    }

    public double getRotationz() {
        return rotationz;
    }

    public void setRotationz(double rotationz) {
        this.rotationz = rotationz;
    }

    public Random getRand() {
        return rand;
    }

    public void setRand(Random rand) {
        this.rand = rand;
    }

    public double getScaleX() {
        return scaleX;
    }

    public void setScaleX(double scaleX) {
        this.scaleX = scaleX;
    }

    public double getScaleY() {
        return scaleY;
    }

    public void setScaleY(double scaleY) {
        this.scaleY = scaleY;
    }

    
}
