package org.example.resumeemailautomation.database;

import org.example.resumeemailautomation.model.Company;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class CompanyCsvImporter {

    public static List<Company> readCompaniesFromCsv(File csvFile) throws Exception {
        List<Company> companies = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (line.isBlank())
                    continue;

                // Skip header row if present
                if (isFirstLine && line.toLowerCase().contains("email")) {
                    isFirstLine = false;
                    continue;
                }
                isFirstLine = false;

                String[] parts = line.split(",", -1);
                if (parts.length < 4)
                    continue;

                String companyName = parts[0].trim();
                String hrName = parts[1].trim();
                String email = parts[2].trim();
                String role = parts[3].trim();

                if (!email.isBlank()) {
                    // Use 0 as temporary ID (MySQL auto-generates the real ID on insert)
                    companies.add(new Company(0, companyName, hrName, email, role));
                }
            }
        }
        return companies;
    }
}