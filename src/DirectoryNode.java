import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class DirectoryNode implements Node {
    private final String name;
    private final Map<String, Node> children;

    public DirectoryNode(String name) {
        this.name = name;
        this.children = new TreeMap<>();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public long getSize() {
        long total = 0L;
        for (Node child : children.values()) {
            total += child.getSize();
        }
        return total;
    }

    @Override
    public boolean isDirectory() {
        return true;
    }

    public Node getChild(String childName) {
        return children.get(childName);
    }

    public void putChild(Node node) {
        children.put(node.getName(), node);
    }

    public boolean hasChild(String childName) {
        return children.containsKey(childName);
    }

    public void removeChild(String childName) {
        children.remove(childName);
    }

    public boolean isEmpty() {
        return children.isEmpty();
    }

    public Collection<Node> listChildren() {
        return children.values();
    }

    public List<String> listChildrenNames() {
        return new ArrayList<>(children.keySet());
    }
}