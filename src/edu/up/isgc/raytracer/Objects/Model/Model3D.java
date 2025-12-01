package edu.up.isgc.raytracer.Objects.Model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Physics.Intersections.BoundingBox;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Objects.Model.Material.Texture;
import edu.up.isgc.raytracer.Objects.Model.Primitives.Triangle;

public class Model3D extends Object3D{
    private List<Triangle> triangles;
    private Vector3 front, right, up;
    double xMax, xMin, yMin, yMax, zMin, zMax;

    public Model3D(Vector3 centre, Triangle[] triangles, Vector3 scale, Vector3 rotation, Material material, Texture texture){
        super(centre, Color.white, material, texture);
        
        // Initialize bounding box values properly
        this.xMax = Double.NEGATIVE_INFINITY;
        this.xMin = Double.POSITIVE_INFINITY;
        this.yMax = Double.NEGATIVE_INFINITY;
        this.yMin = Double.POSITIVE_INFINITY;
        this.zMax = Double.NEGATIVE_INFINITY;
        this.zMin = Double.POSITIVE_INFINITY;
        
        // Calculate rotation vectors
        getVectors(Math.toRadians(rotation.getX()), Math.toRadians(rotation.getY()), Math.toRadians(rotation.getZ()));
        
        // Transform triangles (this will update bounding box values)
        Triangle[] trianglesTransformed = transform(scale, triangles);
        
        // Set triangles first, then bounding box
        setTriangles(trianglesTransformed);
        setBoundingBox();
    }

    private void getVectors(double rotationx, double rotationy, double rotationz){
        // Create rotation matrices for proper 3D rotation
        // This is a simplified approach - for more complex rotations, consider using quaternions
        
        // Calculate forward vector (negative Z in camera space)
        Vector3 forward = new Vector3(
            Math.sin(rotationy) * Math.cos(rotationx), 
            -Math.sin(rotationx), 
            -Math.cos(rotationy) * Math.cos(rotationx)
        ).normalize();
        
        // Calculate right vector (positive X in camera space)
        Vector3 right = new Vector3(
            Math.cos(rotationy + rotationz), 
            Math.sin(rotationz), 
            Math.sin(rotationy + rotationz)
        ).normalize();
        
        // Calculate up vector using cross product
        Vector3 up = Vector3.crossProduct(right, forward).normalize();
        
        // Recalculate right to ensure orthogonality
        right = Vector3.crossProduct(forward, up).normalize();

        setFront(forward);
        setRight(right);
        setUp(up);
    }

    private Triangle[] transform(Vector3 scale, Triangle[] triangles) {
        Vector3 center = getCentre();
        double scalex = scale.getX();
        double scaley = scale.getY();
        double scalez = scale.getZ();

        Triangle[] trianglesModified = triangles;
        for(Triangle triangle : trianglesModified){
            Vector3[] vertices = triangle.getVertices();
            Vector3[] transformed = new Vector3[3];

            for (int i = 0; i < 3; i++) {
                // First translate to origin
                Vector3 v = vertices[i];
                
                // Apply scaling
                v = new Vector3(v.getX() * scalex, v.getY() * scaley, v.getZ() * scalez);
                
                // Apply rotation using the transformation matrix
                Vector3 rotated = new Vector3(
                    v.getX() * right.getX() + v.getY() * up.getX() + v.getZ() * front.getX(),
                    v.getX() * right.getY() + v.getY() * up.getY() + v.getZ() * front.getY(),
                    v.getX() * right.getZ() + v.getY() * up.getZ() + v.getZ() * front.getZ()
                );
                
                // Translate back to final position
                transformed[i] = Vector3.sumVector(rotated, center);

                // Update bounding box
                if(transformed[i].getX() > this.xMax) this.xMax = transformed[i].getX();
                if(transformed[i].getY() > this.yMax) this.yMax = transformed[i].getY();
                if(transformed[i].getZ() > this.zMax) this.zMax = transformed[i].getZ();
                if(transformed[i].getX() < this.xMin) this.xMin = transformed[i].getX();
                if(transformed[i].getY() < this.yMin) this.yMin = transformed[i].getY();
                if(transformed[i].getZ() < this.zMin) this.zMin = transformed[i].getZ();
            }

            Vector3[] normals = triangle.getNormals();
            Vector3[] transformedNormals = new Vector3[3];
            
            for (int i = 0; i < 3; i++) {
                Vector3 n = normals[i];
                
                // Apply rotation to normals (no translation or uniform scaling needed for normals)
                // For non-uniform scaling, we'd need the inverse transpose of the transformation matrix
                double invScaleX = (scalex != 0) ? 1.0 / scalex : 1.0;
                double invScaleY = (scaley != 0) ? 1.0 / scaley : 1.0;
                double invScaleZ = (scalez != 0) ? 1.0 / scalez : 1.0;
                
                Vector3 scaledNormal = new Vector3(
                    n.getX() * invScaleX,
                    n.getY() * invScaleY,
                    n.getZ() * invScaleZ
                );
                
                Vector3 rotatedNormal = new Vector3(
                    scaledNormal.getX() * right.getX() + scaledNormal.getY() * up.getX() + scaledNormal.getZ() * front.getX(),
                    scaledNormal.getX() * right.getY() + scaledNormal.getY() * up.getY() + scaledNormal.getZ() * front.getY(),
                    scaledNormal.getX() * right.getZ() + scaledNormal.getY() * up.getZ() + scaledNormal.getZ() * front.getZ()
                );
                
                transformedNormals[i] = rotatedNormal.normalize();
            }

            // Handle negative scaling (flips winding order)
            boolean flip = (scalex * scaley * scalez) < 0;
            if (flip) {
                Vector3 temp = transformed[1];
                transformed[1] = transformed[2];
                transformed[2] = temp;

                Vector3 tempN = transformedNormals[1];
                transformedNormals[1] = transformedNormals[2];
                transformedNormals[2] = tempN;
            }

            triangle.setVectorA(transformed[0]);
            triangle.setVectorB(transformed[1]);
            triangle.setVectorC(transformed[2]);
            triangle.setNormalA(transformedNormals[0]);
            triangle.setNormalB(transformedNormals[1]);
            triangle.setNormalC(transformedNormals[2]);
            triangle.setNormal();
            triangle.setBoundingBox();
            triangle.setCentre(triangle.calculateCentre());
        }
        return trianglesModified;
    }

