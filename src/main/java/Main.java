import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {

    private static final Set<String> BUILTINS =
            Set.of("echo", "exit", "type");

    private static Path findExecutable(String command) {
        String pathEnv = System.getenv("PATH");

        for (String dir : pathEnv.split(File.pathSeparator)) {
            Path path = Path.of(dir, command);

            if (Files.exists(path)
                    && Files.isRegularFile(path)
                    && Files.isExecutable(path)) {
                return path;
            }
        }

        return null;
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            if (input.isBlank()) {
                continue;
            }

            String[] parts = input.split(" ");
            String command = parts[0];

            if (command.equals("exit")) {
                break;
            } else if (command.equals("echo")) {
                System.out.println(input.substring(5));
            } else if (command.equals("type")) {
                String target = parts[1];

                if (BUILTINS.contains(target)) {
                    System.out.println(target + " is a shell builtin");
                } else {
                    Path executable = findExecutable(target);

                    if (executable != null) {
                        System.out.println(target + " is " + executable);
                    } else {
                        System.out.println(target + ": not found");
                    }
                }
            } else {
                Path executable = findExecutable(command);

                if (executable == null) {
                    System.out.println(command + ": command not found");
                    continue;
                }

                List<String> cmd = new ArrayList<>();
                cmd.add(executable.toString());

                for (int i = 1; i < parts.length; i++) {
                    cmd.add(parts[i]);
                }

                Process process = new ProcessBuilder(cmd)
                        .inheritIO()
                        .start();

                process.waitFor();
            }
        }
    }
}