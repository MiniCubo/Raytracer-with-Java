package edu.up.isgc.raytracer.Objects.FileReader;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Model.Material.Material;
import edu.up.isgc.raytracer.Objects.Model.Material.Texture;
import edu.up.isgc.raytracer.Objects.Model.Primitives.Triangle;
import edu.up.isgc.raytracer.Objects.Model.Mesh;
import edu.up.isgc.raytracer.Objects.Model.Model3D;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.awt.Color;
import java.io.BufferedReader;

/**
 * Utility class for reading 3D model data from .obj files and converting it into Mesh objects
 * composed of Model3D and Triangle instances. This reader supports vertices, normals,
 * texture coordinates, smoothing groups, and multiple materials.
 */
public class ObjectReader{
    
    /**
     * Parses a .obj file and constructs a Mesh object with all associated Model3D instances.
     *
     * @param pathName  The file path to the .obj file to be read.
     * @param colors    A list of Color objects used to color the triangles.
     * @param centre    The center of the Mesh in world coordinates.
     * @param scale     A Vector3 representing the scale transformation to apply to the models.
     * @param rotation  A Vector3 representing the rotation transformation to apply to the models.
     * @param materials A list of Material objects used for applying material properties to models.
     * @param texture   A Texture object shared by all models in the Mesh.
     * @return          A Mesh object containing parsed geometry and material information from the .obj file.
     */
    public static Mesh ReadObjectFile(String pathName, List<Color> colors, Vector3 centre, Vector3 scale, Vector3 rotation, List<Material> materials, Texture texture) {
        List<Vector3> verticesList = new ArrayList<>();
        List<Vector3> normalsList = new ArrayList<>();
        List<Vector3> textCoordsList = new ArrayList<>();

        List<Triangle> trianglesList = new ArrayList<>();
        List<Model3D> models = new ArrayList<>();

        int currentSmoothingGroup = 0;
        Map<String, Vector3> vertexNormals = new HashMap<>();

        //Boolean used to handle .obj files that have the object ('o') line before the group ('g') line 
        boolean modelConstructed = false;
        int materialIndex = 0;
        
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(pathName))) {
            String lineToRead;
            while ((lineToRead = bufferedReader.readLine()) != null) {
                lineToRead = lineToRead.trim();
                if (lineToRead.isEmpty() || lineToRead.startsWith("#")) continue;
                
                //Lines need to be formatted this way to ensure that the ObjectCases Class can handle the parsing of the coordinates
                String[] parts = lineToRead.split("\\s+");
                if (parts.length < 2) continue;
                
                switch (parts[0]) {
                    case "v":
                        modelConstructed = false;
                        verticesList.add(ObjectCases.getVertex(parts));
                        break;
                    case "vn":
                        normalsList.add(ObjectCases.getVertex(parts));
                        break;
                    case "vt":
                        textCoordsList.add(ObjectCases.getVertex(parts));
                        break;
                    case "s":
                        currentSmoothingGroup = parts[1].equals("off") ? 0 : Integer.parseInt(parts[1]);
                        break;
                    case "o":
                    case "g":
                        if(!modelConstructed && !trianglesList.isEmpty()){
                            if (materialIndex >= materials.size()) {
                                throw new RuntimeException("Not enough materials provided for all models");
                            }
                            Model3D model = new Model3D(centre, trianglesList.toArray(new Triangle[0]), scale, rotation, materials.get(materialIndex), texture);
                            models.add(model);
                            trianglesList.clear();
                            modelConstructed = true;
                            materialIndex++;
                        }
                        break;
                    case "f":
                        /*
                         * Use the ObjectCases object to parse the necessary indexes for the polygon.
                         * It can either be a triangle or a quad
                         */
                        ObjectCases face = new ObjectCases(parts);
                        List<Integer> verticesIndex = face.getVerticesList();
                        List<Integer> normalsIndex = face.getNormalsList();
                        List<Integer> texturesIndex = face.getTexturesList();
                        
                        /*
                         * Read the polygons as the fan system
                         */
                        for (int i = 1; i < verticesIndex.size() - 1; i++) {
                            Vector3[] triVertices = new Vector3[] {
                                verticesList.get(verticesIndex.get(0) - 1),
                                verticesList.get(verticesIndex.get(i) - 1),
                                verticesList.get(verticesIndex.get(i + 1) - 1)
                            };
                            
                            Vector3[] triNormals;

                            int index1,index2,index3;

                            index1 = normalsIndex.get(0) - 1;
                            index2 = normalsIndex.get(i) - 1;
                            index3 = normalsIndex.get(i+1) - 1;

                            /*
                             * Generate the normals based on the smoothing group, if the .obj file does
                             * not store the normal values.
                             */
                            if (!normalsList.isEmpty() && index1 > 0 && index2 > 0 && index3 > 0) {
                                triNormals = new Vector3[] {
                                    normalsList.get(index1),
                                    normalsList.get(index2),
                                    normalsList.get(index3)
                                };
                            }else {
                                triNormals = computeNormals(triVertices, 
                                List.of(verticesIndex.get(0), verticesIndex.get(i), verticesIndex.get(i + 1)), 
                                currentSmoothingGroup, vertexNormals);

                            }

                            index1 = texturesIndex.get(0)-1;
                            index2 = texturesIndex.get(i)-1;
                            index3 = texturesIndex.get(i+1)-1;
                            Vector3[] textsCoords = new Vector3[]{Vector3.ZERO, Vector3.ZERO, Vector3.ZERO};

                            if(index1 > 0 && index2 > 0 && index3 > 0){
                                textsCoords = new Vector3[]{
                                    textCoordsList.get(index1),
                                    textCoordsList.get(index2),
                                    textCoordsList.get(index3)
                                };
                            }
                            
                            if(materialIndex < 0) materialIndex = 0;

                            Triangle triangle = new Triangle(colors.get(materialIndex), triVertices[0], triVertices[1], triVertices[2],
                                                        triNormals[0], triNormals[1], triNormals[2], 
                                                        textsCoords[0],textsCoords[1],textsCoords[2],currentSmoothingGroup, materials.get(materialIndex), texture);
                            
                            trianglesList.add(triangle);
                        }
                        break;
                }
            }

            /*
             * If the .obj file does not use groups or objects, just create a Model3D object
             * with all the triangles
             */
            if(!modelConstructed && !trianglesList.isEmpty()){
                if (materialIndex >= materials.size()) {
                    throw new RuntimeException("Not enough materials provided for all models");
                }
                Model3D model = new Model3D(centre, trianglesList.toArray(new Triangle[0]), scale, rotation, materials.get(materialIndex), texture);
                models.add(model);
                trianglesList.clear();
                modelConstructed = true;
            }

            return new Mesh(centre, models);
        } catch (IOException error) {
            System.err.println(error.getMessage());
            return null;
        }
    }

    /**
     * Computes normals for a triangle, optionally averaging them across a smoothing group.
     *
     * @param vertices         The 3 vertices that form the triangle.
     * @param indices          The corresponding indices of the vertices in the smoothing context.
     * @param smoothingGroup   The smoothing group number; 0 means no smoothing.
     * @param vertexNormals    A map to store or retrieve averaged normals per vertex per smoothing group.
     * @return                 An array of 3 Vector3 normals, one per triangle vertex.
     */
    private static Vector3[] computeNormals(Vector3[] vertices, List<Integer> indices, int smoothingGroup, Map<String, Vector3> vertexNormals) {
    Vector3 faceNormal = Vector3.crossProduct(
        Vector3.substractVector(vertices[1], vertices[0]),
        Vector3.substractVector(vertices[2], vertices[0])
    ).normalize();

    Vector3[] normals = new Vector3[3];
    
    if (smoothingGroup == 0) {
        // No smoothing - use face normals for all vertices
        for (int i = 0; i < 3; i++) {
            normals[i] = faceNormal;
        }
    } else {
        // Smoothing group is active - average normals for shared vertices
        for (int i = 0; i < 3; i++) {
            String key = smoothingGroup + ":" + indices.get(i);
            
            // If vertex already has a normal in this smoothing group, average it
            if (vertexNormals.containsKey(key)) {
                Vector3 existingNormal = vertexNormals.get(key);
                Vector3 averagedNormal = Vector3.sumVector(existingNormal, faceNormal).normalize();
                vertexNormals.put(key, averagedNormal);
                normals[i] = averagedNormal;
            } else {
                // First time seeing this vertex in this smoothing group
                vertexNormals.put(key, faceNormal);
                normals[i] = faceNormal;
            }
        }
    }
    
    return normals;
}
}
