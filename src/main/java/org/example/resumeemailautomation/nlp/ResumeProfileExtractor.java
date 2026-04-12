package org.example.resumeemailautomation.nlp;

import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.example.resumeemailautomation.model.UserProfile;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ResumeProfileExtractor {

    private final Tika tika = new Tika();

    public UserProfile extract(File resumeFile) {

        UserProfile profile = new UserProfile();
        String text = "";

        try {
            String fileName = resumeFile.getName().toLowerCase();

            if (fileName.endsWith(".txt")) {
                text = Files.readString(resumeFile.toPath());
            } else {
                // Enhanced PDF/DOCX parsing
                text = extractWithTika(resumeFile);
            }

            // Debug: Print extracted text
            System.out.println("=== EXTRACTED TEXT ===");
            System.out.println(text);
            System.out.println("=== END ===");

            // ---------------- Name (first non-empty line) ----------------
            String[] lines = text.split("\\R");

            for (String line : lines) {
                if (!line.trim().isEmpty() && line.trim().length() > 3) {
                    profile.setName(line.trim());
                    break;
                }
            }

            // ---------------- Email ----------------
            Pattern emailPattern =
                    Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
            Matcher emailMatcher = emailPattern.matcher(text);

            if (emailMatcher.find()) {
                profile.setEmail(emailMatcher.group());
            }

            // ---------------- Phone ----------------
            Pattern phonePattern =
                    Pattern.compile("\\b[6-9][0-9]{9}\\b");
            Matcher phoneMatcher = phonePattern.matcher(text);

            if (phoneMatcher.find()) {
                profile.setPhone(phoneMatcher.group());
            }

            // ---------------- Domain ----------------
            String lower = text.toLowerCase();

            if (lower.contains("java")) {
                profile.setDomain("Java Developer");
            } else if (lower.contains("python")) {
                profile.setDomain("Python Developer");
            } else if (lower.contains("data science")) {
                profile.setDomain("Data Science");
            } else if (lower.contains("machine learning")) {
                profile.setDomain("Machine Learning");
            } else if (lower.contains("web developer")) {
                profile.setDomain("Web Development");
            }

            // ---------------- Skills ----------------
            List<String> skills = new ArrayList<>();

            if (lower.contains("java")) skills.add("Java");
            if (lower.contains("python")) skills.add("Python");
            if (lower.contains("sql")) skills.add("SQL");
            if (lower.contains("html")) skills.add("HTML");
            if (lower.contains("css")) skills.add("CSS");
            if (lower.contains("javascript")) skills.add("JavaScript");
            if (lower.contains("spring")) skills.add("Spring");
            if (lower.contains("nlp")) skills.add("NLP");

            if (!skills.isEmpty()) {
                profile.setSkills(String.join(", ", skills));
            }

            // ---------------- Education ----------------
            for (String line : lines) {
                String l = line.toLowerCase();

                if (l.contains("b.e") || l.contains("b.tech")
                        || l.contains("bachelor")
                        || l.contains("m.tech")
                        || l.contains("m.e")
                        || l.contains("master")) {

                    profile.setEducation(line.trim());
                    break;
                }
            }

        } catch (Exception e) {
            System.err.println("Error extracting resume: " + e.getMessage());
            e.printStackTrace();
        }

        return profile;
    }

    /**
     * Enhanced Tika extraction with better handling
     */
    private String extractWithTika(File file) {
        try {
            // Method 1: Simple Tika (try first)
            String text = tika.parseToString(file);
            if (text != null && !text.trim().isEmpty()) {
                return text;
            }

            // Method 2: Detailed parsing with metadata
            BodyContentHandler handler = new BodyContentHandler(-1); // No limit
            Metadata metadata = new Metadata();
            Parser parser = new AutoDetectParser();
            ParseContext context = new ParseContext();

            try (FileInputStream fis = new FileInputStream(file)) {
                parser.parse(fis, handler, metadata, context);
                return handler.toString();
            }

        } catch (Exception e) {
            System.err.println("Tika parsing failed: " + e.getMessage());
            e.printStackTrace();
            return "";
        }
    }

    public UserProfile extractProfile(File resumeFile) {
        return extract(resumeFile);
    }
}