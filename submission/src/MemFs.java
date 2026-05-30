import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class MemFs {
    private final DirectoryNode root;

    public MemFs() {
        this.root = new DirectoryNode("");
    }

    public void mkdir(String absPath) {
        String path = PathUtil.normalize(absPath);
        if (path == null || "/".equals(path)) {
            return;
        }

        DirectoryNode parent = resolveParent(path);
        if (parent == null) {
            return;
        }

        String name = PathUtil.getName(path);
        if (name.isEmpty()) {
            return;
        }

        Node existing = parent.getChild(name);
        if (existing instanceof DirectoryNode) {
            return;
        }

        parent.putChild(new DirectoryNode(name));
    }

    public void touch(String absPath, long size) {
        String path = PathUtil.normalize(absPath);
        if (path == null || "/".equals(path)) {
            return;
        }

        DirectoryNode parent = resolveParent(path);
        if (parent == null) {
            return;
        }

        String name = PathUtil.getName(path);
        if (name.isEmpty()) {
            return;
        }

        parent.putChild(new FileNode(name, size));
    }

    public List<String> ls(String absPath) {
        String path = PathUtil.normalize(absPath);
        if (path == null) {
            return null;
        }

        Node node = resolveEntry(path);
        if (node == null) {
            return null;
        }

        // 链接到文件：显示链接自身名称；链接到目录：跟随并列出目标目录内容
        if (node instanceof LinkNode) {
            Node target = followLink(node);
            if (target instanceof DirectoryNode) {
                List<String> result = new ArrayList<>();
                result.addAll(((DirectoryNode) target).listChildrenNames());
                return result;
            }
            List<String> result = new ArrayList<>();
            result.add(node.getName());
            return result;
        }

        List<String> result = new ArrayList<>();
        if (!node.isDirectory()) {
            result.add(node.getName());
            return result;
        }

        DirectoryNode dir = (DirectoryNode) node;
        result.addAll(dir.listChildrenNames());
        return result;
    }

    public Long info(String absPath) {
        String path = PathUtil.normalize(absPath);
        if (path == null) {
            return null;
        }

        Node node = resolveEntry(path);
        if (node == null) {
            return null;
        }
        return calculateSize(node, identitySet());
    }

    /**
     * 使用对象身份去重统计节点大小。
     * - 链接：不计自身，转而统计目标节点
     * - 文件：首次遇到计入大小，再次遇到计 0
     * - 目录：首次遇到展开子节点，再次遇到计 0
     */
    private long calculateSize(Node node, Set<Node> visited) {
        if (node instanceof LinkNode) {
            return calculateSize(((LinkNode) node).getTarget(), visited);
        }

        if (!visited.add(node)) {
            return 0L;
        }

        if (node instanceof DirectoryNode) {
            long total = 0L;
            for (Node child : ((DirectoryNode) node).listChildren()) {
                total += calculateSize(child, visited);
            }
            return total;
        }

        return node.getSize();
    }

    private Set<Node> identitySet() {
        return Collections.newSetFromMap(new IdentityHashMap<>());
    }

    /**
     * 跟随链接节点，一直追踪到非链接节点为止。
     */
    private Node followLink(Node node) {
        Node current = node;
        while (current instanceof LinkNode) {
            current = ((LinkNode) current).getTarget();
        }
        return current;
    }

    /**
     * 解析路径对应的节点。中间路径组件会跟随链接（如链接到目录），
     * 但最后一层不主动跟随链接，保留链接自身。
     */
    private Node resolveEntry(String normalizedPath) {
        if (normalizedPath == null) {
            return null;
        }

        if ("/".equals(normalizedPath)) {
            return root;
        }

        List<String> parts = PathUtil.split(normalizedPath);
        Node current = root;

        for (int i = 0; i < parts.size(); i++) {
            String part = parts.get(i);
            if (!(current instanceof DirectoryNode)) {
                return null;
            }
            current = ((DirectoryNode) current).getChild(part);
            if (current == null) {
                return null;
            }

            // 中间路径组件：跟随链接到目标（例如链接到目录的场景）
            if (i < parts.size() - 1) {
                current = followLink(current);
            }
        }

        return current;
    }

    /**
     * 解析父目录。如果父目录是链接到目录的链接，会跟随到真实目录。
     */
    private DirectoryNode resolveParent(String normalizedPath) {
        if (normalizedPath == null || "/".equals(normalizedPath)) {
            return null;
        }

        String parentPath = PathUtil.getParentPath(normalizedPath);
        // resolveEntry 对父路径最后一层不跟随，这里需要手动跟随
        Node parent = resolveEntry(parentPath);
        if (parent == null) {
            return null;
        }
        parent = followLink(parent);
        if (parent instanceof DirectoryNode) {
            return (DirectoryNode) parent;
        }
        return null;
    }

    // ======================== LINK ========================

    public void link(String srcAbsPath, String dstAbsPath) {
        String srcPath = PathUtil.normalize(srcAbsPath);
        String dstPath = PathUtil.normalize(dstAbsPath);
        if (srcPath == null || dstPath == null) {
            return;
        }
        // 不能链接到根目录
        if ("/".equals(dstPath)) {
            return;
        }

        Node srcNode = resolveEntry(srcPath);
        if (srcNode == null) {
            return;
        }

        DirectoryNode dstParent = resolveParent(dstPath);
        if (dstParent == null) {
            return;
        }

        String dstName = PathUtil.getName(dstPath);
        if (dstName.isEmpty()) {
            return;
        }

        dstParent.putChild(new LinkNode(dstName, srcNode));
    }

    // ======================== RM ========================

    public void rm(String absPath) {
        String path = PathUtil.normalize(absPath);
        if (path == null || "/".equals(path)) {
            return;
        }

        Node target = resolveEntry(path);
        if (target == null) {
            return;
        }

        DirectoryNode parent = resolveParent(path);
        if (parent == null) {
            return;
        }

        String name = PathUtil.getName(path);
        if (name.isEmpty()) {
            return;
        }

        // 目录只有为空时才能删除
        if (target instanceof DirectoryNode) {
            DirectoryNode dir = (DirectoryNode) target;
            if (!dir.isEmpty()) {
                return;
            }
        }

        parent.removeChild(name);
    }

    // ======================== FIND ========================

    public List<String> find(String absPath, String name) {
        String path = PathUtil.normalize(absPath);
        if (path == null) {
            return null;
        }

        Node start = resolveEntry(path);
        if (start == null) {
            return null;
        }

        List<String> result = new ArrayList<>();
        Set<Node> expandedDirs = identitySet();
        findDfs(start, path, name, result, expandedDirs);
        Collections.sort(result);
        return result;
    }

    /**
     * 深度优先搜索匹配名称的节点。
     * - 链接：检查链接自身名称，若目标为目录则递归展开
     * - 目录：检查自身名称（非根），递归展开子节点（实节点优先）
     * - 文件：仅检查自身名称
     */
    private void findDfs(Node node, String currentPath, String name,
                         List<String> result, Set<Node> expandedDirs) {
        if (node instanceof LinkNode) {
            LinkNode link = (LinkNode) node;
            // 检查链接自身名称
            if (name.equals(link.getName())) {
                result.add(currentPath);
            }
            // 跟随到最终目标，若为目录且未展开则展开
            Node ultimate = followLink(link);
            if (ultimate instanceof DirectoryNode) {
                DirectoryNode targetDir = (DirectoryNode) ultimate;
                if (expandedDirs.add(targetDir)) {
                    expandDirectory(targetDir, currentPath, name, result, expandedDirs);
                }
            }
            return;
        }

        if (node instanceof DirectoryNode) {
            DirectoryNode dir = (DirectoryNode) node;
            // 检查目录自身名称（根目录跳过）
            if (!"/".equals(currentPath) && name.equals(dir.getName())) {
                result.add(currentPath);
            }
            // 展开子节点（同一底层目录最多展开一次）
            if (expandedDirs.add(dir)) {
                expandDirectory(dir, currentPath, name, result, expandedDirs);
            }
            return;
        }

        // 文件节点：仅检查名称
        if (name.equals(node.getName())) {
            result.add(currentPath);
        }
    }

    /**
     * 展开目录的子节点：先处理实节点（目录/文件），再处理链接节点。
     * 保证真实路径在别名路径之前被输出。
     */
    private void expandDirectory(DirectoryNode dir, String currentPath, String name,
                                  List<String> result, Set<Node> expandedDirs) {
        List<Node> realChildren = new ArrayList<>();
        List<Node> linkChildren = new ArrayList<>();
        for (Node child : dir.listChildren()) {
            if (child instanceof LinkNode) {
                linkChildren.add(child);
            } else {
                realChildren.add(child);
            }
        }

        // 先展开实节点
        for (Node child : realChildren) {
            String childPath = "/".equals(currentPath)
                    ? "/" + child.getName()
                    : currentPath + "/" + child.getName();
            findDfs(child, childPath, name, result, expandedDirs);
        }

        // 再展开链接节点
        for (Node child : linkChildren) {
            String childPath = "/".equals(currentPath)
                    ? "/" + child.getName()
                    : currentPath + "/" + child.getName();
            findDfs(child, childPath, name, result, expandedDirs);
        }
    }
}