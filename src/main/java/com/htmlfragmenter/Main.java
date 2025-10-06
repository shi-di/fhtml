package com.htmlfragmenter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java -jar split-all.jar --max-len=<length> <file>");
            System.exit(1);
        }

        int maxLen = 4096;
        String filePath = null;

        for (String arg : args) {
            if (arg.startsWith("--max-len=")) {
                try {
                    maxLen = Integer.parseInt(arg.substring("--max-len=".length()));
                } catch (NumberFormatException e) {
                    System.err.println("Invalid max-len value: " + arg);
                    System.exit(1);
                }
            } else if (!arg.startsWith("--")) {
                filePath = arg;
            }
        }

        if (filePath == null) {
            System.err.println("No input file specified");
            System.exit(1);
        }

        try {
            String html = Files.readString(Paths.get(filePath));
            HtmlFragmenter fragmenter = new HtmlFragmenter(maxLen);
            List<String> fragments = fragmenter.fragment(html);

            for (int i = 0; i < fragments.size(); i++) {
                if (i > 0) {
                    System.out.println("-- fragment #" + (i + 1) + ": " + fragments.get(i).length() + " chars --");
                }
                System.out.print(fragments.get(i));
            }
            System.out.println();

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            logger.error("Failed to read file: {}", filePath, e);
            System.exit(1);
        } catch (FragmentationException e) {
            System.err.println("Fragmentation error: " + e.getMessage());
            logger.error("Fragmentation failed", e);
            System.exit(1);
        }
    }
}

