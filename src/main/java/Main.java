Path executable = findExecutable(command);

List<String> cmd = new ArrayList<>();
cmd.add(command);  // NOT executable.toString()

for (int i = 1; i < parts.length; i++) {
    cmd.add(parts[i]);
}

Process process = new ProcessBuilder(cmd)
        .directory(executable.getParent().toFile())
        .inheritIO()
        .start();

process.waitFor();