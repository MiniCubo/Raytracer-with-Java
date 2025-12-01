package edu.up.isgc.raytracer.Objects.Model.Primitives;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Model.Object3D;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Physics.Intersections.BoundingBox;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;
import edu.up.isgc.raytracer.Objects.Model.Material.Texture;

/**
 * Represents a triangular primitive in 3D space, capable of supporting
 * vertex normals, texture coordinates, and smooth shading groups.
 * Implements ray-triangle intersection using the Möller-Trumbore algorithm.
 */
public class Triangle extends Object3D{
    private Vector3 vectorA, vectorB, vectorC;
    private Vector3 normal;
    private Vector3 normalA, normalB, normalC;
    private Vector3 textureA, textureB, textureC;
    private int currentGroup;

    /**
     * Constructs a Triangle with all vertex attributes.
     * 
     * @param color The base color of the triangle
     * @param vectorA First vertex position
     * @param vectorB Second vertex position
     * @param vectorC Third vertex position
     * @param normalA First vertex normal
     * @param normalB Second vertex normal
     * @param normalC Third vertex normal
     * @param textureA First vertex texture coordinates
     * @param textureB Second vertex texture coordinates
     * @param textureC Third vertex texture coordinates
     * @param smoothingGroup Smooth shading group identifier
     * @param material The material properties
     * @param texture The texture to apply (can be null)
     */
    public Triangle(Color color, Vector3 vectorA, Vector3 vectorB, Vector3 vectorC, Vector3 normalA, Vector3 normalB, Vector3 normalC, Vector3 textureA, Vector3 textureB, Vector3 textureC,int smoothingGroup, Material material, Texture texture){
        super(null, color, material, texture);

        setVectorA(vectorA);
        setVectorB(vectorB);
        setVectorC(vectorC);

        setNormalA(normalA);
        setNormalB(normalB);
        setNormalC(normalC);

        setTextureA(textureA);
        setTextureB(textureB);
        setTextureC(textureC);

        setCurrentGroup(smoothingGroup);
        setMaterial(material);
    }

    /**
     * Calculates the geometric center (centroid) of the triangle.
     * @return The centroid position vector
     */
    public Vector3 calculateCentre(){
        Vector3 v1 = getVectorA(), v2 = getVectorB(), v3 = getVectorC();
        return Vector3.scalarMultiplication(
            Vector3.sumVector(v1, Vector3.sumVector(v2, v3)),
            1.0/3);
    }

    /**
     * Calculates distance from camera to triangle center.
     * @param camera The camera position
     * @return Euclidean distance to centroid
     */
    @Override
    public double getDistance(Camera camera){
        return Vector3.substractVector(getCentre(), camera.getOrigin()).magnitude();
    }

    @Override
    public List<Object3D> getNode(){
        return Arrays.asList(this);
    }

    /**
     * Computes the axis-aligned bounding box for the triangle.
     * Adds small epsilon if all vertices coincide to avoid zero-volume box.
     */
    @Override
    public void setBoundingBox() {
        Vector3 vectorA = getVectorA(), vectorB = getVectorB(), vectorC = getVectorC();

        // Find min/max coordinates across all vertices
        Vector3 min = Vector3.minVector(vectorA, vectorB);
        min = Vector3.minVector(min, vectorC);
        Vector3 max = Vector3.maxVector(vectorA, vectorB);
        max = Vector3.maxVector(max, vectorC);

        // Handle degenerate case where all vertices coincide
        if (min.equals(max)) {
            float eps = 1e-5f; // Small offset to avoid zero-volume box
            max = new Vector3(max.x + eps, max.y + eps, max.z + eps);
        }

        setBoundingBox(new BoundingBox(min, max));
    }

