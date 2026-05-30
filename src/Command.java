public class Command {
    public enum Type {
        MKDIR, TOUCH, LS, INFO, FIND, RM, LINK
    }

    private final Type type;
    private final String path;
    private final long size;
    private final String arg;

    public Command(Type type, String path) {
        this.type = type;
        this.path = path;
        this.size = 0L;
        this.arg = null;
    }

    public Command(Type type, String path, long size) {
        this.type = type;
        this.path = path;
        this.size = size;
        this.arg = null;
    }

    public Command(Type type, String path, String arg) {
        this.type = type;
        this.path = path;
        this.size = 0L;
        this.arg = arg;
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

    public String getArg() {
        return arg;
    }
}