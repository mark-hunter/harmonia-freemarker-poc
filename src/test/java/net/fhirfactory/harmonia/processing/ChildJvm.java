package net.fhirfactory.harmonia.processing;

import jakarta.json.Json;
import jakarta.json.spi.JsonProvider;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/** Starts bounded child JVM checks with only application and JSON-P classes on the classpath. */
final class ChildJvm {

    /** Prevents construction of this process-launch helper. */
    private ChildJvm() {
    }

    /** Copies only the named probe's class files and runs it with main classes and the accepted JSON-P jars. */
    static String runProbe(Class<?> probe, String... arguments) throws IOException, InterruptedException {
        Path probeClasses = Files.createTempDirectory("pf-probe-classes-");
        try {
            copyProbeClasses(probe, probeClasses);
            String separator = System.getProperty("path.separator");
            List<String> entries = List.of(location(ProcessingFunction.class), probeClasses.toString(),
                    location(Json.class), location(JsonProvider.provider().getClass()));
            List<String> command = new ArrayList<>();
            command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
            command.add("-cp");
            command.add(String.join(separator, entries));
            command.add(probe.getName());
            command.addAll(List.of(arguments));
            return runCommand("child JVM " + probe.getName(), command);
        } finally {
            deleteTree(probeClasses);
        }
    }

    /** Runs one bounded process with merged output redirected to a file to avoid pipe-buffer deadlocks. */
    static String runCommand(String label, List<String> command) throws IOException, InterruptedException {
        Path output = Files.createTempFile("pf-child-output-", ".txt");
        Process process = null;
        boolean completed = false;
        long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
        try {
            process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(output.toFile()).start();
            long remaining = deadline - System.nanoTime();
            completed = remaining > 0 && process.waitFor(remaining, TimeUnit.NANOSECONDS);
            if (!completed) {
                throw new AssertionError(label + " timed out after 30 seconds");
            }
            String processOutput = Files.readString(output, StandardCharsets.UTF_8);
            if (process.exitValue() != 0) {
                throw new AssertionError(label + " failed (" + process.exitValue() + "): " + processOutput);
            }
            return processOutput;
        } finally {
            if (process != null) {
                terminateAndReap(process, label);
            }
            Files.deleteIfExists(output);
        }
    }

    /** Stops an unfinished child and confirms its final wait and exit state within one cleanup budget. */
    private static void terminateAndReap(Process process, String label) throws InterruptedException {
        long cleanupDeadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        if (process.isAlive()) {
            process.destroy();
            if (!waitUntil(process, cleanupDeadline)) {
                process.destroyForcibly();
            }
        }
        boolean reaped = waitUntil(process, cleanupDeadline);
        if (!reaped || process.isAlive()) {
            throw new AssertionError(label + " process was not terminated and reaped within the five-second cleanup budget");
        }
        try {
            process.exitValue();
        } catch (IllegalThreadStateException failure) {
            throw new AssertionError(label + " process exit was not observable after the final wait", failure);
        }
    }

    /** Waits only for the time remaining before the supplied monotonic deadline. */
    private static boolean waitUntil(Process process, long deadline) throws InterruptedException {
        long remaining = deadline - System.nanoTime();
        return remaining <= 0 ? !process.isAlive() : process.waitFor(remaining, TimeUnit.NANOSECONDS);
    }

    /** Copies a probe and its compiler-generated nested classes, excluding unrelated test bytecode. */
    private static void copyProbeClasses(Class<?> probe, Path destination) throws IOException {
        Path sourceRoot;
        try {
            sourceRoot = Path.of(probe.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (Exception exception) {
            throw new IOException("Cannot locate probe bytecode for " + probe.getName(), exception);
        }
        String packagePath = probe.getPackageName().replace('.', '/');
        Path sourcePackage = sourceRoot.resolve(packagePath);
        Path destinationPackage = destination.resolve(packagePath);
        Files.createDirectories(destinationPackage);
        String classPrefix = probe.getSimpleName();
        try (Stream<Path> classes = Files.list(sourcePackage)) {
            List<Path> matches = classes.filter(path -> path.getFileName().toString().startsWith(classPrefix)
                    && path.getFileName().toString().endsWith(".class")).toList();
            if (matches.isEmpty()) {
                throw new IOException("No compiled class files found for probe " + probe.getName());
            }
            for (Path classFile : matches) {
                Files.copy(classFile, destinationPackage.resolve(classFile.getFileName().toString()));
            }
        }
    }

    /** Removes the temporary probe bytecode directory created for one child process. */
    private static void deleteTree(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(directory)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }

    /** Locates a class's compiled directory or dependency archive without relying on Surefire's manifest path. */
    private static String location(Class<?> type) {
        try {
            return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot locate child classpath entry", exception);
        }
    }
}