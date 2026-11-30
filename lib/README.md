# Libraries

The application needs the **Microsoft JDBC Driver for SQL Server** at runtime.

1. Download the driver from Microsoft:
   <https://learn.microsoft.com/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server>
2. Copy `mssql-jdbc-<version>.jre8.jar` (or a newer Java version) into this folder.
3. Make sure the file name in `nbproject/project.properties` under
   `file.reference.mssql-jdbc` matches the jar you copied.

JAR files are ignored by Git, so every developer supplies their own copy.
