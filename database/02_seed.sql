-- ============================================================
-- Optional sample data for the Library Management System.
-- Run after 01_schema.sql.
-- ============================================================

USE LibraryDB;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.Books)
BEGIN
    INSERT INTO dbo.Books (Title, Author, Price, IsBorrowed) VALUES
        (N'Clean Code', N'Robert C. Martin', 250, 0),
        (N'The Pragmatic Programmer', N'Andrew Hunt', 300, 0),
        (N'Design Patterns', N'Erich Gamma', 420, 0);
END
GO
