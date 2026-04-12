package org.example.resumeemailautomation.email;

import org.example.resumeemailautomation.database.DBHelper;
import org.example.resumeemailautomation.model.Company;
import org.example.resumeemailautomation.model.UserProfile;

import java.io.File;
import java.util.List;

public class CompanyBulkEmailService {

    private final EmailSender sender = new EmailSender();

    public void sendToCompanies(List<Company> companies,
                                UserProfile profile,
                                String subjectTemplate,
                                String bodyTemplate,
                                File resumeFile,
                                BulkCompanyListener listener) {

        int total = companies.size();
        int sent = 0;

        for (Company c : companies) {
            try {

                String subject = personalize(subjectTemplate, c, profile);

                String body = personalize(bodyTemplate, c, profile)
                        .replace("\r\n", "<br>")
                        .replace("\n", "<br>");


                // ✅ Send HTML email
                sender.sendEmailWithAttachment(
                        c.getEmail(),
                        subject,
                        body,
                        resumeFile,
                        true   // HTML enabled
                );

                sent++;
                DBHelper.logEmail(c.getEmail(), "SENT", null);

                if (listener != null)
                    listener.onSuccess(c, sent, total);

                Thread.sleep(1000); // avoid spam blocking

            } catch (Exception ex) {

                DBHelper.logEmail(c.getEmail(), "FAILED", ex.getMessage());

                if (listener != null)
                    listener.onFailure(c, ex, sent, total);
            }
        }

        if (listener != null)
            listener.onCompleted(sent, total);
    }

    private String personalize(String template,
                               Company company,
                               UserProfile profile) {

        return template
                .replace("{CompanyName}", safe(company.getCompanyName()))
                .replace("{HREmail}", safe(company.getEmail()))
                .replace("{HRName}", safe(company.getHrName()))
                .replace("{Role}", safe(company.getRole()))
                .replace("{YourName}", safe(profile.getName()))
                .replace("{YourDomain}", safe(profile.getDomain()))
                .replace("{YourSkills}", safe(profile.getSkills()))
                .replace("{YourEducation}", safe(profile.getEducation()))
                .replace("{YourPhone}", safe(profile.getPhone())); // optional
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "" : s.trim();
    }
}
