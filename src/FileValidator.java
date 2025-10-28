import java.io.*;
import java.security.*;
import java.util.*;

public class FileValidator {

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.out.println("Usage: java FileValidator <source_folder> <destination_folder>");
            return;
        }

        File src = new File(args[0]);
        File dest = new File(args[1]);

        if (!src.isDirectory() || !dest.isDirectory()) {
            System.out.println("Both paths must be directories!");
            return;
        }

        validateFiles(src, dest);
    }

    private static void validateFiles(File src, File dest) throws Exception {
        File[] sourceFiles = src.listFiles();
        File[] destFiles = dest.listFiles();

        if (sourceFiles == null || destFiles == null) {
            System.out.println("Error reading files.");
            return;
        }

        Map<String, File> destMap = new HashMap<>();
        for (File f : destFiles) destMap.put(f.getName(), f);

        System.out.println("\nValidation Report:");
        for (File file : sourceFiles) {
            if (!destMap.containsKey(file.getName())) {
                System.out.println("MISSING: " + file.getName());
                continue;
            }

            File destFile = destMap.get(file.getName());
            boolean sameSize = file.length() == destFile.length();
            boolean sameChecksum = getChecksum(file).equals(getChecksum(destFile));

            if (sameSize && sameChecksum)
                System.out.println("VALID: " + file.getName());
            else
                System.out.println("MISMATCH: " + file.getName());
        }
    }

    private static String getChecksum(File file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        FileInputStream fis = new FileInputStream(file);
        byte[] data = new byte[4096];
        int bytesRead;
        while ((bytesRead = fis.read(data)) != -1) {
            md.update(data, 0, bytesRead);
        }
        fis.close();

        byte[] hashBytes = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
