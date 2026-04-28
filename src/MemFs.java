import java.util.ArrayList;
import java.util.List;

public class MemFs {
    private final DirectoryNode root;

    public MemFs() {
        this.root = new DirectoryNode("");
    }

    public void mkdir(String absPath) {
        if (!PathUtil.isValidAbsolutePath(absPath) || "/".equals(absPath)) {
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
        if (existing instanceof DirectoryNode) {
            return;
        }

        parent.putChild(new DirectoryNode(name));
    }

    public void touch(String absPath, long size) {
        if (!PathUtil.isValidAbsolutePath(absPath) || "/".equals(absPath)) {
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

        parent.putChild(new FileNode(name, size));
    }

    public List<String> ls(String absPath) {
        if (!PathUtil.isValidAbsolutePath(absPath)) {
            return null;
        }

        Node node = resolve(absPath);
        if (node == null) {
            return null;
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
        if (!PathUtil.isValidAbsolutePath(absPath)) {
            return null;
        }

        Node node = resolve(absPath);
        if (node == null) {
            return null;
        }
        return node.getSize();
    }

    private Node resolve(String absPath) {
        if (!PathUtil.isValidAbsolutePath(absPath)) {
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
        if (!PathUtil.isValidAbsolutePath(absPath) || "/".equals(absPath)) {
            return null;
        }

        String parentPath = PathUtil.getParentPath(absPath);
        Node parent = resolve(parentPath);
        if (parent instanceof DirectoryNode) {
            return (DirectoryNode) parent;
        }
        return null;
    }
}