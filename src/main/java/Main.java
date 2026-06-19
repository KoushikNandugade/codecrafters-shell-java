import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static Path findExecutable(String command) {
        String pathEnv = System.getenv("PATH");

        if (pathEnv == null) {
            return null;
        }

        String[] paths = pathEnv.split(File.pathSeparator);

        for (String dir : paths) {
            Path candidate = Paths.get(dir, command);

            if (Files.exists(candidate) && Files.isExecutable(candidate)) {
                return candidate;
            }
        }

        return null;
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+");
            String command = parts[0];

            // exit builtin
            if (command.equals("exit")) {
                break;
            }

            // pwd builtin
            if (command.equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
                continue;
            }

            // type builtin
            if (command.equals("type")) {
                if (parts.length < 2) {
                    continue;
                }

                String target = parts[1];

                if (target.equals("exit") || target.equals("type") || target.equals("pwd")) {
                    System.out.println(target + " is a shell builtin");
                } else {
                    Path executable = findExecutable(target);

                    if (executable != null) {
                        System.out.println(target + " is " + executable);
                    } else {
                        System.out.println(target + ": not found");
                    }
                }

                continue;
            }

            // external command
            Path executable = findExecutable(command);

            if (executable == null) {
                System.out.println(command + ": command not found");
                continue;
            }

            List<String> cmd = new ArrayList<>();
            cmd.add(executable.getFileName().toString());

            for (int i = 1; i < parts.length; i++) {
                cmd.add(parts[i]);
            }

            Process process = new ProcessBuilder(cmd)
                    .directory(executable.getParent().toFile())
                    .inheritIO()
                    .start();

            process.waitFor();
        }

        scanner.close();
    }
}