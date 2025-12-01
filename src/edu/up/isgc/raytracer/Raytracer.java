package edu.up.isgc.raytracer;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Model.Object3D;
import edu.up.isgc.raytracer.Objects.Model.Scene;
import edu.up.isgc.raytracer.Objects.Model.BVH.BVH;
import edu.up.isgc.raytracer.Objects.Model.Material.CubeMap;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Light.AmbientLight;
import edu.up.isgc.raytracer.Objects.Light.Light;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;
import edu.up.isgc.raytracer.tools.SceneManager;

/**
 * A highly optimized raytracer implementation with multithreading support,
 * advanced lighting effects, and acceleration structures.
 * 
 * <p>This raytracer supports:
 * <ul>
 *   <li>BVH acceleration structure for faster intersection testing</li>
 *   <li>Depth of field effects</li>
 *   <li>Reflection and refraction with Fresnel effects</li>
 *   <li>Soft shadows</li>
 *   <li>Adaptive anti-aliasing</li>
 *   <li>Multithreaded rendering</li>
 *   <li>Skybox environment mapping</li>
 * </ul>
 * 
 * @author Alvaro Samuel Velazquez Ramirez
 * @version 1.0
 */
public class Raytracer {
    private Vector3 origin;

    /** Small value to prevent self-intersection artifacts */
    private static final double EPSILON = 1e-6;
    /** Maximum recursion depth for reflections/refractions */
    private static final int DEPTH_LIMIT = 5;
    /** Number of anti-aliasing samples per pixel */
    private static final int ANTIALIAS_SAMPLES = 2;
    /** Flag to enable/disable BVH acceleration structure */
    private static final boolean USE_BVH = true;
    /** Flag to enable/disable jittered sampling for anti-aliasing */
    private static final boolean USE_JITTER_SAMPLING = true;
    /** Flag to enable/disable adaptive sampling */
    private static final boolean USE_ADAPTIVE_SAMPLING = false;

    /** Output image height in pixels */
    private static final int HEIGHT = 2160;
    /** Output image width in pixels */
    private static final int WIDTH = 3860;
    /** Tile size for multithreaded rendering (optimized for cache) */
    private static final int TILE_SIZE = 64;
    /** Contrast threshold for adaptive sampling */
    private static final double CONTRAST_THRESHOLD = 0.1;
    /** Global Illumination strength */
    private static final double GI_STRENGTH = 0.4;

    private double aspectRatio;
    private Scene scene;
    private BufferedImage image;
    private CubeMap skybox;
    private BVH bvh;
    
    /** Number of available processors for thread pool */
    private final int availableProcessors = Runtime.getRuntime().availableProcessors();
    /** Thread pool for parallel rendering */
    private final ExecutorService executor = Executors.newWorkStealingPool(availableProcessors);

