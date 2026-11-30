import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central JDBC connection factory.
 *
 * <p>Connection settings are loaded from {@code db.properties} in the working
 * directory (or from the classpath). Environment variables {@code DB_URL},
 * {@code DB_USERNAME} and {@code DB_PASSWORD} override the file values.</p>
 */
public final class DBConnection {

    private static final String CONFIG_FILE = "db.properties";
    private static final Properties PROPERTIES = loadProperties();

    private DBConnection() {
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream in = new FileInputStream(CONFIG_FILE)) {
            properties.load(in);
        } catch (IOException ignored) {
            try (InputStream in = DBConnection.class.getResourceAsStream("/" + CONFIG_FILE)) {
                if (in != null) {
                    properties.load(in);
                }
            } catch (IOException ignoredToo) {
                // No configuration file found; environment variables or defaults are used.
            }
        }
        return properties;
    }

    private static String value(String environmentKey, String propertyKey, String fallback) {
        String value = System.getenv(environmentKey);
        if (value == null || value.trim().isEmpty()) {
            value = PROPERTIES.getProperty(propertyKey);
        }
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }

    /**
     * Opens a new connection to the library database.
     *
     * @return an open JDBC connection
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        String url = value(
                "DB_URL",
                "db.url",
                "jdbc:sqlserver://localhost:1433;databaseName=LibraryDB;encrypt=false;trustServerCertificate=true");

        return DriverManager.getConnection(
                url,
                value("DB_USERNAME", "db.username", ""),
                value("DB_PASSWORD", "db.password", ""));
    }
}
