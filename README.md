
# 🚀 NLP-Based Resume Analysis and Cold Email Automation System

## 📌 Overview

The **NLP-Based Resume Analysis and Cold Email Automation System** is a Java-based desktop application designed to simplify and automate the job application process for candidates.

Job seekers often spend significant time analyzing resumes, managing company and HR details, writing personalized cold emails, and tracking their applications.

This system combines **Natural Language Processing (NLP), Generative AI, and Email Automation** to make the job application workflow faster and more efficient.

The application helps candidates by:

- Automatically extracting candidate information from PDF and TXT resumes.
- Managing candidate profiles manually.
- Maintaining company and HR contact details.
- Importing multiple company records using CSV files.
- Generating personalized cold emails using dynamic templates.
- Improving email content using Google Gemini AI.
- Sending bulk emails with resume attachments.
- Maintaining email delivery history and status logs.

👉 The main goal is to reduce repetitive manual work and improve the efficiency of the job application process.

---

## 👤 Target Users

🎯 **Job Seekers / Candidates**

- Students applying for internships.
- Freshers applying for entry-level jobs.
- Professionals applying to multiple companies.
- Candidates contacting recruiters directly.

---

## 🎯 Key Features

### 📄 Resume Handling & NLP-Based Extraction

- Upload resumes in TXT and PDF formats.
- Extract resume text using Apache Tika and PDFBox.
- Automatically identify candidate information using Regex patterns.
- Use Google Gemini AI for intelligent fallback resume parsing.
- Extract structured information such as:
  - Name
  - Email
  - Phone Number
  - Skills
  - Domain
  - Education

### 👤 Candidate Profile Management

- Manually enter candidate information.
- Edit and update extracted resume details.
- Store candidate information in MySQL.
- Manage name, email, phone, skills, domain, and education.

### 🏢 Company & HR Management

- Add new company details.
- Update and delete company records.
- Store HR names and email addresses.
- Manage job roles.
- Perform CRUD operations using MySQL.

### 📥 CSV Bulk Import

- Import multiple company records using a CSV file.
- Automatically read company and HR details.
- Support four-column CSV format:
  - company_name
  - hr_name
  - email
  - role
- Skip CSV header rows.
- Automatically insert valid records into MySQL.

### ✉️ Cold Email Automation

- Generate personalized emails using dynamic templates.
- Automatically replace placeholders with candidate and company details.
- Preview emails before sending.
- Send emails to multiple companies using SMTP.
- Attach candidate resumes in PDF format.
- Maintain email delivery status.

### 🤖 AI Email Polisher (Google Gemini API)

- Improve email content using Generative AI.
- Rewrite email drafts in different tones:
  - Concise & Friendly
  - Formal & Professional
  - Polite Follow-up
- Preserve dynamic email placeholders while improving content.
- Generate more professional and personalized cold emails.

### 📊 Email History & Sent Logs

- Maintain a history of sent emails.
- Display SENT and FAILED email statuses.
- Store company email addresses.
- Record error details for failed attempts.
- Maintain email timestamps.
- Refresh email history directly from MySQL.

### 🧪 Automated Unit Testing

- Implemented JUnit 5 for automated testing.
- Manage dependencies and test execution using Apache Maven.
- Test dynamic email template replacement.
- Verify Gemini JSON response parsing.
- Handle missing JSON fields safely.

---

## ⚙️ How the System Works

1. Candidate uploads a resume in PDF or TXT format.
2. Apache Tika and PDFBox extract the resume text.
3. Regex patterns and Google Gemini AI extract structured candidate information.
4. Candidate reviews and manually updates the extracted profile.
5. Candidate adds company details manually or imports multiple companies using CSV.
6. The system generates personalized cold emails using dynamic templates.
7. Candidate can polish email content using Google Gemini AI.
8. Candidate previews the generated emails.
9. The system sends emails through SMTP with resume attachments.
10. Email delivery status, errors, and timestamps are stored in MySQL.
11. Candidate can view sent and failed emails through the Email History section.

---

## 💡 Core Concept

This project follows a **Hybrid NLP + Generative AI Approach**.

- 🤖 **Automatic Resume Parsing:** Uses Apache Tika, PDFBox, Regex, and Google Gemini AI to extract candidate information.
- ✍️ **Manual Profile Control:** Allows candidates to review, edit, and update extracted information.
- 📥 **Bulk Data Management:** Uses CSV import to add multiple company records efficiently.
- 🧠 **AI-Assisted Email Generation:** Uses Gemini AI to improve email content and customize its tone.
- 📊 **Automated Email Tracking:** Maintains sent and failed email records in MySQL.