    /**
     * Constructs a new Raytracer instance and initiates the rendering process.
     * The rendered image is automatically saved to "raytracing.png".
     */
    public Raytracer() {
        try {
            System.out.println("Initializing raytracer with " + availableProcessors + " threads");
            setImage(new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB));

            String folder = "4";
            String ext = "jpeg";
            String[] skyboxPaths = {
                "skybox/"+folder+"/right."+ext,   // +X
                "skybox/"+folder+"/left."+ext,    // -X
                "skybox/"+folder+"/top."+ext,     // +Y
                "skybox/"+folder+"/bottom."+ext,  // -Y
                "skybox/"+folder+"/front."+ext,   // +Z
                "skybox/"+folder+"/back."+ext     // -Z
            };
            setSkybox(new CubeMap(skyboxPaths, Color.black));

            createScene();
            rayTrace();

            File newFile = new File("raytracing.png");
            ImageIO.write(this.image, "png", newFile);
            
            executor.shutdown();
        }
        catch(IOException exception) {
            System.err.println("Couldn't read or write the image: " + exception.getMessage());
            exception.printStackTrace();
        }
        finally {
            if (!executor.isShutdown()) {
                executor.shutdownNow();
            }
        }
    }

    /**
     * Initializes the scene by loading from SceneManager and building acceleration structures.
     */
    private void createScene() {
        BufferedImage image = getImage();
        double aspectRatio = (double) image.getWidth() / (double) image.getHeight();
        setAspectRatio(aspectRatio);

        // From SceneManager is selected one of the existing scenes.
        Scene scene = SceneManager.getPicnicScene();
        setScene(scene);
        
        if (USE_BVH) {
            System.out.println("Building BVH acceleration structure...");
            long startTime = System.nanoTime();
            setBVH(scene.createBVH());
            long endTime = System.nanoTime();
            double buildTime = (endTime - startTime) / 1_000_000.0;
            System.out.println("BVH built in " + buildTime + " ms");
        }
    }

    /**
     * Main rendering method that divides the image into tiles and processes them in parallel.
     */
    private void rayTrace() {
        System.out.println("Starting raytracing process...");
        long startTime = System.currentTimeMillis();
        
        BufferedImage image = getImage();
        int aliasTiles = (int)Math.sqrt(ANTIALIAS_SAMPLES);
        
        int numTilesX = (image.getWidth() + TILE_SIZE - 1) / TILE_SIZE;
        int numTilesY = (image.getHeight() + TILE_SIZE - 1) / TILE_SIZE;
        int totalTiles = numTilesX * numTilesY;
        AtomicInteger tilesCompleted = new AtomicInteger(0);
        
        List<Future<?>> futures = new ArrayList<>();
        
        // Pre-compute camera values for efficiency
        Camera cam = getScene().getCamera();
        Vector3 camOrigin = cam.getOrigin();
        Vector3 camForward = cam.getForward();
        Vector3 camRight = cam.getRight();
        Vector3 camUp = cam.getUp();
        double hAngle = cam.gethAngle();
        double tanFov = Math.tan(Math.toRadians(hAngle) / 2.0);
        double aspectRatio = getAspectRatio();
        double focalDistance = cam.getFocalDistance();
        double apertureSize = cam.getApertureSize();
        double nearDistance = cam.getNearDistance();
        double farDistance = cam.getFarDistance();
        
        for (int tileY = 0; tileY < image.getHeight(); tileY += TILE_SIZE) {
            for (int tileX = 0; tileX < image.getWidth(); tileX += TILE_SIZE) {
                final int startX = tileX;
                final int startY = tileY;
                final int endX = Math.min(tileX + TILE_SIZE, image.getWidth());
                final int endY = Math.min(tileY + TILE_SIZE, image.getHeight());
                
                futures.add(executor.submit(() -> {
                    ThreadLocalRandom rand = ThreadLocalRandom.current();
                    Color[] tilePixels = new Color[(endX-startX)*(endY-startY)];
                    
                    int idx = 0;
                    for (int y = startY; y < endY; y++) {
                        for (int x = startX; x < endX; x++) {
                            if (USE_ADAPTIVE_SAMPLING) {
                                tilePixels[idx++] = renderAdaptivePixel(
                                    x, y, aliasTiles, rand,
                                    camOrigin, camForward, camRight, camUp, 
                                    tanFov, aspectRatio, focalDistance, apertureSize,
                                    nearDistance, farDistance
                                );
                            } else {
                                tilePixels[idx++] = renderPixel(
                                    x, y, aliasTiles, rand,
                                    camOrigin, camForward, camRight, camUp, 
                                    tanFov, aspectRatio, focalDistance, apertureSize,
                                    nearDistance, farDistance
                                );
                            }
                        }
                    }
                    
                    synchronized(image) {
                        idx = 0;
                        for (int y = startY; y < endY; y++) {
                            for (int x = startX; x < endX; x++) {
                                image.setRGB(x, y, tilePixels[idx++].getRGB());
                            }
                        }
                    }
                    
                    int completedTiles = tilesCompleted.incrementAndGet();
                    System.out.printf("\rTiles: %d/%d (%.2f%%)  ", 
                        completedTiles, totalTiles, (completedTiles * 100.0) / totalTiles);
                }));
            }
        }
        
        // Wait for all tasks to complete
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        long endTime = System.currentTimeMillis();
        double timeInSeconds = (endTime - startTime) / 1000.0;
        System.out.println("\nRendering completed in " + timeInSeconds + " seconds");
    }

    /**
     * Renders a single pixel with anti-aliasing.
     * 
     * @param x The x-coordinate of the pixel
     * @param y The y-coordinate of the pixel
     * @param aliasTiles Number of subpixel samples along each axis
     * @param rand Random number generator for jittered sampling
     * @param camOrigin Camera origin position
     * @param camForward Camera forward vector
     * @param camRight Camera right vector
     * @param camUp Camera up vector
     * @param tanFov Tangent of half the field of view angle
     * @param aspectRatio Image aspect ratio (width/height)
     * @param focalDistance Distance to focal plane
     * @param apertureSize Size of camera aperture
     * @param nearDistance Near clipping plane distance
     * @param farDistance Far clipping plane distance
     * @return The computed color for the pixel
     */
    private Color renderPixel(
            int x, int y, int aliasTiles, Random rand,
            Vector3 camOrigin, Vector3 camForward, Vector3 camRight, Vector3 camUp,
            double tanFov, double aspectRatio, double focalDistance, double apertureSize,
            double nearDistance, double farDistance) {
        
        int red = 0;
        int green = 0;
        int blue = 0;
        int totalSamples = 0;

        for (int i = 0; i < aliasTiles; i++) {
            for (int j = 0; j < aliasTiles; j++) {
                // Apply jittered sampling for better anti-aliasing
                double offsetX = USE_JITTER_SAMPLING ? 
                    (i + rand.nextDouble()) / aliasTiles : 
                    (i + 0.5) / aliasTiles;
                    
                double offsetY = USE_JITTER_SAMPLING ? 
                    (j + rand.nextDouble()) / aliasTiles : 
                    (j + 0.5) / aliasTiles;

                Vector3[] rayValues = calculateRayDirectionDOF(
                    x + offsetX, y + offsetY, rand,
                    camOrigin, camForward, camRight, camUp,
                    tanFov, aspectRatio, focalDistance, apertureSize
                );
                
                Ray ray = new Ray(rayValues[0], rayValues[1]);
                Color color = rayColor(ray, DEPTH_LIMIT, rand, nearDistance, farDistance);

                red += color.getRed();
                green += color.getGreen();
                blue += color.getBlue();
                totalSamples++;
            }
        }
        
        int r = Math.min(255, (int)(red / totalSamples));
        int g = Math.min(255, (int)(green / totalSamples));
        int b = Math.min(255, (int)(blue / totalSamples));

        return new Color(r, g, b);
    }
    
    /**
     * Renders a pixel using adaptive sampling - takes more samples in high-contrast areas.
     * 
     * @param x The x-coordinate of the pixel
     * @param y The y-coordinate of the pixel
     * @param aliasTiles Number of subpixel samples along each axis
     * @param rand Random number generator for jittered sampling
     * @param camOrigin Camera origin position
     * @param camForward Camera forward vector
     * @param camRight Camera right vector
     * @param camUp Camera up vector
     * @param tanFov Tangent of half the field of view angle
     * @param aspectRatio Image aspect ratio (width/height)
     * @param focalDistance Distance to focal plane
     * @param apertureSize Size of camera aperture
     * @param nearDistance Near clipping plane distance
     * @param farDistance Far clipping plane distance
     * @return The computed color for the pixel
     */
    private Color renderAdaptivePixel(
            int x, int y, int aliasTiles, Random rand,
            Vector3 camOrigin, Vector3 camForward, Vector3 camRight, Vector3 camUp,
            double tanFov, double aspectRatio, double focalDistance, double apertureSize,
            double nearDistance, double farDistance) {
        
        // Sample the corners and center of the pixel first
        Color[] cornerSamples = new Color[5];
        Vector3[] rayValues;
        Ray ray;
        
        // Top-left
        rayValues = calculateRayDirectionDOF(
            x, y, rand, camOrigin, camForward, camRight, camUp,
            tanFov, aspectRatio, focalDistance, apertureSize
        );
        ray = new Ray(rayValues[0], rayValues[1]);
        cornerSamples[0] = rayColor(ray, DEPTH_LIMIT, rand, nearDistance, farDistance);
        
        // Top-right
        rayValues = calculateRayDirectionDOF(
            x + 1, y, rand, camOrigin, camForward, camRight, camUp,
            tanFov, aspectRatio, focalDistance, apertureSize
        );
        ray = new Ray(rayValues[0], rayValues[1]);
        cornerSamples[1] = rayColor(ray, DEPTH_LIMIT, rand, nearDistance, farDistance);
        
        // Bottom-left
        rayValues = calculateRayDirectionDOF(
            x, y + 1, rand, camOrigin, camForward, camRight, camUp,
            tanFov, aspectRatio, focalDistance, apertureSize
        );
        ray = new Ray(rayValues[0], rayValues[1]);
        cornerSamples[2] = rayColor(ray, DEPTH_LIMIT, rand, nearDistance, farDistance);
        
        // Bottom-right
        rayValues = calculateRayDirectionDOF(
            x + 1, y + 1, rand, camOrigin, camForward, camRight, camUp,
            tanFov, aspectRatio, focalDistance, apertureSize
        );
        ray = new Ray(rayValues[0], rayValues[1]);
        cornerSamples[3] = rayColor(ray, DEPTH_LIMIT, rand, nearDistance, farDistance);
        
        // Center
        rayValues = calculateRayDirectionDOF(
            x + 0.5, y + 0.5, rand, camOrigin, camForward, camRight, camUp,
            tanFov, aspectRatio, focalDistance, apertureSize
        );
        ray = new Ray(rayValues[0], rayValues[1]);
        cornerSamples[4] = rayColor(ray, DEPTH_LIMIT, rand, nearDistance, farDistance);
        
        // Check contrast to determine if more samples are needed
        boolean needsMoreSamples = false;
        for (int i = 0; i < 4 && !needsMoreSamples; i++) {
            for (int j = i + 1; j < 5 && !needsMoreSamples; j++) {
                double contrast = colorContrast(cornerSamples[i], cornerSamples[j]);
                if (contrast > CONTRAST_THRESHOLD) {
                    needsMoreSamples = true;
                }
            }
        }
        
        // If low contrast, average the corner samples
        if (!needsMoreSamples) {
            int red = 0, green = 0, blue = 0;
            for (Color sample : cornerSamples) {
                red += sample.getRed();
                green += sample.getGreen();
                blue += sample.getBlue();
            }
            return new Color(
                Math.min(255, red / 5),
                Math.min(255, green / 5),
                Math.min(255, blue / 5)
            );
        }
        
        // If high contrast, perform full sampling
        return renderPixel(
            x, y, aliasTiles, rand,
            camOrigin, camForward, camRight, camUp,
            tanFov, aspectRatio, focalDistance, apertureSize,
            nearDistance, farDistance
        );
    }
    
    /**
     * Calculates the contrast between two colors based on luminance.
     * 
     * @param c1 First color
     * @param c2 Second color
     * @return The absolute difference in luminance between the colors
     */
    private double colorContrast(Color c1, Color c2) {
        double r1 = c1.getRed() / 255.0;
        double g1 = c1.getGreen() / 255.0;
        double b1 = c1.getBlue() / 255.0;
        
        double r2 = c2.getRed() / 255.0;
        double g2 = c2.getGreen() / 255.0;
        double b2 = c2.getBlue() / 255.0;
        
        // Calculate luminance (roughly)
        double lum1 = 0.299 * r1 + 0.587 * g1 + 0.114 * b1;
        double lum2 = 0.299 * r2 + 0.587 * g2 + 0.114 * b2;
        
        // Return absolute difference in luminance
        return Math.abs(lum1 - lum2);
    }
    
    /**
     * Finds the nearest intersection between a ray and a list of objects.
     * Now supports inner face filtering and distance constraints consistently.
     * 
     * @param ray The ray to test for intersections
     * @param objectList List of objects to test against (used when BVH is disabled)
     * @param nearDistance Minimum valid intersection distance
     * @param farDistance Maximum valid intersection distance
     * @param allowInnerFaces Whether to allow intersections with inner faces
     * @return The nearest valid intersection, or null if none found
     */
    private Intersection findNearestIntersection(Ray ray, List<Object3D> objectList, 
                                            double nearDistance, double farDistance, 
                                            boolean allowInnerFaces) {
        Intersection nearCollision = null;
        
        for (Object3D obj : objectList) {
            Intersection collision = obj.getIntersection(ray, EPSILON);
            if (collision != null && 
                collision.getDistance() >= nearDistance && 
                collision.getDistance() <= farDistance &&
                (allowInnerFaces || !collision.isInnerFace())) {
                
                if (nearCollision == null || collision.getDistance() < nearCollision.getDistance()) {
                    nearCollision = collision;
                }
            }
        }
        
        return nearCollision;
    }

    /**
     * Calculates ray direction with depth of field effects.
     * 
     * @param i The x-coordinate in image space
     * @param j The y-coordinate in image space
     * @param rand Random number generator for DOF sampling
     * @param camOrigin Camera origin position
     * @param camForward Camera forward vector
     * @param camRight Camera right vector
     * @param camUp Camera up vector
     * @param tanFov Tangent of half the field of view angle
     * @param aspectRatio Image aspect ratio (width/height)
     * @param focalDistance Distance to focal plane
     * @param apertureSize Size of camera aperture
     * @return Array containing [ray origin, ray direction]
     */
    private Vector3[] calculateRayDirectionDOF(
            double i, double j, Random rand,
            Vector3 camOrigin, Vector3 camForward, Vector3 camRight, Vector3 camUp,
            double tanFov, double aspectRatio, double focalDistance, double apertureSize) {
        
        double ndcX = i / getImage().getWidth();  
        double ndcY = j / getImage().getHeight(); 
        
        double screenX = (2.0 * ndcX) - 1.0;
        double screenY = 1.0 - (2.0 * ndcY); 
        
        // Calculate ray direction through the pixel
        Vector3 pixelPosition = Vector3.sumVector(camForward, Vector3.scalarMultiplication(camRight, screenX * tanFov * aspectRatio));
        Vector3 pixelDirection = Vector3.sumVector(pixelPosition, Vector3.scalarMultiplication(camUp, screenY * tanFov)).normalize();

        // If no depth of field, return a simple ray
        if (apertureSize <= 0) {
            return new Vector3[]{camOrigin, pixelDirection};
        }

        // Apply depth of field effect
        Vector3 focalPoint = Vector3.sumVector(camOrigin, Vector3.scalarMultiplication(pixelDirection, focalDistance));

        // Sample a point on the lens
        double r = apertureSize * Math.sqrt(rand.nextDouble());
        double theta = 2 * Math.PI * rand.nextDouble();
        double lensX = r * Math.cos(theta);
        double lensY = r * Math.sin(theta);
        
        Vector3 lensPoint = Vector3.sumVector(
            camOrigin,
            Vector3.sumVector(
                Vector3.scalarMultiplication(camRight, lensX),
                Vector3.scalarMultiplication(camUp, lensY)
            )
        );
        
        return new Vector3[]{lensPoint, Vector3.substractVector(focalPoint, lensPoint).normalize()};
    }

    /**
     * Computes the color for a given ray by testing intersections with scene objects.
     * Updated to properly handle BVH intersections with distance constraints and inner faces.
     * 
     * @param ray The ray to trace
     * @param depth Current recursion depth (for reflections/refractions)
     * @param rand Random number generator
     * @param nearDistance Near clipping plane distance
     * @param farDistance Far clipping plane distance
     * @param allowInnerFaces Whether to allow intersections with inner faces (for refraction)
     * @return The computed color for the ray
     */
    private Color rayColor(Ray ray, int depth, Random rand, double nearDistance, double farDistance, boolean allowInnerFaces) {
        if (depth < 0) return Color.black;
        
        Intersection nearCollision;
        if (USE_BVH) {
            nearCollision = getBVH().getIntersection(ray, EPSILON, nearDistance, farDistance, allowInnerFaces);
        } else {
            List<Object3D> objectList = getScene().getObjectsList();
            nearCollision = findNearestIntersection(ray, objectList, nearDistance, farDistance, allowInnerFaces);
        }
        
        if (nearCollision == null) {
            return getSkybox().sample(ray.getDirection());
        }
        
        return calculateColor(nearCollision.getColor(), nearCollision, depth, rand);
    }

    /**
     * Overloaded method for backward compatibility - defaults to not allowing inner faces.
     */
    private Color rayColor(Ray ray, int depth, Random rand, double nearDistance, double farDistance) {
        return rayColor(ray, depth, rand, nearDistance, farDistance, false);
    }

    /**
     * Enhanced method to calculate the final color at an intersection point.
     */
    private Color calculateColor(Color oC, Intersection intersection, int depth, Random rand) {
        if (depth <= 0) {
            return Color.BLACK;
        }
        
        Scene scene = getScene();
        Camera camera = scene.getCamera();
        ArrayList<Light> lights = scene.getLightList();

        Vector3 collision = intersection.getCollisionVector();
        Vector3 normal = intersection.getNormalVector();
        Vector3 cameraDirection = Vector3.substractVector(camera.getOrigin(), collision).normalize();

        Material material = intersection.getMaterial();
        double shininessCoeficient = material.getShininess();

        Vector3 finalColor = Vector3.ZERO;
        Vector3 biasCollision = Vector3.sumVector(collision, Vector3.scalarMultiplication(normal, EPSILON));

        // Light calculation (unchanged)
        for (Light light : lights) {
            Color lC = light.getColorLight();
            double intensity = light.getLightIntensity() / light.getDistance(biasCollision);

            Vector3 objectColor = new Vector3(oC.getRed() / 255.0, oC.getGreen() / 255.0, oC.getBlue() / 255.0);
            Vector3 lightColor = new Vector3(lC.getRed() / 255.0, lC.getGreen() / 255.0, lC.getBlue() / 255.0);

            if (light instanceof AmbientLight) {
                finalColor = Vector3.sumVector(finalColor, 
                    Vector3.multiply(objectColor, Vector3.scalarMultiplication(lightColor, intensity * material.getDiffuseCoefficient())));
                continue;
            }
            
            Vector3 lightDirection = light.getLightDirection(collision);
            if (lightDirection != null) {
                lightDirection = Vector3.scalarMultiplication(lightDirection, -1);
                if (!shadowIntersection(biasCollision, lightDirection, light)) {
                    double diffuse = Math.max(0, Vector3.dotProduct(lightDirection, normal));
                    diffuse = Math.min(1, diffuse);

                    Vector3 h = Vector3.sumVector(lightDirection, cameraDirection).normalize();
                    double shininess = Math.max(0, Vector3.dotProduct(h, normal));
                    shininess = Math.min(1, Math.pow(shininess, shininessCoeficient)); 

                    finalColor = Vector3.sumVector(finalColor, 
                        Vector3.multiply(objectColor, Vector3.scalarMultiplication(lightColor, diffuse * intensity * material.getDiffuseCoefficient())));
                    finalColor = Vector3.sumVector(finalColor, 
                        Vector3.scalarMultiplication(lightColor, shininess * material.getSpecularCoefficient()));
                }
            }
        }

        // Reflection calculation
        Color specularReflectionColor = Color.BLACK;
        if (material.getReflectionCoefficient() > 0 && depth > 0) {
            specularReflectionColor = specularReflection(
                biasCollision,
                normal,
                Vector3.scalarMultiplication(cameraDirection, -1),
                depth, rand
            );
        }

        // Refraction calculation
        Color refractedColor = Color.black;
        if (material.getTransparency() > 0 && depth > 0) {
            refractedColor = calculateRefraction(intersection, material, depth, rand);
        }

        // Fresnel effect - calculate reflectivity based on viewing angle
        double reflectionStrength = material.calculateFresnel(cameraDirection, normal);
        double refractionStrength = (1 - reflectionStrength) * material.getTransparency();

        // Combine reflection, refraction, and diffuse components
        Vector3 specularColor = new Vector3(
            specularReflectionColor.getRed() / 255.0, 
            specularReflectionColor.getGreen() / 255.0, 
            specularReflectionColor.getBlue() / 255.0
        );
        specularColor = Vector3.scalarMultiplication(specularColor, reflectionStrength);
        
        Vector3 refractionColor = new Vector3(
            refractedColor.getRed() / 255.0, 
            refractedColor.getGreen() / 255.0, 
            refractedColor.getBlue() / 255.0
        );
        refractionColor = Vector3.scalarMultiplication(refractionColor, refractionStrength);

        finalColor = Vector3.scalarMultiplication(finalColor, (1 - reflectionStrength) * (1 - material.getTransparency()));
        finalColor = Vector3.sumVector(finalColor, Vector3.sumVector(specularColor, refractionColor));

        if (depth > 0) {
            Color nextColor = rayColor(Ray.randomRay(intersection, rand), depth - 1, rand, 
                                    getScene().getCamera().getNearDistance(), 
                                    getScene().getCamera().getFarDistance(),
                                    false);
            
            double diffuseStrength = material.getDiffuseCoefficient() * GI_STRENGTH;
            finalColor.setX(finalColor.getX() + (nextColor.getRed() / 255.0) * diffuseStrength);
            finalColor.setY(finalColor.getY() + (nextColor.getGreen() / 255.0) * diffuseStrength);
            finalColor.setZ(finalColor.getZ() + (nextColor.getBlue() / 255.0) * diffuseStrength);
        }

        // Clamp final color values
        double finalRed = Math.max(0, Math.min(1, finalColor.getX()));
        double finalGreen = Math.max(0, Math.min(1, finalColor.getY()));
        double finalBlue = Math.max(0, Math.min(1, finalColor.getZ()));

        return new Color((float)finalRed, (float)finalGreen, (float)finalBlue);
    }

    /**
     * Tests if a point is in shadow from a light source.
     * Updated to use the new intersection method with proper distance handling.
     * 
     * @param collision The point to test
     * @param lightDirection Direction to the light source
     * @param light The light source
     * @return true if the point is in shadow, false otherwise
     */
    private boolean shadowIntersection(Vector3 collision, Vector3 lightDirection, Light light){
        if(light == null) return true;

        double lightDistance = Vector3.substractVector(collision, light.getCentre()).magnitude();
        double shadowFactor = 1.0;
        
        Ray ray = new Ray(collision, lightDirection);
        
        if (USE_BVH) {
            // Use BVH for shadow ray testing
            Intersection coll = getBVH().getIntersection(ray, EPSILON, EPSILON, lightDistance, true);
            while (coll != null && coll.getDistance() > EPSILON && coll.getDistance() < lightDistance) {
                Material mat = coll.getMaterial();
                shadowFactor *= mat.getTransparency();
                
                if (shadowFactor < 0.01) return true;
                
                // Continue ray from intersection point to check for more objects
                Vector3 newOrigin = Vector3.sumVector(coll.getCollisionVector(), 
                                                    Vector3.scalarMultiplication(lightDirection, EPSILON));
                ray = new Ray(newOrigin, lightDirection);
                double remainingDistance = lightDistance - coll.getDistance();
                coll = getBVH().getIntersection(ray, EPSILON, EPSILON, remainingDistance, true);
            }
        } else {
            // Original implementation for non-BVH
            Scene scene = getScene();
            ArrayList<Object3D> objectList = scene.getObjectsList();
            
            for(int i=0; i<objectList.size(); i++){
                Object3D obj = objectList.get(i);
                Intersection coll = obj.getIntersection(ray, EPSILON);
                if(coll != null && coll.getDistance() > EPSILON && coll.getDistance() < lightDistance){
                    Material mat = coll.getMaterial();
                    shadowFactor *= mat.getTransparency();

                    if(shadowFactor < 0.01) return true;
                }
            }
        }
        
        return shadowFactor < 0.2;
    }

    /**
     * Calculates specular reflection color by tracing a reflected ray.
     * Updated to use the new rayColor method.
     * 
     * @param collision The point of collision
     * @param normal The surface normal at collision point
     * @param direction The incoming ray direction
     * @param depth Current recursion depth
     * @param rand Random number generator
     * @return The color of the reflected ray
     */
    private Color specularReflection(Vector3 collision, Vector3 normal, Vector3 direction, int depth, Random rand) {
        Vector3 reflectionDirection = calculateReflection(direction, normal);
        Ray reflectionRay = new Ray(collision, reflectionDirection);
        
        return rayColor(reflectionRay, depth - 1, rand, 
                    Double.NEGATIVE_INFINITY, 
                    Double.POSITIVE_INFINITY,
                    false); 
    }


    /**
     * Calculates reflection vector using the law of reflection.
     * 
     * @param direction The incoming ray direction
     * @param normal The surface normal
     * @return The reflected direction vector
     */
    private Vector3 calculateReflection(Vector3 direction, Vector3 normal) {
        double dot = Vector3.dotProduct(direction, normal);
        return Vector3.substractVector(
            direction, 
            Vector3.scalarMultiplication(normal, 2 * dot)
        ).normalize();
    }

    /**
     * Calculates refraction color by tracing a refracted ray using Snell's law.
     * Updated to properly handle BVH intersections and inner faces.
     * 
     * @param intersection The intersection information
     * @param material The material properties
     * @param depth Current recursion depth
     * @param rand Random number generator
     * @return The color of the refracted ray
     */
    private Color calculateRefraction(Intersection intersection, Material material, int depth, Random rand) {
        Vector3 collision = intersection.getCollisionVector();
        Vector3 normal = intersection.getNormalVector().normalize();
        Vector3 direction = intersection.getRay().getDirection().normalize();
        
        // Determine if we're entering or exiting the material
        boolean entering = Vector3.dotProduct(normal, direction) < 0;
        
        // Set up refractive indices
        double n1, n2;
        Vector3 n = normal;
        
        if (entering) {
            // Ray entering the material (air -> material)
            n1 = 1.0;  // air
            n2 = material.getRefractiveIndex();
        } else {
            // Ray exiting the material (material -> air)
            n1 = material.getRefractiveIndex();
            n2 = 1.0;  // air
            n = Vector3.scalarMultiplication(normal, -1.0);  // flip normal
        }
        
        double eta = n1 / n2;
        
        // Calculate cosine of incident angle
        double cosI = -Vector3.dotProduct(n, direction);
        
        // Calculate discriminant for Snell's law
        double discriminant = 1.0 - eta * eta * (1.0 - cosI * cosI);
        
        // Check for total internal reflection
        if (discriminant < 0.0) {
            // Total internal reflection - use reflection instead
            return specularReflection(collision, normal, direction, depth, rand);
        }
        
        // Calculate refracted direction using Snell's law
        double cosT = Math.sqrt(discriminant);
        
        Vector3 refractedDir = Vector3.sumVector(
            Vector3.scalarMultiplication(direction, eta),
            Vector3.scalarMultiplication(n, eta * cosI - cosT)
        ).normalize();
        
        // Bias the ray origin to prevent self-intersection
        // Use a smaller bias for refraction to avoid missing thin objects
        Vector3 biasVector = Vector3.scalarMultiplication(refractedDir, EPSILON * 0.1);
        Vector3 biasedCollision = Vector3.sumVector(collision, biasVector);
        
        Ray refractedRay = new Ray(biasedCollision, refractedDir);
        
        // Allow inner faces for refraction rays since we need to hit the back faces of objects
        return rayColor(refractedRay, depth - 1, rand, 
                    Double.NEGATIVE_INFINITY, 
                    Double.POSITIVE_INFINITY,
                    true); // Allow inner faces for refraction
    }

    public Vector3 getOrigin() {
        return origin;
    }

    public void setOrigin(Vector3 origin) {
        this.origin = origin;
    }

    public Scene getScene() {
        return scene;
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public double getAspectRatio() {
        return aspectRatio;
    }

    public void setAspectRatio(double aspectRatio) {
        this.aspectRatio = aspectRatio;
    }

    public CubeMap getSkybox() {
        return skybox;
    }

    public void setSkybox(CubeMap skybox) {
        this.skybox = skybox;
    }

    private void setBVH(BVH bvh){
        this.bvh = bvh;
    }

    private BVH getBVH(){
        return this.bvh;
    }
}