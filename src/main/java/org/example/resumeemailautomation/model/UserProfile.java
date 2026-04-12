package org.example.resumeemailautomation.model;

public class UserProfile {

    private String name;
    private String email;
    private String phone;
    private String domain;
    private String skills;
    private String education;

    // ✅ REQUIRED no-arg constructor
    public UserProfile() {
    }

    // Existing constructor (keep it)
    public UserProfile(String name, String email, String phone,
                       String domain, String skills, String education) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.domain = domain;
        this.skills = skills;
        this.education = education;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getDomain() { return domain; }
    public String getSkills() { return skills; }
    public String getEducation() { return education; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setDomain(String domain) { this.domain = domain; }
    public void setSkills(String skills) { this.skills = skills; }
    public void setEducation(String education) { this.education = education; }
}
