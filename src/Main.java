import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        MemFs memFs = new MemFs();

        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            Command command = CommandParser.parse(line);
            if (command == null) {
                continue;
            }

            switch (command.getType()) {
                case MKDIR:
                    memFs.mkdir(command.getPath());
                    break;
                case TOUCH:
                    memFs.touch(command.getPath(), command.getSize());
                    break;
                case LS:
                    List<String> result = memFs.ls(command.getPath());
                    if (result != null) {
                        for (String name : result) {
                            System.out.println(name);
                        }
                    }
                    break;
                case INFO:
                    Long size = memFs.info(command.getPath());
                    if (size != null) {
                        System.out.println(size);
                    }
                    break;
                case FIND:
                    List<String> found = memFs.find(command.getPath(), command.getArg());
                    if (found != null) {
                        for (String name : found) {
                            System.out.println(name);
                        }
                    }
                    break;
                case RM:
                    memFs.rm(command.getPath());
                    break;
                case LINK:
                    memFs.link(command.getPath(), command.getArg());
                    break;
                default:
                    break;
            }
        }
    }
}