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
                    for (String name : result) {
                        System.out.println(name);
                    }
                    break;
                case INFO:
                    System.out.println(memFs.info(command.getPath()));
                    break;
                default:
                    break;
            }
        }
    }
}