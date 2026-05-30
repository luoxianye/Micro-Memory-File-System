public class LinkNode implements Node {
    private final String name;
    private final Node target;

    public LinkNode(String name, Node target) {
        this.name = name;
        this.target = target;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public long getSize() {
        return target.getSize();
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    public Node getTarget() {
        return target;
    }
}