    private void setTriangles(Triangle[] triangles){
        this.triangles = Arrays.asList(triangles);
    }

    @Override
    public double getDistance(Camera camera){
        Vector3 cameraOrigin = camera.getOrigin();
        Vector3 vectorDistance = Vector3.substractVector(getCentre(), cameraOrigin);
        return vectorDistance.magnitude();
    }

    @Override
    public void setBoundingBox(){
        Vector3 min = new Vector3(this.xMin, this.yMin, this.zMin);
        Vector3 max = new Vector3(this.xMax, this.yMax, this.zMax);
        setBoundingBox(new BoundingBox(min, max));
    }

    @Override
    public Intersection getIntersection(Ray ray, double epsilon){
        Intersection intersection = null;

        // Early exit if ray doesn't intersect bounding box
        if(!BoundingBox.checkBoundingBox(ray, getBoundingBox())) return null;

        for(Triangle triangle : getTriangles()){
            Intersection triangleIntersection = triangle.getIntersection(ray, epsilon);
            if(triangleIntersection == null) continue;
            
            double intersectionDistance = triangleIntersection.getDistance();
            if(intersectionDistance > epsilon && // Use epsilon instead of 0
                    (intersection == null || intersectionDistance < intersection.getDistance())){
                intersection = triangleIntersection;
            }
        }
        return intersection;
    }

    @Override
    public List<Object3D> getNode(){
        // Return a new list to avoid external modification
        return new ArrayList<Object3D>(this.triangles);
    }

    // Getters and setters
    public List<Triangle> getTriangles(){
        return this.triangles;
    }

    public void setTriangles(List<Triangle> triangles) {
        this.triangles = triangles;
    }

    public Vector3 getFront() {
        return front;
    }

    public void setFront(Vector3 front) {
        this.front = front;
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

    public double getxMax() {
        return xMax;
    }

    public void setxMax(double xMax) {
        this.xMax = xMax;
    }

    public double getxMin() {
        return xMin;
    }

    public void setxMin(double xMin) {
        this.xMin = xMin;
    }

    public double getyMin() {
        return yMin;
    }

    public void setyMin(double yMin) {
        this.yMin = yMin;
    }

    public double getyMax() {
        return yMax;
    }

    public void setyMax(double yMax) {
        this.yMax = yMax;
    }

    public double getzMin() {
        return zMin;
    }

    public void setzMin(double zMin) {
        this.zMin = zMin;
    }

    public double getzMax() {
        return zMax;
    }

    public void setzMax(double zMax) {
        this.zMax = zMax;
    }
}