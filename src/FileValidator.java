import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Compares a source and a destination directory (recursively) and reports
 * VALID, MISSING, MISMATCH, EXTRA and ERROR files using size and SHA-256.
 *
 * Exit codes: 0 = all files valid, 1 = discrepancies found, 2 = bad arguments or fatal error.
 */
public class FileValidator {

    private static final int BUFFER_SIZE = 8192;

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: java FileValidator <source_folder> <destination_folder>");
            System.exit(2);
        }

        Path src = Paths.get(args[0]);
        Path dest = Paths.get(args[1]);

        if (!Files.isDirectory(src) || !Files.isDirectory(dest)) {
            System.err.println("Both paths must be existing directories.");
            System.exit(2);
        }

        try {
            System.exit(validate(src, dest));
        } catch (IOException e) {
            System.err.println("Fatal error while scanning directories: " + e.getMessage());
            System.exit(2);
        }
    }

    /** Runs the comparison, prints the report and returns the exit code. */
    private static int validate(Path src, Path dest) throws IOException {
        Map<String, Path> srcFiles = scan(src);
        Map<String, Path> destFiles = scan(dest);

        int valid = 0, missing = 0, mismatch = 0, extra = 0, errors = 0;

        System.out.println("Validation Report");
        System.out.println("-----------------");

        for (Map.Entry<String, Path> entry : srcFiles.entrySet()) {
            String name = entry.getKey();
            Path destPath = destFiles.get(name);

            if (destPath == null) {
                System.out.println("MISSING:  " + name);
                missing++;
                continue;
            }

            try {
                boolean sameSize = Files.size(entry.getValue()) == Files.size(destPath);
                boolean sameHash = sameSize
                        && checksum(entry.getValue()).equals(checksum(destPath));

                if (sameHash) {
                    System.out.println("VALID:    " + name);
                    valid++;
                } else {
                    System.out.println("MISMATCH: " + name);
                    mismatch++;
                }
            } catch (IOException | NoSuchAlgorithmException e) {
                System.out.println("ERROR:    " + name + " (" + e.getMessage() + ")");
                errors++;
            }
        }

        for (String name : destFiles.keySet()) {
            if (!srcFiles.containsKey(name)) {
                System.out.println("EXTRA:    " + name);
                extra++;
            }
        }

        System.out.println("-----------------");
        System.out.printf("Valid: %d | Missing: %d | Mismatch: %d | Extra: %d | Errors: %d%n",
                valid, missing, mismatch, extra, errors);

        return (missing + mismatch + extra + errors) == 0 ? 0 : 1;
    }

    /** Recursively collects regular files, keyed by their path relative to the root. */
    private static Map<String, Path> scan(Path root) throws IOException {
        Map<String, Path> files = new TreeMap<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                .forEach(p -> files.put(root.relativize(p).toString().replace('\\', '/'), p));
        }
        return files;
    }

    /** Computes the SHA-256 checksum of a file, reading it in small chunks. */
    private static String checksum(Path file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : digest.digest()) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