👉 This combination provides automation while keeping candidates in control of their information and communication.

---

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Programming Language | Java |
| Java Version | JDK 17+ (tested on JDK 25) |
| GUI | Java Swing |
| Database | MySQL |
| Database Connectivity | MySQL Connector/J |
| NLP & Text Processing | Regex, Keyword Matching |
| AI Integration | Google Gemini API |
| Resume Parsing | Apache Tika, Apache PDFBox |
| Email Service | Jakarta Mail (JavaMail API), SMTP |
| Build Tool | Apache Maven |
| Testing Framework | JUnit 5 |
| IDE | IntelliJ IDEA |

---

## 📂 Project Structure

```text
src/
└── org/example/resumeemailautomation/
    ├── gui/
    ├── model/
    ├── nlp/
    ├── database/
    ├── email/
    └── main/

CompanyCsvImporter.java
AppUnitTests.java
pom.xml
```

---

## ⚙️ Setup Instructions

### 1. Clone Repository

```bash
git clone https://github.com/meghapatel25/resume-email-automation.git
```

### 2. Open in IDE

Open the cloned project using IntelliJ IDEA or another Java IDE.

### 3. Install Requirements

Make sure the following are installed:

- Java JDK 17 or newer.
- MySQL Server.
- Apache Maven.
- Active internet connection.

### 4. Configure MySQL Database

Create the database:

```sql
CREATE DATABASE resume_email_db;
```

Configure your MySQL username and password in the database connection settings.

### 5. Configure Gemini API

Set your Gemini API key as an environment variable:

```text
GEMINI_API_KEY=your_api_key
```

### 6. Configure Email Settings

Configure your SMTP server details and authenticated email credentials for sending emails.

### 7. Run the Application

Run:

```text
AppLauncher.java
```

Alternatively, use Maven to run automated tests:

```bash
.\mvnw.cmd test
```

---

## 🧪 Testing Results

The application was tested using manual test cases and automated JUnit 5 unit tests.

| Test ID | Test Scenario | Status |
|---|---|---|
| TC_001 | Launch application | ✅ Pass |
| TC_002 | Upload TXT/PDF resume | ✅ Pass |
| TC_003 | Save and load candidate profile | ✅ Pass |
| TC_004 | Company CRUD operations | ✅ Pass |
| TC_005 | CSV Bulk Import | ✅ Pass |
| TC_006 | AI Email Polishing | ✅ Pass |
| TC_007 | Preview and bulk email sending with attachment | ✅ Pass |
| TC_008 | Email History and Refresh Logs | ✅ Pass |
| TC_009 | JUnit 5 Template and JSON Unit Tests | ✅ Pass |

### Automated Testing Result

```text
Tests run: 3
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

---

## 📸 Screenshots

<img src="screenshots/Home.jpeg" width="40%" />
<img src="screenshots/profile.jpeg" width="40%" />
<img src="screenshots/Uploadresume.jpeg" width="40%" />
<img src="screenshots/Companies.jpeg" width="40%" />
<img src="screenshots/Send.jpeg" width="40%" />
<img src="screenshots/EmailHistory.jpeg" width="40%" />
```

---

## 📈 Future Enhancements

- Advanced AI-based resume analysis and information extraction.
- Resume scoring and job description matching.
- Email open and response tracking.
- Web-based application using React and a backend framework.
- Cloud database integration and deployment.
- Multi-user authentication and authorization.
- Advanced application analytics dashboard.

---

## 💡 Key Achievements

- Developed a candidate-focused desktop application using Java Swing.
- Integrated NLP techniques and Google Gemini AI for resume analysis.
- Migrated database storage from SQLite to MySQL.
- Implemented CSV Bulk Import for efficient company data management.
- Integrated AI-powered email polishing with multiple writing tones.
- Implemented bulk email sending with PDF resume attachments.
- Developed an Email History interface for tracking sent and failed emails.
- Successfully executed 3 automated JUnit 5 unit tests with zero failures.

---

## 👩‍💻 Developer

**Megha Subhash Patel**

Master of Computer Applications (MCA)

- GitHub: [meghapatel25](https://github.com/meghapatel25)
- LinkedIn: [Megha Patel](https://linkedin.com/in/megha-patel-58188b326/)

---

⭐ If you find this project useful, consider giving it a star!
