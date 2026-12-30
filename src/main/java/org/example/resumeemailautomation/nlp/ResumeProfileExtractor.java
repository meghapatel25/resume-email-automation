package org.example.resumeemailautomation.nlp;

import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.example.resumeemailautomation.model.UserProfile;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;

public class ResumeProfileExtractor {

    private final Tika tika = new Tika();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    // Reads from Windows environment variable GEMINI_API_KEY
    private static final String API_KEY = System.getenv("GEMINI_API_KEY");

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";

    // Fallback model list (if one is busy with 503/429, it automatically tries the
    // next)
    private static final String[] GEMINI_MODELS = {
            "gemini-3.5-flash-lite",
            "gemini-helium",
            "gemini-4-hydrogen",
            "gemini-3.8-flash"
    };

    public UserProfile extract(File resumeFile) {
        UserProfile profile = new UserProfile();

        try {
            String text;
            String fileName = resumeFile.getName().toLowerCase();
            if (fileName.endsWith(".txt")) {
                text = Files.readString(resumeFile.toPath());
            } else {
                text = extractWithTika(resumeFile);
            }

            if (text == null || text.trim().isEmpty()) {
                System.err.println("No text could be extracted from the resume.");
                return profile;
            }

            if (API_KEY == null || API_KEY.isBlank()) {
                System.err.println("GEMINI_API_KEY environment variable is not set!");
                return profile;
            }

            // Build prompt asking Gemini for strict JSON
            String prompt = """
                    Extract the following details from the resume text below.
                    Return ONLY a valid JSON object (no markdown, no backticks, no explanation) with these exact keys:
                    {
                      "name": "Full name of the candidate",
                      "email": "Email address",
                      "phone": "Phone number (digits only if possible)",
                      "domain": "Best matching job domain or role (e.g., Data Analytics, Early Childhood Education, Accounting & Finance, QA Testing, Software Development)",
                      "skills": "Comma-separated list of key skills",
                      "education": "Highest/most recent degree and college/university"
                    }
                    If any field is missing, set its value to "".

                    RESUME TEXT:
                    """
                    + text;

            // Build Gemini API request body
            JSONObject textPart = new JSONObject().put("text", prompt);
            JSONObject content = new JSONObject().put("parts", new JSONArray().put(textPart));
            JSONObject requestBody = new JSONObject().put("contents", new JSONArray().put(content));

            HttpResponse<String> response = null;

            for (String model : GEMINI_MODELS) {
                String url = BASE_URL + model + ":generateContent?key=" + API_KEY;
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                        .build();

                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    System.out.println("Extracted successfully using: " + model);
                    break;
                } else if (response.statusCode() == 503 || response.statusCode() == 429) {
                    System.out.println(model + " busy (" + response.statusCode() + "). Trying next model...");
                } else {
                    System.err.println(model + " error (" + response.statusCode() + "): " + response.body());
                }
            }

            if (response == null || response.statusCode() != 200) {
                System.err.println("All Gemini models failed. Check your API key or internet connection.");
                return profile;
            }

            // Parse Gemini's JSON response
            JSONObject jsonResponse = new JSONObject(response.body());
            String aiText = jsonResponse
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                    .trim();

            // Strip markdown code fences if the model ever includes them
            aiText = aiText.replaceAll("^```json\\s*", "")
                    .replaceAll("^```\\s*", "")
                    .replaceAll("\\s*```$", "")
                    .trim();

            JSONObject extracted = new JSONObject(aiText);

            profile.setName(extracted.optString("name", ""));
            profile.setEmail(extracted.optString("email", ""));
            profile.setPhone(extracted.optString("phone", ""));
            profile.setDomain(extracted.optString("domain", ""));
            profile.setSkills(extracted.optString("skills", ""));
            profile.setEducation(extracted.optString("education", ""));

        } catch (Exception e) {
            System.err.println("Error extracting resume with Gemini API: " + e.getMessage());
            e.printStackTrace();
        }

        return profile;
    }

    private String extractWithTika(File file) {
        try {
            String text = tika.parseToString(file);
            if (text != null && !text.trim().isEmpty()) {
                return text;
            }

            BodyContentHandler handler = new BodyContentHandler(-1);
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