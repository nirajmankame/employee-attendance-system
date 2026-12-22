# Employee Attendance System

A role-based Employee Attendance System built with **Java (Swing & JDBC)**, **MySQL**, and a companion **HTML/CSS** dashboard preview. Supports secure salted SHA-256 authentication, real-time clock-in/out tracking, employee management, and zero-dependency **CSV**, **Excel (`.xls`)**, and **PDF** report exports.

## Features
- **Role-Based Access Control (`ADMIN` & `EMPLOYEE`)**: Separate dashboards and permissions.
- **Real-Time Clock-In / Clock-Out**: Automatically computes total hours worked and marks `PRESENT`, `LATE`, or `HALF_DAY` status.
- **Employee CRUD (Admin)**: Add and remove employee records directly from the Swing UI.
- **Report Exporting**: Generate Excel-compatible `.csv`, formatted SpreadsheetML `.xls`, and valid `.pdf` reports without external reporting JARs.
- **Prepared Statements & Salted SHA-256 Hashing**: Protects against SQL injection and avoids plaintext password storage.
- **Companion HTML/CSS Dashboard**: Responsive static UI preview located in `web/index.html`.

## Project Structure
```text
employee-attendance-system/
├── config/
│   └── db.properties.example   # Sample DB config (copy to db.properties)
├── sql/
│   └── schema.sql              # MySQL schema and sample seed data
├── src/com/attendance/
│   ├── Main.java               # Entry point
│   ├── dao/                    # JDBC Data Access Objects
│   ├── model/                  # Domain models (User, Employee, AttendanceRecord)
│   ├── ui/                     # Swing Login, Admin & Employee dashboards
│   └── util/                   # DBConnection, PasswordUtil, ReportExporter
└── web/
    ├── index.html              # Static HTML/CSS dashboard preview
    └── styles.css
```

## Prerequisites
- **JDK 17+**
- **MySQL 8+**
- **MySQL Connector/J** (`mysql-connector-j-*.jar`) placed inside `lib/`

## Setup & Run
1. **Initialize the database**:
   ```sql
   mysql -u root -p < sql/schema.sql
   ```
2. **Configure database credentials** (choose either option):
   - Copy `config/db.properties.example` to `config/db.properties` and update your password, **or**
   - Set environment variables `DB_URL`, `DB_USER`, and `DB_PASSWORD`.
3. **Compile the Java sources**:
   ```bash
   javac -d out src/com/attendance/*.java src/com/attendance/*/*.java
   ```
4. **Create a hashed Admin/Employee account**:
   ```bash
   java -cp out com.attendance.util.PasswordUtil YourStrongPassword
   ```
   Insert the generated salt and hash into the `users` table in MySQL.
5. **Run the application**:
   - Windows: `java -cp "out;lib/*" com.attendance.Main`
   - Linux/macOS: `java -cp "out:lib/*" com.attendance.Main`
6. **Preview the HTML/CSS dashboard**:
   Open `web/index.html` in any web browser.
