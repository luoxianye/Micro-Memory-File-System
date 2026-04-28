import java.util.ArrayList;
import java.util.List;

public class PathUtil {
    private PathUtil() {
    }

    public static boolean isValidAbsolutePath(String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }

        if (!path.startsWith("/")) {
            return false;
        }

        if ("/".equals(path)) {
            return true;
        }

        if (path.contains("//")) {
            return false;
        }

        if (path.endsWith("/")) {
            return false;
        }

        String[] tokens = path.substring(1).split("/");
        for (String token : tokens) {
            if (token.isEmpty() || ".".equals(token) || "..".equals(token)) {
                return false;
            }
        }

        return true;
    }

    public static List<String> split(String absPath) {
        List<String> parts = new ArrayList<>();
        if (!isValidAbsolutePath(absPath) || "/".equals(absPath)) {
            return parts;
        }

        String[] tokens = absPath.substring(1).split("/");
        for (String token : tokens) {
            parts.add(token);
        }
        return parts;
    }

    public static String getName(String absPath) {
        if (!isValidAbsolutePath(absPath) || "/".equals(absPath)) {
            return "";
        }

        int lastSlash = absPath.lastIndexOf('/');
        return absPath.substring(lastSlash + 1);
    }

    public static String getParentPath(String absPath) {
        if (!isValidAbsolutePath(absPath) || "/".equals(absPath)) {
            return "/";
        }

        int lastSlash = absPath.lastIndexOf('/');
        if (lastSlash <= 0) {
            return "/";
        }

        return absPath.substring(0, lastSlash);
    }
}