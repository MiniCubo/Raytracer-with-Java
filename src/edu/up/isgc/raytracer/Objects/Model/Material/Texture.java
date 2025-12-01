package edu.up.isgc.raytracer.Objects.Model.Material;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Texture {
    private BufferedImage texture;
    private boolean wrapping;

    /**
     * Constructs a Texture from a given file path.
     * @param path The path to the texture image file.
     * @param wrap Whether to enable UV wrapping (tiling).
     */
    public Texture(String path, boolean wrap){
        try{
            setTexture(ImageIO.read(new File(path)));
            setWrapping(wrap);
        }
        catch(IOException exception){
            System.err.println(exception.getMessage());
        }
    }

    /**
     * Returns the color from the texture at the specified UV coordinates.
     * @param u The horizontal coordinate (0.0 to 1.0).
     * @param v The vertical coordinate (0.0 to 1.0).
     * @return The color at the UV location.
     */
    public Color getUVColor(double u, double v){
        BufferedImage image = getTexture();
        int height = image.getHeight(), width = image.getWidth();

        u = Math.max(0.0, Math.min(1.0, u));
        v = Math.max(0.0, Math.min(1.0, v));
        
        // Convert normalized UV to pixel coordinates
        int x = (int) (width * u);
        int y = (int) (height * (1.0 - v)); // Flip V to match image space

        if(isWrapping()){
            x = x % width;
            y = y % height;
        }
        else{
            x = Math.max(0, Math.min(width - 1, x));
            y = Math.max(0, Math.min(height - 1, y));
        }
        return new Color(image.getRGB(x, y));
    }

    public BufferedImage getTexture() {
        return texture;
    }

    public void setTexture(BufferedImage texture) {
        this.texture = texture;
    }

    public boolean isWrapping() {
        return wrapping;
    }

    public void setWrapping(boolean wrapping) {
        this.wrapping = wrapping;
    }
    
}
