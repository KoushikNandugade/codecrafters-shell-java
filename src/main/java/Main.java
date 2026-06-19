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

        String[] directories = pathEnv.split(File.pathSeparator);

        for (String dir : directories) {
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

            if (command.equals("exit")) {
                break;
            }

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