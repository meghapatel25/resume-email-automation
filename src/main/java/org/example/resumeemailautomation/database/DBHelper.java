package org.example.resumeemailautomation.database;

import org.example.resumeemailautomation.model.Company;
import org.example.resumeemailautomation.model.UserProfile;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBHelper {

    // =========================================================
    //                    DATABASE PATH
    // =========================================================
    private static final String DB_URL = "jdbc:sqlite:" + getDbPath();

    private static String getDbPath() {
        String dir = System.getProperty("user.home") + "/ResumeEmailAutomationDB";
        java.io.File folder = new java.io.File(dir);
        if (!folder.exists()) folder.mkdirs();
        return dir + "/resume_email.db";
    }

    public static String getDatabaseFilePath() {
        return getDbPath();
    }

    static {
        createTables();
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // =========================================================
    //                    TABLE CREATION
    // =========================================================
    private static void createTables() {
        try (Connection con = connect();
             Statement st = con.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS companies(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    company_name TEXT NOT NULL,
                    hr_name TEXT,
                    email TEXT NOT NULL,
                    role TEXT
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS user_profile(
                    id INTEGER PRIMARY KEY CHECK(id=1),
                    name TEXT,
                    email TEXT,
                    phone TEXT,
                    domain TEXT,
                    skills TEXT,
                    education TEXT
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS email_logs(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    company_email TEXT,
                    status TEXT,
                    error TEXT,
                    sent_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    //                    COMPANIES CRUD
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
            String role
    ) {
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
                        rs.getString("role")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================
    //                    USER PROFILE
    // =========================================================

    public static void saveUserProfile(UserProfile profile) {

        String sql = """
            INSERT INTO user_profile(id, name, email, phone, domain, skills, education)
            VALUES(1,?,?,?,?,?,?)
            ON CONFLICT(id) DO UPDATE SET
                name=excluded.name,
                email=excluded.email,
                phone=excluded.phone,
                domain=excluded.domain,
                skills=excluded.skills,
                education=excluded.education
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
                        rs.getString("education")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // =========================================================
    //                    EMAIL LOGS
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
}
