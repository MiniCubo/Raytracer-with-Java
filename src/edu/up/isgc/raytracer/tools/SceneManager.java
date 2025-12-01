package edu.up.isgc.raytracer.tools;

import java.util.Arrays;
import java.awt.Color;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.FileReader.ObjectReader;
import edu.up.isgc.raytracer.Objects.Model.Scene;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Objects.Model.Material.Texture;

/**
 * SceneManager is responsible for configuring different 3D scenes for the raytracer.
 * Each method defines a distinct scene with specific lights, camera setup, and objects.
 */
public class SceneManager {
    private static final String PATH_TEXTURES = "./models/textures/";
    private static final String PATH_MODELS = "./models/";
    private static final Color BROWN = new Color(156, 123, 100);
    private static final Color YELLOW_LIGHT = new Color(255,255,237);

    public static Scene getPicnicScene() {
        Scene scene = new Scene();

        // Camera settings
        scene.addCamera(new Vector3(0, 0, 0),
            70,              // Horizontal angle of view
            0.06,             // Aperture size (0 for pinhole camera)
            3.5,             // Focal distance
            1,               // Near clipping plane
            1500,            // Far clipping plane
            0, 0, 0);        // Rotation (x, y, z)

        // Lights
        scene.addAmbientLight(Color.white, 0.2);
        scene.addDirectionalLight(new Vector3(0, 0, 4), Color.white, 0.4, -45, 0);
        scene.addAreaLight(new Vector3(-1, 1, 4), Color.white, 0.6, 0.0, 0.0, 0.0, new double[]{1.0, 1.0});
        scene.addPointLight(new Vector3(2, 5, 3), Color.white, 0.4);

        // Meshes
        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 1/jar.obj",
            Arrays.asList(Color.blue, Color.red, Color.yellow, Color.white, Color.black, Color.gray),
            new Vector3(-1.5, -1.3, 3.0),
            new Vector3(0.15,0.15,0.15),
            new Vector3(0, 0, 0),
            Arrays.asList(Material.PLASTIC, Material.PLASTIC,Material.GLASS,Material.PLASTIC,Material.PLASTIC,Material.PLASTIC),
            new Texture(PATH_TEXTURES + "jar.png", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 1/picnic.obj",
            Arrays.asList(BROWN),
            new Vector3(0, -2.7, 3.5),
            new Vector3(0.5,0.5,0.5),
            new Vector3(-90, 90, 0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 1/teapot2.obj",
            Arrays.asList(Color.white,Color.white,Color.white,Color.white),
            new Vector3(1.8, -1.2, 3.0),
            new Vector3(0.2,0.2,0.2),
            new Vector3(0,40, 0),
            Arrays.asList(Material.MIRROR,Material.CERAMIC,Material.CERAMIC,Material.MIRROR),
            new Texture(PATH_TEXTURES + "teapot2.png", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 1/teddybear.obj",
            Arrays.asList(BROWN),
            new Vector3(-2,-1.6,1.0),
            new Vector3(0.6,0.6,0.6),
            new Vector3(0,0, 0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "teddybear.png", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 1/Cake.obj",
            Arrays.asList(BROWN),
            new Vector3(0, -1, 2 ),
            new Vector3(0.5,0.5,0.5),
            new Vector3(0,45, 0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "cake.jpg", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 1/apple.obj",
            Arrays.asList(Color.red),
            new Vector3(-1.8, -1, 4.2),
            new Vector3(0.009,0.009,0.009),
            new Vector3(0,90, 0),
            Arrays.asList(Material.PLASTIC),
            null));
        
        return scene;
    }

    public static Scene getMuseumScene() {
        Scene scene = new Scene();

        // Camera settings
        scene.addCamera(new Vector3(0, 0, -2),
            70,              // Horizontal angle of view
            0.0,             // Aperture size (0 for pinhole camera)
            6.2,             // Focal distance
            1,               // Near clipping plane
            1500,            // Far clipping plane
            0, 0, 0);        // Rotation (x, y, z)

        // Lights
        scene.addAmbientLight(Color.white, 0.2);
        scene.addDirectionalLight(new Vector3(0, 0, 0), Color.white, 1.0, 0, 0);
        scene.addAreaLight(new Vector3(0, 4, 6), YELLOW_LIGHT, 2.0, -180, 0, 0, new double[]{1,1});
        scene.addAreaLight(new Vector3(-3.5, 4, 4), YELLOW_LIGHT, 2.0, -180, 0, 0, new double[]{1,1});
        scene.addAreaLight(new Vector3(3.5, 4, 4), YELLOW_LIGHT, 2.0, -180, 0, 0, new double[]{1,1});
        scene.addAreaLight(new Vector3(0,0,6), YELLOW_LIGHT, 2.0, -135, 0, 0, new double[]{3,1});

        // Meshes
        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 2/pieta.obj",
            Arrays.asList(Color.white),
            new Vector3(0,-2.0,6),
            new Vector3(0.02,0.02,0.02),
            new Vector3(0, 0, 0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "pieta.png", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 2/thinker.obj",
            Arrays.asList(Color.white),
            new Vector3(-3.5,-1.8,4),
            new Vector3(1.4,1.4,1.4),
            new Vector3(0, 135, 0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "thinker.jpg", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 2/venus.obj",
            Arrays.asList(Color.white),
            new Vector3(3.0,-1.8,4),
            new Vector3(0.8,0.8,0.8),
            new Vector3(0, -45, 0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "venus.jpeg", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 2/lastsupper.obj",
            Arrays.asList(Color.white),
            new Vector3(0,0,10),
            new Vector3(0.6,0.6,0.6),
            new Vector3(0,-90,0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "lastsupper.jpg", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.gray),
            new Vector3(0,-1.9,5),
            new Vector3(40,0.1,15),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.white),
            new Vector3(6,-1.6,5),
            new Vector3(0.1,8,6),
            new Vector3(0,0,0),
            Arrays.asList(Material.MIRROR),
            null));
        
        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.white),
            new Vector3(-6,-1.6,5),
            new Vector3(0.1,8,6),
            new Vector3(0,0,0),
            Arrays.asList(Material.MIRROR),
            null));

        
        return scene;
    }

