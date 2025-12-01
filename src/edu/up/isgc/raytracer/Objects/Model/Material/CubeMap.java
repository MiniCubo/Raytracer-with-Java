package edu.up.isgc.raytracer.Objects.Model.Material;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

import edu.up.isgc.raytracer.Objects.Vector3;

/**
 * Represents a cube map texture for environment mapping.
 * The cube map consists of six square images representing faces of a cube:
 * +X, -X, +Y, -Y, +Z, -Z.
 * Provides a method to sample a color based on a 3D direction vector.
 */
public class CubeMap {
    private BufferedImage[] faces = new BufferedImage[6];
    private Color safeBackColor;
    private boolean imageBackground = false;
    // Order: +X, -X, +Y, -Y, +Z, -Z
    
    /**
     * Constructs a CubeMap from an array of 6 image file paths.
     * If images are loaded successfully, sets imageBackground to true.
     *
     * @param facePaths Array of file paths for the 6 cube faces.
     * @param color Fallback background color if images are not used.
     * @throws IOException If any of the face images cannot be loaded.
     */
    public CubeMap(String[] facePaths, Color color) throws IOException {
        if(facePaths != null && facePaths.length == 6){
            setImageBackground(true);
            for (int i = 0; i < 6; i++) {
                faces[i] = ImageIO.read(new File(facePaths[i]));
            }
        }
        setSafeBackColor(color);
    }
    
    /**
     * Samples the cube map in the direction of a 3D vector.
     * Uses the major axis direction to determine which cube face to sample.
     * If image background is disabled, returns the safeBackColor instead.
     *
     * @param direction The 3D vector direction to sample from.
     * @return The sampled Color from the cube map, or the safeBackColor if no image background.
     */
    public Color sample(Vector3 direction) {
        if(!isImageBackground()) return getSafeBackColor();

        double absX = Math.abs(direction.getX());
        double absY = Math.abs(direction.getY());
        double absZ = Math.abs(direction.getZ());
        
        int faceIndex;
        double u, v;
        double maxAxis;

        // Determine which face to sample from based on the dominant axis
        if (absX >= absY && absX >= absZ) { // X major axis
            maxAxis = absX;
            if (direction.getX() > 0) { // +X face
                faceIndex = 0;
                u = -direction.getZ();
                v = -direction.getY();
            } else { // -X face
                faceIndex = 1;
                u = direction.getZ();
                v = -direction.getY();
            }
        } else if (absY >= absX && absY >= absZ) { // Y major axis
            maxAxis = absY;
            if (direction.getY() > 0) { // +Y face
                faceIndex = 2;
                u = direction.getX();
                v = direction.getZ();
            } else { // -Y face
                faceIndex = 3;
                u = direction.getX();
                v = -direction.getZ();
            }
        } else { // Z major axis
            maxAxis = absZ;
            if (direction.getZ() > 0) { // +Z face
                faceIndex = 4;
                u = direction.getX();
                v = -direction.getY();
            } else { // -Z face
                faceIndex = 5;
                u = -direction.getX();
                v = -direction.getY();
            }
        }
        
        // Normalize u and v to [0,1] texture coordinates
        u = 0.5 * (u / maxAxis + 1.0);
        v = 0.5 * (v / maxAxis + 1.0);
        
        return sampleFace(faceIndex, u, v);
    }
    
    /**
     * Samples the color from a single face of the cube map at given UV coordinates.
     *
     * @param faceIndex Index of the cube face (0 to 5).
     * @param u Horizontal texture coordinate [0,1].
     * @param v Vertical texture coordinate [0,1].
     * @return The color sampled from the face image.
     */
    private Color sampleFace(int faceIndex, double u, double v) {
        BufferedImage face = faces[faceIndex];
        int width = face.getWidth();
        int height = face.getHeight();
        
        // Convert normalized UV to pixel coordinates, clamping to valid range
        int x = (int) (u * (width - 1));
        int y = (int) (v * (height - 1));

        x = Math.max(0, Math.min(width - 1, x));
        y = Math.max(0, Math.min(height - 1, y));
        
        return new Color(face.getRGB(x, y));
    }

    public BufferedImage[] getFaces() {
        return faces;
    }

    public void setFaces(BufferedImage[] faces) {
        this.faces = faces;
    }

    public Color getSafeBackColor() {
        return safeBackColor;
    }

    public void setSafeBackColor(Color safeBackColor) {
        this.safeBackColor = safeBackColor;
    }

    public boolean isImageBackground() {
        return imageBackground;
    }

    public void setImageBackground(boolean imageBackground) {
        this.imageBackground = imageBackground;
    }
}