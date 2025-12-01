package edu.up.isgc.raytracer.Objects.Model;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Objects.Model.Material.Texture;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Physics.Intersections.BoundingBox;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;

import java.awt.Color;
import java.util.List;

public abstract class Object3D {
    private Vector3 centre;
    private Color color;
    private Material material;
    private BoundingBox boundingBox;
    private Texture texture;

    public Object3D(Vector3 centre, Color color, Material material, Texture texture){
        setCentre(centre);
        setColor(color);
        setMaterial(material);
        setTexture(texture);
    }

    public abstract double getDistance(Camera camera);
    public abstract Intersection getIntersection(Ray ray, double epsilon);
    public abstract void setBoundingBox();
    public abstract List<Object3D> getNode();

    public Vector3 getCentre() {
        return centre;
    }

    public void setCentre(Vector3 centre) {
        this.centre = centre;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public BoundingBox getBoundingBox() {
        return this.boundingBox;
    }

    public void setBoundingBox(BoundingBox boundingBox) {
        this.boundingBox = boundingBox;
    }

    public Texture getTexture() {
        return texture;
    }

    public void setTexture(Texture texture) {
        this.texture = texture;
    }

}
