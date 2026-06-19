public class Main {
    public static void main(String[] args) throws Exception {

        while (true) {

            // ...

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
    }
}