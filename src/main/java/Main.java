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

    private static List<String> parseCommand(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingleQuotes = false;
        boolean inDoubleQuotes = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (!inSingleQuotes && !inDoubleQuotes && c == '\\') {
                if (i + 1 < input.length()) {
                    current.append(input.charAt(i + 1));
                    i++;
                }
                continue;
            }

            if (c == '\'' && !inDoubleQuotes) {
                inSingleQuotes = !inSingleQuotes;
                continue;
            }

            if (c == '"' && !inSingleQuotes) {
                inDoubleQuotes = !inDoubleQuotes;
                continue;
            }

            if (!inSingleQuotes
                    && !inDoubleQuotes
                    && Character.isWhitespace(c)) {

                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }

        if (current.length() > 0) {
            tokens.add(current.toString());
        }

        return tokens;
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        Path currentDirectory =
                Path.of(System.getProperty("user.dir")).toAbsolutePath();

        while (true) {
            System.out.print("$ ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String input = scanner.nextLine();

            if (input.isBlank()) {
                continue;
            }

            List<String> parts = parseCommand(input);

            if (parts.isEmpty()) {
                continue;
            }

            String command = parts.get(0);

            if (command.equals("exit")) {
                break;
            }

            else if (command.equals("echo")) {
                for (int i = 1; i < parts.size(); i++) {
                    if (i > 1) {
                        System.out.print(" ");
                    }
                    System.out.print(parts.get(i));
                }
                System.out.println();
            }

            else if (command.equals("pwd")) {
                System.out.println(currentDirectory);
            }

            else if (command.equals("cd")) {
                if (parts.size() < 2) {
                    continue;
                }

                String target = parts.get(1);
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
                if (parts.size() < 2) {
                    continue;
                }

                String target = parts.get(1);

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
                cmd.add(executable.toString());

                for (int i = 1; i < parts.size(); i++) {
                    cmd.add(parts.get(i));
                }

                Process process = new ProcessBuilder(cmd)
                        .directory(currentDirectory.toFile())
                        .inheritIO()
                        .start();

                process.waitFor();
            }
        }

        scanner.close();
    }
}