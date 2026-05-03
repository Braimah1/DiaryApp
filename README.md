# 📝 Mini Diary App (JavaFX + MySQL) — Prototype Project

A desktop diary application built using **JavaFX**, **JDBC**, and **MySQL**.  
This is my first full-stack-style Java project that implements authentication, database integration, and full CRUD functionality.

The goal of this project was to understand how real applications connect a UI to a database and manage user-specific data.

---

## 🚀 Features

### 🔐 Authentication System
- User Sign Up (first name, last name, username, password)
- User Login validation using MySQL
- Username uniqueness check
- Error handling for incorrect credentials

---

### 🗓️ Diary System (CRUD)
- Create diary entry for a specific date
- Read existing notes automatically when a date is selected
- Update notes if entry already exists
- Delete diary entry for a selected date

---

### 👤 User Features
- Auto-load today's date on login
- Display logged-in username
- User information page (profile view)
- Change password functionality
- Delete account (removes both user + all diary entries)
- Logout system with scene switching

---

### 🖥️ UI / Navigation
- JavaFX multi-scene navigation (FXML-based)
- Splash screen (database initialization)
- Login / Signup split interface
- Diary dashboard screen
- User info screen

---

## 🧠 Tech Stack

- Java (OOP)
- JavaFX (FXML)
- MySQL
- JDBC (PreparedStatement)
- Scene Builder (FXML design)
- MVC-style structure (basic implementation)

---

## 🗄️ Database Structure

This project uses two main tables:

### 🔹 loginsignup
Stores user credentials:
```sql
CREATE TABLE loginsignup (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sFirstName VARCHAR(50),
    sLastName VARCHAR(50),
    sUserName VARCHAR(50) UNIQUE,
    sPassword VARCHAR(100)
);

🔹 userdata

Stores diary entries:

CREATE TABLE userdata (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    entry_date DATE,
    notes TEXT,
    FOREIGN KEY (user_id) REFERENCES loginsignup(id)
);

⚙️ Project Setup
1. Clone Repository
git clone https://github.com/YOUR_USERNAME/DiaryApp.git
2. Create Database
Open MySQL Workbench
Create database:
CREATE DATABASE braimahdiarydatabase;
Run the SQL schema above
3. Configure Database Connection

Create a file in the project root:

db.properties

Add your local credentials:

db.url=jdbc:mysql://localhost:3306/braimahdiarydatabase
db.username=root
db.password=your_password

⚠️ This file is ignored using .gitignore for security.

4. Run Project
Open in IntelliJ IDEA (or Eclipse)
Run App.java
Login or create a new account
📁 Project Structure
src/
 ├── ControllerPackage/
 │    ├── App.java
 │    ├── LoginController.java
 │    ├── SplashController.java
 │    ├── UserPage.java
 │    ├── UserInfo.java
 │
 ├── db/
 │    ├── ConnectDb.java
 │    ├── DB.java
 │
 ├── resources/
 │    ├── FXML files
 │
db.properties (ignored)
schema.sql
.gitignore

