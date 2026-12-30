package org.example.resumeemailautomation.nlp;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class EmailPolisherService {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private static final String API_KEY = System.getenv("GEMINI_API_KEY");
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String[] GEMINI_MODELS = {
            "gemini-3.5-flash-lite",
            "gemini-helium",
            "gemini-4-hydrogen",
            "gemini-3.8-flash"
    };

    public String polishEmail(String currentBody, String tone) throws Exception {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY environment variable is not set!");
        }

        String prompt = "Rewrite the following cold job application email in a " + tone + " tone.\n"
                + "Keep ALL placeholder tags like {HRName}, {Role}, {CompanyName}, {YourName}, {YourDomain}, {YourSkills}, {YourEducation} EXACTLY as written.\n"
                + "Return ONLY the rewritten email body (no subject, no explanation, no markdown).\n\n"
                + currentBody;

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
                break;
            }
        }

        if (response == null || response.statusCode() != 200) {
            throw new RuntimeException("All Gemini models failed or are busy. Try again shortly.");
        }

        JSONObject json = new JSONObject(response.body());
        return json.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim();
    }
}