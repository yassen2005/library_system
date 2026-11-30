-- ============================================================
-- Application login template (least privilege).
--
-- Run as a SQL Server administrator AFTER 01_schema.sql.
-- Replace <STRONG_PASSWORD> with a strong, unique password.
-- NEVER commit the real password to source control.
-- ============================================================

USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'library_user')
BEGIN
    CREATE LOGIN library_user WITH PASSWORD = N'<STRONG_PASSWORD>';
END
GO

USE LibraryDB;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'library_user')
BEGIN
    CREATE USER library_user FOR LOGIN library_user;
END
GO

ALTER ROLE db_datareader ADD MEMBER library_user;
ALTER ROLE db_datawriter ADD MEMBER library_user;
GO
