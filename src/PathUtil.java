import java.util.ArrayList;
import java.util.List;

public class PathUtil {
    private PathUtil() {
    }

    public static List<String> split(String absPath) {
        List<String> parts = new ArrayList<>();
        if (absPath == null || absPath.isEmpty() || "/".equals(absPath)) {
            return parts;
        }

        String[] tokens = absPath.split("/");
        for (String token : tokens) {
            if (!token.isEmpty()) {
                parts.add(token);
            }
        }
        return parts;
    }

    public static String getName(String absPath) {
        if (absPath == null || absPath.isEmpty() || "/".equals(absPath)) {
            return "";
        }

        List<String> parts = split(absPath);
        return parts.isEmpty() ? "" : parts.get(parts.size() - 1);
    }

    public static String getParentPath(String absPath) {
        if (absPath == null || absPath.isEmpty() || "/".equals(absPath)) {
            return "/";
        }

        int lastSlash = absPath.lastIndexOf('/');
        if (lastSlash <= 0) {
            return "/";
        }
        return absPath.substring(0, lastSlash);
    }
}