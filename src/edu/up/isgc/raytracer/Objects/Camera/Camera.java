package edu.up.isgc.raytracer.Objects.Camera;

import edu.up.isgc.raytracer.Objects.Vector3;

/**
 * Camera class to manage the scene's camera.
 * It has rotation, field of view, near and far clipping, and depth of field.
 * 
 * 
 * @param origin The position of the camera
 * @param hAngle The horizontal angle of the camera. Used for the FOV
 * @param apertureSize The radius of hte lense, works better in the range [0,1] (DOF)
 * @param focalDistance The distance at which the scene looks the sharpest (DOF)
 * @param nearDistance The distance of the near plane
 * @param rotationx The rotation of the camera in the x-axis
 * @param rotationy The rotation of the camera in the y-axis
 * @param rotationz The rotation of the camera in the z-axis
 */

public class Camera{
    private Vector3 origin;
    private double  hAngle;
    private double apertureSize, focalDistance;
    private double nearDistance, farDistance;

    /*
     * Vectors used for the global-local conversions
     */

    private Vector3 forward;
    private Vector3 right;
    private Vector3 up;

    public Camera(Vector3 origin, double horizontalCameraAngle, double apertureSize, double focalDistance,double nearDistance, double farDistance, double rotationx, double rotationy, double rotationz){
        setOrigin(origin);
        setFarDistance(farDistance);
        setNearDistance(nearDistance);
        setApertureSize(apertureSize);
        setFocalDistance(focalDistance);
        sethAngle(horizontalCameraAngle);
        getVectors(Math.toRadians(rotationx), Math.toRadians(rotationy), Math.toRadians(rotationz));

    }

    /*
     * Generated the local direction vectors of the camera to use when generating the rays
     */
    private void getVectors(double rotationx, double rotationy, double rotationz){

        Vector3 forward = new Vector3(Math.sin(rotationy)*Math.cos(rotationx), Math.sin(rotationx), Math.cos(rotationy)*Math.cos(rotationx)).normalize();
        Vector3 right = new Vector3(Math.cos(rotationy)*Math.cos(-rotationz), Math.sin(-rotationz), Math.sin(rotationy)*Math.cos(-rotationz)).normalize();
        Vector3 up = Vector3.crossProduct(forward, right).normalize();

        right = Vector3.crossProduct(up, forward).normalize();

        setForward(forward);
        setRight(right);
        setUp(up);
    }

    public Vector3 getOrigin() {
        return origin;
    }

    public void setOrigin(Vector3 origin) {
        this.origin = origin;
    }

    public double gethAngle() {
        return hAngle;
    }

    public void sethAngle(double hAngle) {
        this.hAngle = hAngle;
    }
    
    public Vector3 getRight() {
        return right;
    }

    public void setRight(Vector3 right) {
        this.right = right;
    }

    public Vector3 getUp() {
        return up;
    }

    public void setUp(Vector3 up) {
        this.up = up;
    }

    public Vector3 getForward() {
        return forward;
    }

    public void setForward(Vector3 forward) {
        this.forward = forward;
    }

    public double getApertureSize() {
        return apertureSize;
    }

    public void setApertureSize(double apertureSize) {
        this.apertureSize = apertureSize;
    }

    public double getFocalDistance() {
        return focalDistance;
    }

    public void setFocalDistance(double focalDistance) {
        this.focalDistance = focalDistance;
    }

    public double getNearDistance() {
        return nearDistance;
    }

    public void setNearDistance(double nearDistance) {
        this.nearDistance = nearDistance;
    }

    public double getFarDistance() {
        return farDistance;
    }

    public void setFarDistance(double farDistance) {
        this.farDistance = farDistance;
    }
    
    
}
