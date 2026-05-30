import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class PathUtil {
    private PathUtil() {
    }

    /**
     * 规范化绝对路径。将包含 . / .. / // 的路径转换为规范形式。
     * 非绝对路径返回 null。
     *
     * /a//b    => /a/b
     * /a/./b   => /a/b
     * /a/b/..  => /a
     * /../../a => /a
     * /a/b/    => /a/b
     * a/b      => null
     */
    public static String normalize(String path) {
        if (path == null || path.isEmpty() || !path.startsWith("/")) {
            return null;
        }

        Deque<String> stack = new ArrayDeque<>();
        String[] tokens = path.split("/");
        for (String token : tokens) {
            if (token.isEmpty() || ".".equals(token)) {
                continue;
            }
            if ("..".equals(token)) {
                if (!stack.isEmpty()) {
                    stack.removeLast();
                }
            } else {
                stack.addLast(token);
            }
        }

        if (stack.isEmpty()) {
            return "/";
        }
        StringBuilder builder = new StringBuilder();
        for (String part : stack) {
            builder.append('/').append(part);
        }
        return builder.toString();
    }

    /**
     * 拆分规范化后的路径为路径组件列表。
     * 根路径 "/" 返回空列表。
     */
    public static List<String> split(String absPath) {
        List<String> parts = new ArrayList<>();
        if (absPath == null || "/".equals(absPath)) {
            return parts;
        }

        String[] tokens = absPath.substring(1).split("/");
        for (String token : tokens) {
            if (!token.isEmpty()) {
                parts.add(token);
            }
        }
        return parts;
    }

    /**
     * 获取规范化路径的最后一个组件名称。
     * 根路径 "/" 返回空字符串。
     */
    public static String getName(String absPath) {
        if (absPath == null || "/".equals(absPath)) {
            return "";
        }

        int lastSlash = absPath.lastIndexOf('/');
        return absPath.substring(lastSlash + 1);
    }

    /**
     * 获取规范化路径的父目录路径。
     * 根路径 "/" 或一级路径返回 "/"。
     */
    public static String getParentPath(String absPath) {
        if (absPath == null || "/".equals(absPath)) {
            return "/";
        }

        int lastSlash = absPath.lastIndexOf('/');
        if (lastSlash <= 0) {
            return "/";
        }

        return absPath.substring(0, lastSlash);
    }
}