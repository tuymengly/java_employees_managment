# Employee Management System

A Java Swing desktop application for managing employee records and staff attendance. The application connects to a MySQL database and provides a dashboard, employee management tools, and attendance tracking.

## Features

- **Dashboard** – view employee and workforce information.
- **Employee management** – add, view, edit, delete, and search employee records.
- **Employee details** – maintain additional staff information such as contact details, position, employment type, working hours, salary, overtime, and bonus.
- **Attendance management** – record daily attendance, check-in/check-out times, and notes.
- **Attendance history** – review staff attendance records.
- **Login** – sign in before accessing the application.

## Tech Stack

- Java (Swing)
- MySQL
- JDBC
- MySQL Connector/J

## Requirements

- Windows
- JDK 17 or newer
- XAMPP with MySQL enabled
- A Java-compatible IDE (optional)

The included batch files use the default XAMPP installation path: `C:\xampp\mysql\bin\mysql.exe`.

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/tuymengly/java_employees_managment.git
cd java_employees_managment
```

### 2. Start MySQL

1. Open the XAMPP Control Panel.
2. Start **MySQL**.
3. Make sure the MySQL service is listening on port `3306`, unless you update the project configuration.

### 3. Create and seed the database

From the project directory, run:

```bat
setup-database.bat
```

This script creates the `employees_java_swing` database, sets up the staff, staff-details, attendance, and users tables, and loads sample data.

The script expects the default XAMPP MySQL path and a local MySQL `root` account with no password. If your MySQL installation is different, update the `MYSQL` path and connection details in the setup script before running it.

### 4. Configure the database connection

Open `config/database.properties` and update the values for your MySQL installation:

```properties
db.host=localhost
db.port=3306
db.name=employees_java_swing
db.table=staff
db.user=root
db.password=
```

For a local development setup, `localhost` is normally correct. Replace the username and password with the credentials configured on your own MySQL server.

### 5. Compile the application

```bat
compile.bat
```

The script compiles the Java source files into the `bin` directory and uses the MySQL Connector/J library in `lib`.

### 6. Run the application

```bat
run.bat
```

The application should open the sign-in window. Use an account created in the database's `users` table.

## Alternative Sample Database

For a smaller sample dataset, run:

```bat
setup-short-database.bat
```

This loads the short sample dataset instead of the full sample dataset. Run it only when you want to initialize or replace the sample database contents.

## Project Structure

```text
java_employees_managment/
├── config/                 # Database connection configuration
├── database/               # SQL schema and sample-data scripts
├── lib/                    # JDBC driver libraries
├── src/
│   └── com/employeemgmt/
│       ├── database/       # Database connection and data access
│       ├── model/          # Employee, attendance, and user models
│       └── ui/              # Swing screens and dialogs
├── bin/                    # Compiled classes (generated)
├── compile.bat             # Compile the application
├── run.bat                 # Run the application
├── setup-database.bat      # Create and seed the full database
└── setup-short-database.bat
                            # Create and seed a smaller sample database
```

## Database

The default database name is `employees_java_swing`. The main tables are:

| Table | Purpose |
|---|---|
| `staff` | Core employee records |
| `staff_details` | Extended employee profile and salary information |
| `attendance` | Daily attendance records |
| `users` | Application login accounts |

SQL setup and sample-data files are available in the `database/` directory.

## Security Notes

This repository is configured for local development and demonstration. Before using it with real employee data:

- Replace default/demo database and application credentials.
- Do not use a MySQL `root` account with an empty password.
- Do not expose MySQL port `3306` to the public internet.
- Review the remote MySQL setup script before using it; it grants broad remote access and is not a secure production configuration.
- Use strong password handling and appropriate access controls for real users and employee data.

## License

No license is currently specified. Contact the repository owner before reusing or distributing this project.

## About This Project

This project was developed as our **university final team project** for the Java Programming course at the **Royal University of Phnom Penh (RUPP)**.

The main purpose of this project was to apply what we learned about **Java programming and Java Swing** by building a desktop-based Employee Management System.

We worked as a team to develop this application, using AI tools to assist us with coding, problem-solving, debugging, and improving the user interface.

Through this project, we gained practical experience in Java development, GUI design, database integration, and teamwork.
