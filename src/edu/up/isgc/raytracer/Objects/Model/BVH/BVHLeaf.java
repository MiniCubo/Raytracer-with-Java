package edu.up.isgc.raytracer.Objects.Model.BVH;

import java.util.List;

import edu.up.isgc.raytracer.Physics.Intersections.BoundingBox;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Model.Object3D;
import edu.up.isgc.raytracer.Objects.Vector3;

/**
 * BVHLeaf represents a leaf node in the Bounding Volume Hierarchy (BVH) structure.
 * It contains a collection of 3D objects and provides efficient intersection testing
 * against these objects by first checking against their combined bounding box.
 */
class BVHLeaf extends Object3D {
    private final List<Object3D> objects;

    /**
     * Constructs a BVHLeaf with the given list of objects.
     * @param objects The list of 3D objects to store in this leaf node
     */
    public BVHLeaf(List<Object3D> objects) {
        super(null, null, null, null);
        this.objects = objects;
        setBoundingBox();
    }

    /**
     * Finds the closest intersection between a ray and the objects in this leaf node.
     * First checks against the leaf's bounding box before testing individual objects.
     * 
     * @param ray The ray to test for intersection
     * @param epsilon The tolerance value for intersection calculations
     * @return The closest intersection found, or null if no intersection occurs
     */
    @Override
    public Intersection getIntersection(Ray ray, double epsilon) {
        if (!BoundingBox.checkBoundingBox(ray, getBoundingBox())) {
            return null;
        }
        
        Intersection closest = null;
        for (Object3D obj : getObjects()) {
            Intersection intersection = obj.getIntersection(ray, epsilon);
            if (intersection != null && 
                (closest == null || intersection.getDistance() < closest.getDistance())) {
                closest = intersection;
            }
        }
        return closest;
    }

    /**
     * Calculates and sets the bounding box for this leaf node that encompasses
     * all contained objects. Uses the BVH class's static method for calculation.
     */
    @Override
    public void setBoundingBox() {
        setBoundingBox(BVH.calculateBoundingBox(getObjects()));
    }

    /**
     * Calculates the distance from the camera to the center of this leaf node's bounding box.
     * @param camera The camera position
     * @return The Euclidean distance from camera to leaf's center
     */
    @Override
    public double getDistance(Camera camera) {
        Vector3 cameraOrigin = camera.getOrigin();
        Vector3 vectorDistance = Vector3.substractVector(getCentre(), cameraOrigin);
        return vectorDistance.magnitude();
    }

    @Override
    public List<Object3D> getNode() {
        return getObjects();
    }

    public List<Object3D> getObjects() {
        return this.objects;
    }
    
}