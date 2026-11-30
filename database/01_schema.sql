-- ============================================================
-- Library Management System - schema (Microsoft SQL Server)
-- Creates the LibraryDB database and its tables.
-- ============================================================

IF DB_ID(N'LibraryDB') IS NULL
BEGIN
    CREATE DATABASE LibraryDB;
END
GO

USE LibraryDB;
GO

-- Members / administrators who can log in to the application.
IF OBJECT_ID(N'dbo.Users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Users
    (
        UserID   INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        FullName NVARCHAR(100)     NOT NULL,
        Username NVARCHAR(50)      NOT NULL UNIQUE,
        Password NVARCHAR(255)     NOT NULL
    );
END
GO

-- Books managed by the application.
IF OBJECT_ID(N'dbo.Books', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Books
    (
        BookID     INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        Title      NVARCHAR(100)     NOT NULL,
        Author     NVARCHAR(100)     NOT NULL,
        Price      FLOAT             NOT NULL CONSTRAINT DF_Books_Price DEFAULT (0),
        IsBorrowed BIT               NOT NULL CONSTRAINT DF_Books_IsBorrowed DEFAULT (0)
    );
END
GO

-- Speeds up the title search used by the Search Books screen.
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = N'IX_Books_Title' AND object_id = OBJECT_ID(N'dbo.Books')
)
BEGIN
    CREATE INDEX IX_Books_Title ON dbo.Books (Title);
END
GO
