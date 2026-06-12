package casello;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Handles saving and loading cloud metadata to/from casello_images/casello_data.json
 * Uses hand-rolled JSON (no external libraries needed).
 */
public class CloudStorage {

    public static final String IMAGES_DIR = "casello_images";
    private static final String DATA_FILE  = IMAGES_DIR + File.separator + "casello_data.json";

    /** One record per cloud. */
    public static class CloudRecord {
        public String description;
        public String imagePath;   // relative or absolute
    }

    // ------------------------------------------------------------------ save

    public static void save(List<CloudData> clouds) {
        new File(IMAGES_DIR).mkdirs();
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < clouds.size(); i++) {
            CloudData c = clouds.get(i);
            sb.append("  {\n");
            sb.append("    \"description\": ").append(jsonString(c.getDescription())).append(",\n");
            sb.append("    \"imagePath\": ").append(jsonString(c.getImagePath())).append("\n");
            sb.append("  }");
            if (i < clouds.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]\n");
        try {
            Files.write(Paths.get(DATA_FILE), sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("CloudStorage: cannot save — " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ load

    public static List<CloudRecord> load() {
        List<CloudRecord> result = new ArrayList<>();
        File f = new File(DATA_FILE);
        if (!f.exists()) return result;

        try {
            String json = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
            // Parse the array manually: extract objects between { }
            int pos = 0;
            while ((pos = json.indexOf('{', pos)) != -1) {
                int end = json.indexOf('}', pos);
                if (end == -1) break;
                String obj = json.substring(pos + 1, end);
                CloudRecord rec = new CloudRecord();
                rec.description = extractString(obj, "description");
                rec.imagePath   = extractString(obj, "imagePath");
                if (rec.description != null) result.add(rec);
                pos = end + 1;
            }
        } catch (Exception e) {
            System.err.println("CloudStorage: cannot load — " + e.getMessage());
        }
        return result;
    }

    /** Load a BufferedImage from the stored path (handles null/missing). */
    public static BufferedImage loadImage(String path) {
        if (path == null || path.equals("null")) return null;
        try {
            File f = new File(path);
            if (!f.exists()) return null;
            return ImageIO.read(f);
        } catch (Exception e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ helpers

    private static String jsonString(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    /** Extract the value of a JSON key from a flat object string (no nesting). */
    private static String extractString(String obj, String key) {
        String search = "\"" + key + "\"";
        int ki = obj.indexOf(search);
        if (ki == -1) return null;
        int colon = obj.indexOf(':', ki + search.length());
        if (colon == -1) return null;
        int start = obj.indexOf('"', colon + 1);
        if (start == -1) {
            // could be null literal
            String rest = obj.substring(colon + 1).trim();
            if (rest.startsWith("null")) return null;
            return null;
        }
        // find closing quote (handle \")
        int end = start + 1;
        while (end < obj.length()) {
            char ch = obj.charAt(end);
            if (ch == '\\') { end += 2; continue; }
            if (ch == '"')  break;
            end++;
        }
        return obj.substring(start + 1, end)
                  .replace("\\\"", "\"")
                  .replace("\\\\", "\\")
                  .replace("\\n", "\n");
    }
}
