import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {

    private static final Set<String> BUILTINS =
            Set.of("echo", "exit", "type", "cd", "pwd");

    private static Path findExecutable(String command) {
        String pathEnv = System.getenv("PATH");

        if (pathEnv == null) {
            return null;
        }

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

        Path currentDirectory =
                Path.of(System.getProperty("user.dir")).toAbsolutePath();

        while (true) {
            System.out.print("$ ");

            String input = scanner.nextLine();

            if (input.isBlank()) {
                continue;
            }

            String[] parts = input.trim().split("\\s+");
            String command = parts[0];

            if (command.equals("exit")) {
                break;
            }

            else if (command.equals("echo")) {
                if (parts.length > 1) {
                    System.out.println(input.substring(input.indexOf(' ') + 1));
                } else {
                    System.out.println();
                }
            }

            else if (command.equals("pwd")) {
                System.out.println(currentDirectory);
            }

            else if (command.equals("cd")) {
                if (parts.length < 2) {
                    continue;
                }

                String target = parts[1];
                Path newDirectory;

                if (target.equals("~")) {
                    newDirectory = Path.of(System.getenv("HOME"));
                } else if (Path.of(target).isAbsolute()) {
                    newDirectory = Path.of(target);
                } else {
                    newDirectory = currentDirectory.resolve(target);
                }

                newDirectory = newDirectory.normalize();

                if (Files.exists(newDirectory)
                        && Files.isDirectory(newDirectory)) {
                    currentDirectory = newDirectory.toAbsolutePath();
                } else {
                    System.out.println(
                            "cd: " + target + ": No such file or directory");
                }
            }

            else if (command.equals("type")) {
                if (parts.length < 2) {
                    continue;
                }

                String target = parts[1];

                if (BUILTINS.contains(target)) {
                    System.out.println(target + " is a shell builtin");
                } else {
                    Path executable = findExecutable(target);

                    if (executable != null) {
                        System.out.println(
                                target + " is " + executable.toAbsolutePath());
                    } else {
                        System.out.println(target + ": not found");
                    }
                }
            }

            else {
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
        }

        scanner.close();
    }
}