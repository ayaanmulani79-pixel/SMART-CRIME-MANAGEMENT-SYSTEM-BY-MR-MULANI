# Crime Record Management System (CRMS)

A comprehensive **Java-based Crime Record Management System** with MySQL database integration, featuring a modern dark-themed Swing GUI.

## 📁 Project Structure

```
CRMS/
├── backend/                    # Backend Layer
│   └── src/
│       └── backend/
│           ├── DatabaseConnection.java   # MySQL connection manager
│           ├── User.java                 # User model
│           ├── CrimeRecord.java          # Crime record model
│           ├── UserDAO.java              # User data access (login/signup)
│           ├── CrimeRecordDAO.java       # Crime CRUD operations
│           └── DataSeeder.java           # Seeds 50 sample records
│
├── frontend/                   # Frontend Layer (Java Swing GUI)
│   └── src/
│       └── frontend/
│           ├── CRMSApp.java              # Main entry point
│           ├── LoginFrame.java           # Login screen
│           ├── SignupFrame.java          # Registration screen
│           ├── MainDashboard.java        # Main dashboard + CRUD
│           └── UIUtils.java              # UI styling utilities
│
├── sql/                        # Database Scripts
│   ├── schema.sql              # Table creation script
│   └── sample_data.sql         # 50 sample records
│
├── lib/                        # Dependencies
│   └── mysql-connector-j-8.3.0.jar
│
├── compile.bat                 # Compile script
├── run.bat                     # Run script
└── README.md                   # This file
```

## 🚀 How to Run

### Prerequisites
- **Java JDK 17+** installed
- **MySQL Server** running on localhost:3306
- MySQL root password: (your own MySQL root password)

### Steps

1. **Compile the project:**
   ```
   compile.bat
   ```

2. **Run the application:**
   ```
   run.bat
   ```

### Or via command line:
```bash
# Compile
javac -cp "lib/mysql-connector-j-8.3.0.jar" -d build backend/src/backend/*.java
javac -cp "lib/mysql-connector-j-8.3.0.jar;build" -d build frontend/src/frontend/*.java

# Run
java -cp "lib/mysql-connector-j-8.3.0.jar;build" frontend.CRMSApp
```

## 🔐 Default Login Credentials

| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin123  | ADMIN |

## ✨ Features

- **Authentication System** - Signup & Login with SHA-256 password hashing
- **Dashboard** - Real-time statistics cards showing record counts by status
- **Crime Records CRUD** - Add, View, Edit, Delete crime records
- **Search** - Real-time search across FIR number, crime type, victim, suspect, location
- **50 Sample Records** - Pre-loaded diverse crime data for demonstration
- **Dark Theme UI** - Modern, professional dark-themed interface
- **Status Tracking** - REGISTERED, UNDER_INVESTIGATION, ARRESTED, CHARGESHEETED, CLOSED
- **Severity Levels** - LOW, MEDIUM, HIGH, CRITICAL with color coding

## 🗄️ Database

- **Database Name:** crms_db
- **Tables:** users, crime_records
- Auto-creates database and tables on first run
- Auto-seeds 50 sample records if database is empty

## 🛠️ Technology Stack

- **Language:** Java 17+
- **GUI:** Java Swing
- **Database:** MySQL 8.x
- **JDBC Driver:** MySQL Connector/J 8.3.0