    /**
     * Computes ray-triangle intersection using Möller-Trumbore algorithm.
     * Supports interpolated normals for smooth shading and texture mapping.
     * 
     * @param ray The ray to test
     * @param epsilon Tolerance value for floating-point comparisons
     * @return Intersection data if hit occurs, null otherwise
     */
    @Override
    public Intersection getIntersection(Ray ray, double epsilon){
        Vector3 direction = ray.getDirection();
        Vector3 origin = ray.getOrigin();
        Texture texture = getTexture();

        // Compute edge vectors
        Vector3 v2_v0 = Vector3.substractVector(getVectorC(),getVectorA());
        Vector3 v1_v0 = Vector3.substractVector(getVectorB(), getVectorA());

        Vector3 p = Vector3.crossProduct(direction, v1_v0);
        double det = Vector3.dotProduct(p, v2_v0);

        // Check if ray is parallel to triangle plane
        if (Math.abs(det) < epsilon) return null;

        double invDet = 1.0 / det;
        Vector3 T = Vector3.substractVector(origin, getVectorA());
        double u = invDet * (Vector3.dotProduct(T, p));

        // Check if intersection is outside triangle (u coordinate)
        if (u < -epsilon || u > 1+epsilon) return null;

        Vector3 Q = Vector3.crossProduct(T, v2_v0);
        double v = invDet * (Vector3.dotProduct(Q, direction));
        
        // Check if intersection is outside triangle (v coordinate and u+v)
        if(v < 0 || (u+v) > (1.0+epsilon)) return null;

        // Calculate intersection distance along ray
        double t = invDet * (Vector3.dotProduct(Q, v1_v0));

        // Check if intersection is behind ray origin
        if (t <= epsilon) {
            return null; 
        }

        // Barycentric coordinate for vertex A
        double w = 1 - u - v;

        // Compute interpolated normal based on smoothing group
        Vector3 interpolatedNormal;
        // Interpolate vertex normals for smooth shading
        interpolatedNormal = Vector3.sumVector(
        Vector3.scalarMultiplication(getNormalA().normalize(), w),
        Vector3.sumVector(
            Vector3.scalarMultiplication(getNormalB().normalize(), v),
            Vector3.scalarMultiplication(getNormalC().normalize(), u)
        )
        ).normalize();

        // Determine if hitting front or back face
        double dot = Vector3.dotProduct(Vector3.scalarMultiplication(direction, -1), interpolatedNormal);

        Vector3 collision = Vector3.sumVector(origin, Vector3.scalarMultiplication(direction, t));
        // Compute color with texture mapping if available
        Color color; 
        if(texture != null){
            // Interpolate texture coordinates
            Vector3 texCoord = Vector3.sumVector(
                Vector3.scalarMultiplication(getTextureA(), w),
                Vector3.sumVector(
                    Vector3.scalarMultiplication(getTextureB(), v),
                    Vector3.scalarMultiplication(getTextureC(), u)
                )
            );
            color = texture.getUVColor(texCoord.getX(), texCoord.getY());
        }
        else{
            color = getColor();
        }

        return new Intersection(ray, collision, interpolatedNormal, t, color, dot < 0, getMaterial());
    }

    public Vector3 getVectorA() {
        return vectorA;
    }

    public void setVectorA(Vector3 vectorA) {
        this.vectorA = vectorA;
    }

    public Vector3 getVectorB() {
        return vectorB;
    }

    public void setVectorB(Vector3 vectorB) {
        this.vectorB = vectorB;
    }

    public Vector3 getVectorC() {
        return vectorC;
    }

    public void setVectorC(Vector3 vectorC) {
        this.vectorC = vectorC;
    }

    public Vector3[] getVertices(){
        return new Vector3[]{getVectorA(), getVectorB(), getVectorC()};
    }

    public Vector3 getNormal() {
        return normal;
    }

    public void setNormal() {
        Vector3 V = Vector3.substractVector(getVectorB(), getVectorA());
        Vector3 W = Vector3.substractVector(getVectorC(), getVectorA());
        this.normal = Vector3.crossProduct(V, W).normalize();
    }

    public void setNormal(Vector3 normal) {
        this.normal = normal;
    }

    public Vector3 getNormalA() {
        return normalA;
    }

    public void setNormalA(Vector3 normalA) {
        this.normalA = normalA;
    }

    public Vector3 getNormalB() {
        return normalB;
    }

    public void setNormalB(Vector3 normalB) {
        this.normalB = normalB;
    }

    public Vector3 getNormalC() {
        return normalC;
    }

    public void setNormalC(Vector3 normalC) {
        this.normalC = normalC;
    }
    
    public Vector3[] getNormals(){
        return new Vector3[]{getNormalA(), getNormalB(), getNormalC()};
    }

    public int getCurrentGroup() {
        return currentGroup;
    }

    public void setCurrentGroup(int currentGroup) {
        this.currentGroup = currentGroup;
    }

    public Vector3 getTextureA() {
        return textureA;
    }

    public void setTextureA(Vector3 textureA) {
        this.textureA = textureA;
    }

    public Vector3 getTextureB() {
        return textureB;
    }

    public void setTextureB(Vector3 textureB) {
        this.textureB = textureB;
    }

    public Vector3 getTextureC() {
        return textureC;
    }

    public void setTextureC(Vector3 textureC) {
        this.textureC = textureC;
    }

}
