import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC database configuration loading and MySQL connections.
 *
 * <p>Configuration is resolved in the following order:
 * <ol>
 *     <li>Explicit credentials passed via constructor (useful for automated testing)</li>
 *     <li>Environment variables: {@code SWYNEX_DB_URL}, {@code SWYNEX_DB_USER}, {@code SWYNEX_DB_PASSWORD}</li>
 *     <li>Local {@code db.properties} file in the working directory</li>
 *     <li>Classpath resource {@code /db.properties}</li>
 * </ol>
 */
public class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final String ENV_URL = "SWYNEX_DB_URL";
    private static final String ENV_USER = "SWYNEX_DB_USER";
    private static final String ENV_PASSWORD = "SWYNEX_DB_PASSWORD";
    private static final String PLACEHOLDER_USER = "your_mysql_username";
    private static final String PLACEHOLDER_PASSWORD = "your_mysql_password";

    private final DbConfig explicitConfig;

    private record DbConfig(String url, String username, String password) {
    }

    /**
     * Creates a DBConnection instance that loads settings from environment variables
     * or {@code db.properties}.
     */
    public DBConnection() {
        this.explicitConfig = null;
    }

    /**
     * Creates a DBConnection instance with explicit JDBC connection parameters.
     *
     * @param url      JDBC connection URL
     * @param username database username
     * @param password database password
     */
    public DBConnection(String url, String username, String password) {
        this.explicitConfig = new DbConfig(url, username, password == null ? "" : password);
    }

    /**
     * Opens and returns a new JDBC {@link Connection}.
     * Callers are responsible for closing the connection (preferably via try-with-resources).
     *
     * @return an active JDBC connection
     * @throws SQLException if configuration is missing/invalid or the database cannot be reached
     */
    public Connection getConnection() throws SQLException {
        DbConfig config = (explicitConfig != null) ? explicitConfig : loadDatabaseConfig();
        validateConfig(config);

        try {
            return DriverManager.getConnection(config.url(), config.username(), config.password());
        } catch (SQLException ex) {
            throw new SQLException(
                    "Unable to connect to database at [" + sanitizeUrl(config.url())
                            + "]. Verify MySQL is running, the schema exists, and credentials are valid. Cause: "
                            + ex.getMessage(),
                    ex.getSQLState(),
                    ex.getErrorCode(),
                    ex);
        }
    }

    /**
     * Tests whether a valid database connection can be established.
     *
     * @return {@code true} if the connection succeeds and passes validation within 5 seconds
     * @throws SQLException if connecting fails
     */
    public boolean testConnection() throws SQLException {
        try (Connection connection = getConnection()) {
            return connection != null && connection.isValid(5);
        }
    }

    private DbConfig loadDatabaseConfig() throws SQLException {
        String envUrl = System.getenv(ENV_URL);
        if (envUrl != null && !envUrl.isBlank()) {
            String envUser = System.getenv(ENV_USER);
            String envPass = System.getenv(ENV_PASSWORD);
            return new DbConfig(
                    envUrl.trim(),
                    envUser == null ? "" : envUser.trim(),
                    envPass == null ? "" : envPass);
        }

        Properties properties = loadProperties();
        return new DbConfig(
                getTrimmedProperty(properties, "db.url"),
                getTrimmedProperty(properties, "db.username"),
                properties.getProperty("db.password", ""));
    }

    private Properties loadProperties() throws SQLException {
        Properties properties = new Properties();
        Path localPath = Path.of(PROPERTIES_FILE);

        if (Files.isRegularFile(localPath)) {
            try (InputStream in = Files.newInputStream(localPath)) {
                properties.load(in);
                return properties;
            } catch (IOException ex) {
                throw new SQLException("Failed to read " + localPath.toAbsolutePath() + ": " + ex.getMessage(), ex);
            }
        }

        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new SQLException(
                        "Database configuration not found. Copy db.properties.example to db.properties "
                                + "and set your MySQL credentials, or set SWYNEX_DB_URL, SWYNEX_DB_USER, and SWYNEX_DB_PASSWORD.");
            }
            properties.load(in);
            return properties;
        } catch (IOException ex) {
            throw new SQLException("Failed to load classpath resource " + PROPERTIES_FILE + ": " + ex.getMessage(), ex);
        }
    }

    private void validateConfig(DbConfig config) throws SQLException {
        if (config.url() == null || config.url().isBlank()) {
            throw new SQLException("Database configuration error: 'db.url' must not be empty.");
        }
        if (config.username() == null || config.username().isBlank()) {
            throw new SQLException("Database configuration error: 'db.username' must not be empty.");
        }
        if (PLACEHOLDER_USER.equals(config.username()) || PLACEHOLDER_PASSWORD.equals(config.password())) {
            throw new SQLException(
                    "Database configuration still uses example placeholders. "
                            + "Update db.properties with your actual local MySQL username and password.");
        }
    }

    private static String getTrimmedProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        return value == null ? "" : value.trim();
    }

    private static String sanitizeUrl(String url) {
        int queryIndex = url.indexOf('?');
        return queryIndex > 0 ? url.substring(0, queryIndex) : url;
    }
}
