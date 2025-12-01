package edu.up.isgc.raytracer.Objects.Model.Interfaces;

import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Objects.Model.Material.Texture;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;

public interface IIntersectable {
    public abstract Intersection getIntersection(Ray ray, double epsilon, Material material, Texture texture);
}
