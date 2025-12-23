package com.example.wonderlandtoystore.tools;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Scans ImageMapper.java for referenced image filenames and attempts to load them
 * from the classpath (/assets/images/...). Tries common filename variants (spaces -> underscores, etc.)
 *
 * Run with: mvn exec:java -Dexec.mainClass="com.example.wonderlandtoystore.tools.ImageResourceTester"
 */
public class ImageResourceTester {
    public static void main(String[] args) throws Exception {
        Path mapperPath = Paths.get("src/main/java/com/example/wonderlandtoystore/utils/ImageMapper.java");
        if (!Files.exists(mapperPath)) {
            System.err.println("Could not find ImageMapper.java at: " + mapperPath.toAbsolutePath());
            System.exit(2);
        }

        String content = Files.readAllLines(mapperPath).stream().collect(Collectors.joining("\n"));
        Pattern p = Pattern.compile("\"([^\"]+\\.jpg)\"");
        Matcher m = p.matcher(content);
        Set<String> filenames = new HashSet<>();
        while (m.find()) {
            filenames.add(m.group(1));
        }

        System.out.println("Found " + filenames.size() + " referenced image filenames in ImageMapper.java");

        ClassLoader cl = ImageResourceTester.class.getClassLoader();

        Set<String> missing = new HashSet<>();
        for (String fname : filenames) {
            System.out.println("--- Checking: '" + fname + "' ---");
            boolean ok = tryLoad(cl, fname);
            if (!ok) {
                // try variants
                boolean any = false;
                String underscored = fname.replace(' ', '_');
                if (!underscored.equals(fname)) any = tryLoad(cl, underscored);
                if (!any) {
                    String noSpaces = fname.replace(" ", "");
                    if (!noSpaces.equals(fname)) any = tryLoad(cl, noSpaces);
                }
                if (!any) {
                    String lower = fname.toLowerCase();
                    if (!lower.equals(fname)) any = tryLoad(cl, lower);
                }
                if (!any) {
                    System.out.println("!!! NOT FOUND: " + fname);
                    missing.add(fname);
                }
            }
        }

        System.out.println();
        if (missing.isEmpty()) {
            System.out.println("All referenced images were found (or a variant was found).");
        } else {
            System.out.println("Missing images (could not load any variant):");
            missing.forEach(n -> System.out.println("  - " + n));
        }
    }

    private static boolean tryLoad(ClassLoader cl, String filename) {
        String path = "assets/images/" + filename;
        try (InputStream is = cl.getResourceAsStream(path)) {
            if (is == null) {
                System.out.println("   -> not found as: " + path);
                return false;
            }
            // try to read at least one byte
            int b = is.read();
            if (b < 0) {
                System.out.println("   -> found but empty: " + path);
                return true;
            }
            System.out.println("   -> found: " + path);
            return true;
        } catch (Exception e) {
            System.out.println("   -> error loading: " + path + " : " + e.getMessage());
            return false;
        }
    }
}

