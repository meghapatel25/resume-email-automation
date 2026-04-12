package org.example.resumeemailautomation.config;

import java.io.InputStream;
import java.util.Properties;

public class EmailConfig {

    private final Properties props = new Properties();

    public EmailConfig() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("email.properties")) {
            if (in == null) {
                throw new RuntimeException("email.properties not found in src/main/resources");
            }
            props.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load email.properties: " + e.getMessage(), e);
        }
    }

    public String getUsername() {
        return props.getProperty("email.username", "").trim();
    }

    public String getPassword() {
        return props.getProperty("email.password", "").trim();
    }

    public String getHost() {
        return props.getProperty("smtp.host", "smtp.gmail.com").trim();
    }

    public String getPort() {
        return props.getProperty("smtp.port", "587").trim();
    }

    public String getAuth() {
        return props.getProperty("smtp.auth", "true").trim();
    }

    public String getStartTls() {
        return props.getProperty("smtp.starttls", "true").trim();
    }
}