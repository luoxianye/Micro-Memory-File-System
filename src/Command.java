public class Command {
    public enum Type {
        MKDIR, TOUCH, LS, INFO
    }

    private final Type type;
    private final String path;
    private final long size;

    public Command(Type type, String path) {
        this(type, path, 0L);
    }

    public Command(Type type, String path, long size) {
        this.type = type;
        this.path = path;
        this.size = size;
    }

    public Type getType() {
        return type;
    }

    public String getPath() {
        return path;
    }

    public long getSize() {
        return size;
    }
}