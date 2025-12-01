package edu.up.isgc.raytracer.Objects.Model;

import java.util.ArrayList;
import java.util.List;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Physics.Intersections.BoundingBox;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;
import java.awt.Color;

/**
 * Represents a collection of 3D models (Model3D objects) as a single mesh.
 * Provides efficient ray intersection testing by checking against all contained models.
 * The mesh maintains a combined bounding box for all its models for quick broad-phase culling.
 */
public class Mesh extends Object3D{
    private List<Model3D> models;
    private List<Object3D> totalObjects;

    /**
     * Constructs a Mesh containing multiple 3D models.
     * 
     * @param centre The center position of the mesh (centroid of all models)
     * @param models List of Model3D objects that compose this mesh
     */
    public Mesh(Vector3 centre, List<Model3D> models){
        super(centre, Color.white, Material.PLASTIC, null);
        setModels(models);
        setObjects();
        setBoundingBox();
    }

    /**
     * Computes a bounding box that encompasses all models in the mesh.
     * The box is calculated as the union of all individual model bounding boxes.
     */
    @Override
    public void setBoundingBox(){
        Vector3 min = new Vector3(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
        Vector3 max = new Vector3(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
        
        List<Model3D> models = getModels();
        for(int i=0; i<models.size(); i++){
            Model3D model = models.get(i);
            min = Vector3.minVector(min, model.getBoundingBox().getMin());
            max = Vector3.maxVector(max, model.getBoundingBox().getMax());
        }
        setBoundingBox(new BoundingBox(min, max));
    }

    /**
     * Calculates the distance from the camera to the mesh's center.
     * @param camera The camera position
     * @return Euclidean distance to mesh center
     */
    @Override
    public double getDistance(Camera camera){
        Vector3 cameraOrigin = camera.getOrigin();
        Vector3 vectorDistance = Vector3.substractVector(getCentre(), cameraOrigin);
        return vectorDistance.magnitude();
    }

    /**
     * Finds the closest intersection between a ray and any object in the mesh.
     * Performs early exit if ray doesn't intersect the mesh's bounding box.
     * 
     * @param ray The ray to test for intersection
     * @param epsilon Tolerance value for intersection calculations
     * @return The closest intersection found, or null if no intersection occurs
     */
    @Override
    public Intersection getIntersection(Ray ray, double epsilon){
        Intersection intersection = null;

        // Broad phase test against mesh bounding box
        if (!BoundingBox.checkBoundingBox(ray, getBoundingBox())) {
            return null;
        }

        // Test against all models in the mesh
        for (Model3D model : getModels()) {
            Intersection triangleIntersection = model.getIntersection(ray, epsilon);
            if (triangleIntersection == null) continue;
            
            // Keep track of the closest intersection
            double intersectionDistance = triangleIntersection.getDistance();
            if (intersectionDistance > 0 &&
                (intersection == null || intersectionDistance < intersection.getDistance())) {
                intersection = triangleIntersection;
            }
        }
        return intersection;
    }

    public List<Model3D> getModels() {
        return models;
    }

    /**
     * Flattens the hierarchy by collecting all objects from all models
     * into a single list stored in totalObjects.
     */
    private void setObjects(){
        List<Object3D> object3ds = new ArrayList<>();
        List<Model3D> models = getModels();
        for(int i=0; i<models.size(); i++){
            object3ds.addAll(models.get(i).getNode());
        }
        this.totalObjects = object3ds;
    }

    @Override
    public List<Object3D> getNode(){
        return this.totalObjects;
    }

    public void setModels(List<Model3D> models) {
        this.models = models;
    }

}
