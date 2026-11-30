# Library Management System

A desktop **Library Management System** built with **Java Swing** and **Microsoft SQL Server**.
It provides a modern GUI for managing books, members and lending operations through a simple
CRUD workflow.

![Java](https://img.shields.io/badge/Java-8%2B-orange)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![SQL%20Server](https://img.shields.io/badge/Database-SQL%20Server-red)
![License](https://img.shields.io/badge/License-MIT-green)

---

## Features

### Authentication
- Login with an existing account.
- Register a new account (full name, username, password, confirmation).
- Input validation and friendly error dialogs.

### Book management (CRUD)
| Operation | Description |
|-----------|-------------|
| **Create** | Add a book with title, author and price. New books are marked as available. |
| **Read**   | View all books in a sortable table and search books by title. |
| **Update** | Update a book's title, author and price by book ID. |
| **Delete** | Delete a book by book ID. |

### Lending
- **Borrow Book** – marks a book as borrowed.
- **Return Book** – marks a book as available again.
- **Statistics** – displays the highest price, lowest price and total number of books.

---

## Tech Stack

- **Language:** Java 8 (compatible with newer JDKs)
- **GUI:** Java Swing / AWT
- **Database:** Microsoft SQL Server (JDBC)
- **Driver:** Microsoft JDBC Driver for SQL Server (`mssql-jdbc`)
- **Build:** Apache Ant / NetBeans project
- **Tests:** JUnit 4

---

## Project Structure

```
library_system/
├── src/
│   ├── LoginPage.java        # Login & registration window
│   ├── HomePage.java         # Dashboard, CRUD, borrow/return, statistics
│   └── DBConnection.java     # Central JDBC connection factory
├── test/
│   ├── HomePageTest.java
│   └── LoginPageTest.java
├── database/
│   ├── 01_schema.sql         # Creates LibraryDB, Books and Users tables
│   ├── 02_seed.sql           # Optional sample books
│   └── 03_create_login.sql   # Template for a least-privilege DB login
├── nbproject/                # NetBeans project metadata
├── lib/                      # Place the SQL Server JDBC jar here (not committed)
├── db.properties.example     # Database configuration template
├── build.xml                 # Ant build script
├── LICENSE
└── README.md
```

---

## Getting Started

### Prerequisites

- JDK 8 or newer
- NetBeans (recommended) or Apache Ant
- Microsoft SQL Server (Express is fine) and SQL Server Management Studio (optional)
- Microsoft JDBC Driver for SQL Server

### 1. Set up the database

Run the scripts in `database/` in this order using SSMS or `sqlcmd`:

1. `01_schema.sql` – creates the `LibraryDB` database and the `Books` / `Users` tables.
2. `02_seed.sql` – (optional) inserts sample books.
3. `03_create_login.sql` – creates the application login **after replacing the
   `<STRONG_PASSWORD>` placeholder**. The login gets only `db_datareader` and
   `db_datawriter` permissions.

> **Never commit real passwords.** The scripts in this repository contain placeholders only.

### 2. Install the JDBC driver

Download the driver from Microsoft, then copy the jar into `lib/`:

```
lib/mssql-jdbc-<version>.jre8.jar
```

Update `file.reference.mssql-jdbc` in `nbproject/project.properties` if your file name differs.

### 3. Configure the connection

Copy the template and fill in your local values:

```bash
cp db.properties.example db.properties
```

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=LibraryDB;encrypt=false;trustServerCertificate=true
db.username=your_db_user
db.password=your_db_password
```

`db.properties` is ignored by Git. You can also provide the values through environment
variables, which take precedence:

```bash
DB_URL="jdbc:sqlserver://localhost:1433;databaseName=LibraryDB;encrypt=false;trustServerCertificate=true"
DB_USERNAME="your_db_user"
DB_PASSWORD="your_db_password"
```

### 4. Build and run

**NetBeans**

1. *File → Open Project* and select this folder.
2. Confirm the JDBC jar is on the project's compile/runtime classpath.
3. Run the project or press **F6**.

**Command line (Ant)**

```bash
ant clean jar
java -cp "dist/LibrarySystem.jar;lib/*" LoginPage
```

On Linux/macOS use `:` instead of `;` as the classpath separator.

**Command line (javac)**

```bash
javac -d build/classes src/*.java
java -cp "build/classes;lib/*" LoginPage
```

### 5. Default entry point

`LoginPage` is the application entry point (`main` method). Register an account from the
registration tab, then log in to reach the dashboard (`HomePage`).

---

## Security Notes

- Database credentials are **not** stored in source code. They are read from
  `db.properties` or environment variables.
- `db.properties`, IDE user settings, build output and archives are excluded via `.gitignore`.
- Passwords are stored as plain text in the sample schema for teaching purposes.
  For production use, hash passwords (for example with BCrypt/Argon2) and use parameterized
  queries everywhere (the current data queries already use `PreparedStatement`).

---

## Author

**Yassen Aboelhassan**

## License

This project is licensed under the MIT License – see the [LICENSE](LICENSE) file.
