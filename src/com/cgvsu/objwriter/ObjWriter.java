package com.cgvsu.objwriter;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

public class ObjWriter {
    public static String write(Model model) {
        StringBuilder sb = new StringBuilder();

        // Write vertices
        for (Vector3f v : model.vertices) {
            sb.append("v ").append(v.getX()).append(" ").append(v.getY()).append(" ").append(v.getZ()).append("\n");
        }

        // Write texture vertices
        for (Vector2f vt : model.textureVertices) {
            sb.append("vt ").append(vt.getX()).append(" ").append(vt.getY()).append("\n");
        }

        // Write normals
        for (Vector3f vn : model.normals) {
            sb.append("vn ").append(vn.getX()).append(" ").append(vn.getY()).append(" ").append(vn.getZ()).append("\n");
        }

        // Write polygons (faces)
        for (Polygon p : model.polygons) {
            sb.append("f");
            for (int i = 0; i < p.getVertexIndices().size(); i++) {
                int vi = p.getVertexIndices().get(i) + 1;
                int ti = p.getTextureVertexIndices().isEmpty() ? -1 : p.getTextureVertexIndices().get(i) + 1;
                int ni = p.getNormalIndices().isEmpty() ? -1 : p.getNormalIndices().get(i) + 1;

                sb.append(" ").append(vi);
                if (ti >= 0 || ni >= 0) {
                    sb.append("/");
                    if (ti >= 0) {
                        sb.append(ti);
                    }
                    if (ni >= 0) {
                        sb.append("/").append(ni);
                    }
                }
            }
            sb.append("\n");
        }

        return sb.toString();
    }
}