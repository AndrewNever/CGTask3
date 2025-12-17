package com.cgvsu;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objwriter.ObjWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {

    public static void main(String[] args) throws IOException {
        Path fileName = Path.of("../../3DModels/CaracalCube/caracal_cube.obj");
        String fileContent = Files.readString(fileName);

        System.out.println("Loading model ...");
        Model model = ObjReader.read(fileContent);

        System.out.println("Vertices: " + model.vertices.size());
        System.out.println("Texture vertices: " + model.textureVertices.size());
        System.out.println("Normals: " + model.normals.size());
        System.out.println("Polygons: " + model.polygons.size());

        // User input for vertices to delete
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter vertices to delete (1-based, space separated):");
        String line = sc.nextLine();
        String[] nums = line.split("\\s+");
        Set<Integer> deletedVertices = new HashSet<>();
        for (String s : nums) {
            if (!s.trim().isEmpty()) {
                int vertexNum = Integer.parseInt(s.trim());
                if (vertexNum < 1 || vertexNum > model.vertices.size()) {
                    System.out.println("Invalid vertex number: " + vertexNum + ". Skipping.");
                    continue;
                }
                deletedVertices.add(vertexNum - 1); // Convert to 0-based
            }
        }

        if (deletedVertices.isEmpty()) {
            System.out.println("No vertices to delete. Exiting.");
            return;
        }

        // Step 1: Filter polygons - keep only those not using deleted vertices
        ArrayList<Polygon> newPolygons = new ArrayList<>();
        for (Polygon p : model.polygons) {
            boolean toDelete = false;
            for (int v : p.getVertexIndices()) {
                if (deletedVertices.contains(v)) {
                    toDelete = true;
                    break;
                }
            }
            if (!toDelete) {
                newPolygons.add(p);
            }
        }
        model.polygons = newPolygons;

        // Step 2: Filter vertices and create old-to-new index map
        ArrayList<Vector3f> newVertices = new ArrayList<>();
        Map<Integer, Integer> oldToNew = new HashMap<>();
        int newIndex = 0;
        for (int oldIndex = 0; oldIndex < model.vertices.size(); oldIndex++) {
            if (!deletedVertices.contains(oldIndex)) {
                newVertices.add(model.vertices.get(oldIndex));
                oldToNew.put(oldIndex, newIndex++);
            }
        }
        model.vertices = newVertices;

        // Step 3: Update vertex indices in remaining polygons
        for (Polygon p : model.polygons) {
            ArrayList<Integer> updatedIndices = new ArrayList<>();
            for (int old : p.getVertexIndices()) {
                updatedIndices.add(oldToNew.get(old));
            }
            p.setVertexIndices(updatedIndices);
        }

        // Output updated stats
        System.out.println("Updated model:");
        System.out.println("Vertices: " + model.vertices.size());
        System.out.println("Texture vertices: " + model.textureVertices.size());
        System.out.println("Normals: " + model.normals.size());
        System.out.println("Polygons: " + model.polygons.size());

        // Write to new OBJ file
        Path outputPath = Path.of("modified.obj");
        String objContent = ObjWriter.write(model);
        Files.writeString(outputPath, objContent);
        System.out.println("Modified model saved to: " + outputPath.toAbsolutePath());
    }
}