    public static Scene getCornellBoxScene() {
        Scene scene = new Scene();

        // Camera settings
        scene.addCamera(new Vector3(0, 1, 0),
            70,              // Horizontal angle of view
            0.0,             // Aperture size (0 for pinhole camera)
            3.5,             // Focal distance
            1.75,               // Near clipping plane
            1500,            // Far clipping plane
            0, 0, 0);        // Rotation (x, y, z)

        // Lights
        scene.addAmbientLight(Color.white, 0.2);
        scene.addPointLight(new Vector3(0, 1.8, 3), Color.white, 1.0);

        // Meshes
        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 3/knight.obj",
            Arrays.asList(Color.white),
            new Vector3(-1, 0.8, 3.0),
            new Vector3(0.15,0.15,0.15),
            new Vector3(0, 220, 0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 3/knight.obj",
            Arrays.asList(Color.WHITE),
            new Vector3(1, 1.0, 2.0),
            new Vector3(0.18,0.18,0.18),
            new Vector3(0, 120, 0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.white),
            new Vector3(-1.0,0,2.0),
            new Vector3(0.4,0.8,0.4),
            new Vector3(0,25,0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addSphere(0.6, new Vector3(0, 0.0, 3), Color.white, Material.MIRROR, null);

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.blue),
            new Vector3(2,0,3),
            new Vector3(0.1,2,3),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.red),
            new Vector3(-2,0,3),
            new Vector3(0.1,2,3),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.white),
            new Vector3(0,2,3),
            new Vector3(4,0.1,3),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.white),
            new Vector3(0,-0.1,3),
            new Vector3(4,0.1,3),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.yellow),
            new Vector3(0,-0.5,4.5),
            new Vector3(5.5,3,0.1),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            null));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "Cube.obj",
            Arrays.asList(Color.green),
            new Vector3(0,-0.5,1.0),
            new Vector3(5.5,3,0.1),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            null));

        
        return scene;
    }

    public static Scene getHeroMonsterScene() {
        Scene scene = new Scene();

        // Camera settings
        scene.addCamera(new Vector3(0, 0, 0),
            70,              // Horizontal angle of view
            0.09,             // Aperture size (0 for pinhole camera)
            6.0,             // Focal distance
            0.5,               // Near clipping plane
            1500,            // Far clipping plane
            0, 0, 0);        // Rotation (x, y, z)

        // Lights
        scene.addAmbientLight(Color.white, 0.2);
        scene.addPointLight(new Vector3(0, 1.8, 6), Color.white, 2.0);
        scene.addDirectionalLight(new Vector3(0, 1, 2), BROWN, 1.0, 0, 0);

        // Meshes
        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 4/hero.obj",
            Arrays.asList(Color.white),
            new Vector3(-2, 0,6),
            new Vector3(2,2,2),
            new Vector3(0, 90, 0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "hero.png", false)));


        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 4/monster.obj",
            Arrays.asList(Color.WHITE),
            new Vector3(1,-1,6),
            new Vector3(1,1,1),
            new Vector3(0, -90, 0),
            Arrays.asList(Material.SHINY),
            new Texture(PATH_TEXTURES + "monster.png", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 4/asteroid.obj",
            Arrays.asList(Color.black),
            new Vector3(2,5,10),
            new Vector3(1,1,1),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "asteroid.png", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 4/asteroid.obj",
            Arrays.asList(Color.black),
            new Vector3(-8,3,10),
            new Vector3(1,1,1),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "asteroid.png", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 4/asteroid.obj",
            Arrays.asList(Color.black),
            new Vector3(8,8,16),
            new Vector3(1,1,1),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "asteroid.png", false)));

        scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 4/asteroid.obj",
            Arrays.asList(Color.black),
            new Vector3(0,12,8),
            new Vector3(1,1,1),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "asteroid.png", false)));
        
            scene.addMesh(ObjectReader.ReadObjectFile(
            PATH_MODELS + "/Scene 4/mars.obj",
            Arrays.asList(Color.black),
            new Vector3(0,35,6),
            new Vector3(5,5,5),
            new Vector3(0,0,0),
            Arrays.asList(Material.PLASTIC),
            new Texture(PATH_TEXTURES + "mars.png", false)));

        
        return scene;
    }
}
