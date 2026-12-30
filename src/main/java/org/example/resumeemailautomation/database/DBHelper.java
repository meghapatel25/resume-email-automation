package org.example.resumeemailautomation.database;

import org.example.resumeemailautomation.model.Company;
import org.example.resumeemailautomation.model.UserProfile;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBHelper {

    // =========================================================
    // MYSQL CONNECTION
    // =========================================================
    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/resume_email_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = System.getenv("DB_PASSWORD");

    public static String getDatabaseFilePath() {
        return "MySQL: 127.0.0.1:3306/resume_email_db";
    }

    static {
        createTables();
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // =========================================================
    // TABLE CREATION
    // =========================================================
    private static void createTables() {
        try (Connection con = connect();
                Statement st = con.createStatement()) {

            st.execute("""
                        CREATE TABLE IF NOT EXISTS companies (
                            id INT PRIMARY KEY AUTO_INCREMENT,
                            company_name VARCHAR(255) NOT NULL,
                            hr_name VARCHAR(255),
                            email VARCHAR(255) NOT NULL,
                            role VARCHAR(255)
                        )
                    """);

            st.execute("""
                        CREATE TABLE IF NOT EXISTS user_profile (
                            id INT PRIMARY KEY CHECK (id = 1),
                            name VARCHAR(255),
                            email VARCHAR(255),
                            phone VARCHAR(50),
                            domain VARCHAR(255),
                            skills TEXT,
                            education TEXT
                        )
                    """);

            st.execute("""
                        CREATE TABLE IF NOT EXISTS email_logs (
                            id INT PRIMARY KEY AUTO_INCREMENT,
                            company_email VARCHAR(255),
                            status VARCHAR(100),
                            error TEXT,
                            sent_at DATETIME DEFAULT CURRENT_TIMESTAMP
                        )
                    """);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    // COMPANIES CRUD
    // =========================================================

    public static void insertCompany(String companyName, String hrName, String email, String role) {
        String sql = "INSERT INTO companies(company_name, hr_name, email, role) VALUES(?,?,?,?)";

        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, companyName);
            ps.setString(2, hrName);
            ps.setString(3, email);
            ps.setString(4, role);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateCompany(
            int id,
            String companyName,
            String hrName,
            String email,
            String role) {
        String sql = """
                    UPDATE companies
                    SET company_name = ?,
                        hr_name = ?,
                        email = ?,
                        role = ?
                    WHERE id = ?
                """;

        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, companyName);
            ps.setString(2, hrName);
            ps.setString(3, email);
            ps.setString(4, role);
            ps.setInt(5, id);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteCompany(int id) {
        String sql = "DELETE FROM companies WHERE id=?";

        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Company> getAllCompanies() {
        List<Company> list = new ArrayList<>();
        String sql = "SELECT * FROM companies ORDER BY id DESC";

        try (Connection con = connect();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Company(
                        rs.getInt("id"),
                        rs.getString("company_name"),
                        rs.getString("hr_name"),
                        rs.getString("email"),
                        rs.getString("role")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================
    // USER PROFILE
    // =========================================================

    public static void saveUserProfile(UserProfile profile) {
        String sql = """
                    INSERT INTO user_profile(id, name, email, phone, domain, skills, education)
                    VALUES(1,?,?,?,?,?,?)
                    ON DUPLICATE KEY UPDATE
                        name = VALUES(name),
                        email = VALUES(email),
                        phone = VALUES(phone),
                        domain = VALUES(domain),
                        skills = VALUES(skills),
                        education = VALUES(education)
                """;

        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, profile.getName());
            ps.setString(2, profile.getEmail());
            ps.setString(3, profile.getPhone());
            ps.setString(4, profile.getDomain());
            ps.setString(5, profile.getSkills());
            ps.setString(6, profile.getEducation());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static UserProfile getUserProfile() {
        String sql = "SELECT * FROM user_profile WHERE id=1";

        try (Connection con = connect();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return new UserProfile(
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("domain"),
                        rs.getString("skills"),
                        rs.getString("education"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // =========================================================
    // EMAIL LOGS
    // =========================================================

    public static void logEmail(String email, String status, String error) {
        String sql = "INSERT INTO email_logs(company_email, status, error) VALUES(?,?,?)";

        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, status);
            ps.setString(3, error);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<String[]> getEmailLogs() {
        List<String[]> logs = new ArrayList<>();
        String sql = "SELECT id, company_email, status, error, sent_at FROM email_logs ORDER BY id DESC";

        try (Connection con = connect();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                logs.add(new String[] {
                        String.valueOf(rs.getInt("id")),
                        rs.getString("company_email"),
                        rs.getString("status"),
                        rs.getString("error") == null ? "-" : rs.getString("error"),
                        rs.getString("sent_at") == null ? "-" : rs.getString("sent_at")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return logs;
    }
}