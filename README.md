# SmartPark EDU - Smart College Parking Management System

A production-ready Java Swing desktop application connected to local MySQL (XAMPP) via JDBC for managing college parking across Students, Faculty, and Administrators.

---

## 🛠️ Technology Stack
- **Java**: JDK 21
- **UI Framework**: Java Swing (Modern Dark Theme, Segoe UI)
- **Database**: MySQL (via XAMPP)
- **Connector**: MySQL Connector/J (`lib/mysql-connector-j-9.7.0.jar`)
- **IDE**: VS Code / Command Line

---

## 🎯 "FIRST REGISTER, THEN LOGIN" Workflow

The system supports creating new student/faculty accounts directly through the UI:

```text
       [ LOGIN SCREEN ]
              │
              ▼ (Click "REGISTER NEW USER")
      [ REGISTRATION SCREEN ]
              │
              ├── Enter Full Name
              ├── Enter Register No / Roll No (e.g. 21CS005)
              ├── Select Department (CSE, IT, CSBS, ECE, etc.)
              ├── Select Role (Student / Faculty)
              ├── Enter Phone Number & Email
              ├── Set Password & Confirm Password
              │
              ▼ (Click "REGISTER ACCOUNT")
      [ SAVED TO MYSQL DATABASE ]
              │
              ▼ (Auto-redirect to Login with Username pre-filled)
       [ LOGIN WITH NEW ACCOUNT ]
              │
              ▼
   [ PERSONALIZED STUDENT DASHBOARD ]
```

---

## 🔑 Demo Accounts (Already Seeded in Database)

If you want to log in immediately without registering:

| Role | Username / ID | Password | Access Details |
| :--- | :--- | :--- | :--- |
| **Student** | `student1` | `student123` | Alex Johnson (CSE Department) |
| **Admin** | `admin` | `admin123` | System Administrator (Full Privileges) |
| **Faculty** | `faculty1` | `faculty123` | Dr. Robert Smith (CSBS Department) |

---

## 🚀 How to Run the Application

### 1. Ensure MySQL is Running
Make sure **MySQL** is started in your **XAMPP Control Panel** (Port 3306).

### 2. Run from VS Code
1. Open folder `C:\Users\mukil\OneDrive\Desktop\SmartParkEDU` in VS Code.
2. Open [`src/App.java`](src/App.java).
3. Click the **Run** button (▶️ play icon at top-right).

### 3. Or Run via Terminal / PowerShell
```powershell
cd "C:\Users\mukil\OneDrive\Desktop\SmartParkEDU"

# Compile
$sources = (Get-ChildItem -Recurse -Filter "*.java" src | ForEach-Object { $_.FullName }); javac -cp "lib/mysql-connector-j-9.7.0.jar;src" -d bin $sources

# Run
java -cp "bin;lib/mysql-connector-j-9.7.0.jar" App
```
