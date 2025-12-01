package edu.up.isgc.raytracer.Objects.FileReader;

import java.util.List;
import java.util.ArrayList;

import edu.up.isgc.raytracer.Objects.Vector3;

/**
 * Class to handle the vertices and faces of a 3D object.
 * For the polygons, stores its necessary indexes in 3 private List<Integer>.
 * @param args Indices of the vertices, normals and textures.
 *
 */

public class ObjectCases {
    /**
     * Handles the indices of vertices, textures, and normals for a face (typically a triangle) in a 3D object.
     * The class extracts and stores these indices in three internal lists: {@code verticesList}, {@code texturesList},
     * and {@code normalsList}, based on the parsed face data provided from a .obj file format.
     */
    private List<Integer> verticesList = new ArrayList<Integer>();
    private List<Integer> texturesList = new ArrayList<Integer>();
    private List<Integer> normalsList = new ArrayList<Integer>();

    /**
     * Constructs an ObjectCases instance by parsing the given face data.
     * 
     * @param args The array of strings representing the face indices (e.g., "1/2/3").
     */

    ObjectCases(String[] args){
        defineTriangle(args);
    }

    /**
     * Method to obtain the vertices, textures and normals coordinates.
     * Currently handles 3 or 2 coordinate system, to handle specials cases of the UV texture coordinates
     * @param args The line containing the indexes, sent as a string list separated by spaces
     * @return Vector3 class with the coordinates in the x, y, and z values
     */
    public static Vector3 getVertex(String[] args){
        double x,y,z;
        if(args.length == 4){
            x = Double.parseDouble(args[1]);
            y = Double.parseDouble(args[2]);
            z = Double.parseDouble(args[3]);
        }
        else{
            x = Double.parseDouble(args[1]);
            y = Double.parseDouble(args[2]);
            z = 0;
        }
        
        return new Vector3(x, y, z);
    }

    /**
     * Stores the indexes of the vertices, texture and normal coordinates.
     * 
     * @param args String list with the coordinates separated by spaces
     */
    private void defineTriangle(String[] args){
        for (String arg : args) {
            if(arg.contains("/")){
                String[] parameters = arg.split("/");
                String[] result = new String[3];
                for (int i = 0; i < 3; i++) {
                    result[i] = (i < parameters.length) ? parameters[i] : "";
                }
                addLineParams(result[0], result[1], result[2]);
            }
        }
    }

    /*
     * Method to add the indexes to the lists.
     * Handles cases where there is no index, setting to default value -1.
     */
    private void addLineParams(String indexVertex, String indexTexture, String indexNormal){
        this.verticesList.add(!indexVertex.equals("")? Integer.parseInt(indexVertex)  : -1);
        this.texturesList.add(!indexTexture.equals("") ? Integer.parseInt(indexTexture)  : -1);
        this.normalsList.add(!indexNormal.equals("") ? Integer.parseInt(indexNormal)  : -1);
    }

    public List<Integer> getVerticesList() {
        return verticesList;
    }

    public List<Integer> getTexturesList() {
        return texturesList;
    }

    public List<Integer> getNormalsList() {
        return normalsList;
    }

}
