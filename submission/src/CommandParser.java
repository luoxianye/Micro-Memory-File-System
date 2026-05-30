public class CommandParser {
    private CommandParser() {
    }

    public static Command parse(String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length == 0) {
            return null;
        }

        String op = parts[0];
        switch (op) {
            case "MKDIR":
                if (parts.length != 2) {
                    return null;
                }
                return new Command(Command.Type.MKDIR, parts[1]);

            case "TOUCH":
                if (parts.length != 3) {
                    return null;
                }
                try {
                    long size = Long.parseLong(parts[2]);
                    if (size < 0) {
                        return null;
                    }
                    return new Command(Command.Type.TOUCH, parts[1], size);
                } catch (NumberFormatException e) {
                    return null;
                }

            case "LS":
                if (parts.length != 2) {
                    return null;
                }
                return new Command(Command.Type.LS, parts[1]);

            case "INFO":
                if (parts.length != 2) {
                    return null;
                }
                return new Command(Command.Type.INFO, parts[1]);

            case "FIND":
                if (parts.length != 3) {
                    return null;
                }
                return new Command(Command.Type.FIND, parts[1], parts[2]);

            case "RM":
                if (parts.length != 2) {
                    return null;
                }
                return new Command(Command.Type.RM, parts[1]);

            case "LINK":
                if (parts.length != 3) {
                    return null;
                }
                return new Command(Command.Type.LINK, parts[1], parts[2]);

            default:
                return null;
        }
    }
}