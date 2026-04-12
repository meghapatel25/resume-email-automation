package org.example.resumeemailautomation.model;

public class Company {
    private int id;
    private String companyName;
    private String hrName;
    private String email;
    private String role;

    public Company(int id, String companyName, String hrName, String email, String role) {
        this.id = id;
        this.companyName = companyName;
        this.hrName = hrName;
        this.email = email;
        this.role = role;
    }

    public int getId() { return id; }
    public String getCompanyName() { return companyName; }
    public String getHrName() { return hrName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}