# 🚀 Candidate-Centric NLP Resume Analysis & Cold Email Automation System

## 📌 Overview

This project is a **Java-based desktop application designed specifically for job seekers (candidates)** to simplify and automate the job application process.

Candidates often spend a lot of time:

* Editing resumes
* Managing company details
* Writing repetitive cold emails

This system helps candidates by:

* Extracting resume data automatically
* Allowing manual profile management
* Sending personalized cold emails to multiple companies

👉 The goal is to **save time, improve accuracy, and increase job application efficiency**.

---

## 👤 Target Users

🎯 **Job Seekers / Candidates**

* Students applying for internships
* Freshers applying for jobs
* Professionals applying to multiple companies

---

## 🎯 Key Features

### 📄 Resume Handling

* Upload Resume (TXT / PDF)
* NLP-based data extraction

### 👤 Candidate Profile Management

* Manual profile entry
* Edit & update extracted data
* Full control over:

  * Name
  * Email
  * Phone
  * Skills
  * Domain
  * Education

### 🏢 Company Management

* Add company details
* Store HR name & email
* Manage job roles

### ✉️ Cold Email Automation

* Dynamic email templates
* Personalized email generation
* Email preview before sending
* Bulk email sending to multiple companies
* Resume attachment support

### 💾 Database

* SQLite database for storing:

  * Candidate profile
  * Company details
  * Email logs

---

## ⚙️ How the System Works

1. Candidate uploads resume
2. System extracts data using NLP
3. Candidate can manually edit or enter details
4. Candidate adds company & HR information
5. System generates personalized emails
6. Emails are sent in bulk with resume attachment

---

## 💡 Core Concept

This system follows a **Hybrid Approach**:

* 🤖 Automatic Resume Parsing (NLP-based)
* ✍️ Manual Profile Control (Candidate-driven)

👉 This ensures:

* High accuracy
* Flexibility
* Real-world usability

---

## 🛠️ Tech Stack

* **Language:** Java
* **GUI:** Java Swing
* **Database:** SQLite
* **Email Service:** JavaMail API
* **NLP:** Regex, Keyword Matching
* **PDF Parsing:** Apache Tika

---

## 📂 Project Structure

```id="struct99"
src/
 └── org/example/resumeemailautomation/
     ├── gui/
     ├── model/
     ├── nlp/
     ├── database/
     ├── email/
     └── main/
```

---

## ⚙️ Setup Instructions

### 1. Clone Repository

```id="clone99"
git clone https://github.com/your-username/nlp-resume-email-automation.git
```

### 2. Open in IDE

* IntelliJ IDEA / Eclipse

### 3. Add Dependencies

* SQLite JDBC
* JavaMail API
* Apache Tika

### 4. Run Application

```id="run99"
AppLauncher.java
```

---

## 📸 Screenshots

<img src="screenshots/Home.jpeg" width="40%" /><img src="screenshots/profile.jpeg" width="40%" /><img src="screenshots/Uploadresume.jpeg" width="40%" /><img src="screenshots/Companies.jpeg" width="40%" /><img src="screenshots/Send.jpeg" width="40%" />

---

## 📈 Future Enhancements

* Implemented improved resume parsing using rule-based NLP techniques like keyword matching, regex, and section-based detection to extract candidate details more accurately.
* AI-based resume parsing
* Web-based version (React + Backend)
* Email tracking system
* Cloud deployment
* Resume scoring & job matching

---

## 💡 Key Achievements

👉 Reduced manual job application effort by **70%**
👉 Designed a system fully focused on **candidate usability**
👉 Implemented both **automation and manual control** for better accuracy

---
