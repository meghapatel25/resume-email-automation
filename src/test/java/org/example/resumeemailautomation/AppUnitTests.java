package org.example.resumeemailautomation;

import org.example.resumeemailautomation.model.Company;
import org.example.resumeemailautomation.model.UserProfile;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AppUnitTests {

        @Test
        void testTemplatePlaceholderReplacement() {
                Company c = new Company(1, "Acme Corp", "Priya", "priya@acme.com", "QA Tester Intern");
                UserProfile p = new UserProfile(
                                "Megha Patel",
                                "megha@example.com",
                                "9876543210",
                                "QA / Software Testing",
                                "Manual Testing, SQL, Postman",
                                "MCA");

                String template = "Hi {HRName}, I am {YourName} applying for {Role} at {CompanyName}. Skills: {YourSkills}.";
                String result = template
                                .replace("{CompanyName}", c.getCompanyName())
                                .replace("{HRName}", c.getHrName())
                                .replace("{Role}", c.getRole())
                                .replace("{YourName}", p.getName())
                                .replace("{YourDomain}", p.getDomain())
                                .replace("{YourSkills}", p.getSkills())
                                .replace("{YourEducation}", p.getEducation());

                assertEquals(
                                "Hi Priya, I am Megha Patel applying for QA Tester Intern at Acme Corp. Skills: Manual Testing, SQL, Postman.",
                                result);
                assertFalse(result.contains("{"), "No unreplaced placeholders should remain");
        }

        @Test
        void testResumeJsonParsingStripsCodeFences() {
                String rawAiOutput = """
                                ```json
                                {
                                  "name": "Megha Patel",
                                  "email": "megha@example.com",
                                  "phone": "9876543210",
                                  "domain": "QA Testing",
                                  "skills": "Manual Testing, Selenium, SQL",
                                  "education": "MCA"
                                }
                                ```
                                """;

                String cleaned = rawAiOutput.trim()
                                .replaceAll("^```json\\s*", "")
                                .replaceAll("^```\\s*", "")
                                .replaceAll("\\s*```$", "")
                                .trim();

                JSONObject obj = new JSONObject(cleaned);
                assertEquals("Megha Patel", obj.optString("name"));
                assertEquals("QA Testing", obj.optString("domain"));
                assertEquals("Manual Testing, Selenium, SQL", obj.optString("skills"));
        }

        @Test
        void testMissingJsonFieldReturnsEmptyString() {
                String partialJson = "{\"name\": \"Test User\"}";
                JSONObject obj = new JSONObject(partialJson);

                assertEquals("Test User", obj.optString("name", ""));
                assertEquals("", obj.optString("email", ""));
                assertEquals("", obj.optString("skills", ""));
        }
}