package medialearnhub.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {

    private static final String DB_URL = "jdbc:sqlite:medialearnhub.db";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DB_URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public static void initialize() throws SQLException, IOException {
        try (Connection connection = getConnection()) {
            runSchema(connection);
        }
    }

    private static void runSchema(Connection connection) throws IOException, SQLException {
        String sql;
        try (InputStream inputStream = Database.class.getClassLoader().getResourceAsStream("schema.sql")) {
            if (inputStream == null) {
                throw new IOException("schema.sql not found in resources.");
            }
            sql = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }

        String sanitized = removeSingleLineComments(sql);
        String[] statements = sanitized.split(";");

        try (Statement statement = connection.createStatement()) {
            for (String rawStatement : statements) {
                String trimmed = rawStatement.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        }
    }

    private static String removeSingleLineComments(String sql) {
        StringBuilder cleaned = new StringBuilder();
        String[] lines = sql.split("\\R");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }
        return cleaned.toString();
    }
}
