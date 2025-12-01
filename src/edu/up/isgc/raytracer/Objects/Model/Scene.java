package edu.up.isgc.raytracer.Objects.Model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Light.Light;
import edu.up.isgc.raytracer.Objects.Light.PointLight;
import edu.up.isgc.raytracer.Objects.Light.SpotLight;
import edu.up.isgc.raytracer.Objects.Light.AmbientLight;
import edu.up.isgc.raytracer.Objects.Light.AreaLight;
import edu.up.isgc.raytracer.Objects.Light.DirectionalLight;
import edu.up.isgc.raytracer.Objects.Model.BVH.BVH;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Objects.Model.Material.Texture;
import edu.up.isgc.raytracer.Objects.Model.Primitives.Sphere;

import java.awt.Color;

/**
 * Represents a 3D scene containing objects, lights, and a camera
 * for use in a ray tracer.
 */
public class Scene {
    private ArrayList<Object3D> objectsList = new ArrayList<>();
    private ArrayList<Light> lightList = new ArrayList<>();
    private Camera camera;

    /**
     * Default constructor for the Scene.
     */
    public Scene() {
    }

    /**
     * Adds a sphere to the scene.
     *
     * @param radius  Radius of the sphere.
     * @param centre  Center position of the sphere.
     * @param color   Color of the sphere.
     * @param material Material of the sphere.
     * @param texture  Texture of the sphere.
     */
    public void addSphere(double radius, Vector3 centre, Color color, Material material, Texture texture) {
        objectsList.add(new Sphere(radius, centre, color, material, texture));
    }

    /**
     * Adds a 3D model to the scene.
     *
     * @param model The 3D model to add.
     */
    public void add3DModel(Model3D model) {
        objectsList.add(model);
    }

    /**
     * Adds a mesh to the scene.
     *
     * @param mesh The mesh to add.
     */
    public void addMesh(Mesh mesh) {
        objectsList.add(mesh);
    }

    /**
     * Adds a camera to the scene with specified parameters.
     *
     * @param origin                Position of the camera.
     * @param horizontalCameraAngle Field of view.
     * @param apertureSize         Aperture size for depth of field.
     * @param focalDistance        Focal distance.
     * @param nearDistance         Near clipping plane.
     * @param farDistance          Far clipping plane.
     * @param rotationx            Rotation around the X-axis.
     * @param rotationy            Rotation around the Y-axis.
     * @param rotationz            Rotation around the Z-axis.
     */
    public void addCamera(Vector3 origin, double horizontalCameraAngle, double apertureSize, double focalDistance,
                          double nearDistance, double farDistance, double rotationx, double rotationy, double rotationz) {
        setCamera(new Camera(origin, horizontalCameraAngle, apertureSize, focalDistance,
                             nearDistance, farDistance, rotationx, rotationy, rotationz));
    }

    /**
     * Adds a directional light to the scene.
     *
     * @param centre       Origin or direction vector.
     * @param colorLight   Color of the light.
     * @param lightIntensity Intensity of the light.
     * @param rotationx    X rotation of the light direction.
     * @param rotationy    Y rotation of the light direction.
     */
    public void addDirectionalLight(Vector3 centre, Color colorLight, double lightIntensity, double rotationx, double rotationy) {
        lightList.add(new DirectionalLight(centre, colorLight, lightIntensity, rotationx, rotationy));
    }

    /**
     * Adds a point light to the scene.
     *
     * @param centre       Position of the light.
     * @param colorLight   Color of the light.
     * @param lightIntensity Intensity of the light.
     */
    public void addPointLight(Vector3 centre, Color colorLight, double lightIntensity) {
        lightList.add(new PointLight(centre, colorLight, lightIntensity));
    }

    /**
     * Adds an ambient light to the scene.
     *
     * @param colorLight   Color of the ambient light.
     * @param lightIntensity Intensity of the ambient light.
     */
    public void addAmbientLight(Color colorLight, double lightIntensity) {
        lightList.add(new AmbientLight(colorLight, lightIntensity));
    }

    /**
     * Adds an area light to the scene.
     *
     * @param centre       Position of the light.
     * @param colorLight   Color of the light.
     * @param lightIntensity Intensity of the light.
     * @param rotationx    X-axis rotation.
     * @param rotationy    Y-axis rotation.
     * @param rotationz    Z-axis rotation.
     * @param scale        Scale factors for the area dimensions.
     */
    public void addAreaLight(Vector3 centre, Color colorLight, double lightIntensity,
                             double rotationx, double rotationy, double rotationz, double[] scale) {
        lightList.add(new AreaLight(centre, colorLight, lightIntensity, rotationx, rotationy, rotationz, scale));
    }

    /**
     * Adds a spotlight to the scene.
     *
     * @param centre       Position of the light.
     * @param colorLight   Color of the light.
     * @param lightIntensity Intensity of the light.
     * @param rotationx    Rotation in X.
     * @param rotationy    Rotation in Y.
     * @param angle        Beam angle.
     * @param radius       Radius of the beam.
     */
    public void addSpotLight(Vector3 centre, Color colorLight, double lightIntensity,
                             double rotationx, double rotationy, double angle, double radius) {
        lightList.add(new SpotLight(centre, colorLight, lightIntensity, rotationx, rotationy, angle, radius));
    }

    /**
     * Sorts objects in the scene based on distance to the camera.
     * Useful for rendering transparency correctly.
     */
    public void sortObjects() {
        Camera camera = getCamera();
        if (camera != null) {
            Collections.sort(objectsList, (a, b) -> Double.compare(a.getDistance(camera), b.getDistance(camera)));
        }
    }

    /**
     * Constructs a Bounding Volume Hierarchy (BVH) from the scene's geometry.
     *
     * @return BVH node representing the scene.
     */
    public BVH createBVH() {
        List<Object3D> allTriangles = new ArrayList<>();
        for (Object3D obj : objectsList) {
            allTriangles.addAll(obj.getNode());
        }
        System.out.println("Scene has " + allTriangles.size() + " polygons.");
        return new BVH(allTriangles);
    }

    public ArrayList<Object3D> getObjectsList() {
        return objectsList;
    }

    public Camera getCamera() {
        return camera;
    }

    private void setCamera(Camera camera) {
        this.camera = camera;
    }

    public ArrayList<Light> getLightList() {
        return lightList;
    }

    public void setLightList(ArrayList<Light> lightList) {
        this.lightList = lightList;
    }
}
