import java.util.ArrayList;
import java.util.List;

public class MemFs {
    private final DirectoryNode root;

    public MemFs() {
        this.root = new DirectoryNode("");
    }

    public void mkdir(String absPath) {
        if ("/".equals(absPath)) {
            return;
        }

        DirectoryNode parent = resolveParent(absPath);
        if (parent == null) {
            return;
        }

        String name = PathUtil.getName(absPath);
        if (name.isEmpty()) {
            return;
        }

        Node existing = parent.getChild(name);
        if (existing == null) {
            parent.putChild(new DirectoryNode(name));
        }
    }

    public void touch(String absPath, long size) {
        if ("/".equals(absPath)) {
            return;
        }

        DirectoryNode parent = resolveParent(absPath);
        if (parent == null) {
            return;
        }

        String name = PathUtil.getName(absPath);
        if (name.isEmpty()) {
            return;
        }

        Node existing = parent.getChild(name);
        if (existing instanceof FileNode) {
            ((FileNode) existing).setSize(size);
        } else if (existing == null) {
            parent.putChild(new FileNode(name, size));
        }
        // 若同名目录已存在，这里选择忽略
    }

    public List<String> ls(String absPath) {
        Node node = resolve(absPath);
        List<String> result = new ArrayList<>();

        if (node == null) {
            return result;
        }

        if (!node.isDirectory()) {
            result.add(node.getName());
            return result;
        }

        DirectoryNode dir = (DirectoryNode) node;
        result.addAll(dir.listChildrenNames());
        return result;
    }

    public long info(String absPath) {
        Node node = resolve(absPath);
        return node == null ? 0L : node.getSize();
    }

    private Node resolve(String absPath) {
        if (absPath == null || absPath.isEmpty()) {
            return null;
        }

        if ("/".equals(absPath)) {
            return root;
        }

        List<String> parts = PathUtil.split(absPath);
        Node current = root;

        for (String part : parts) {
            if (!(current instanceof DirectoryNode)) {
                return null;
            }
            current = ((DirectoryNode) current).getChild(part);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    private DirectoryNode resolveParent(String absPath) {
        String parentPath = PathUtil.getParentPath(absPath);
        Node parent = resolve(parentPath);
        if (parent instanceof DirectoryNode) {
            return (DirectoryNode) parent;
        }
        return null;
    }
}