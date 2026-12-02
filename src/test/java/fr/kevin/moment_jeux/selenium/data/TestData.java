package fr.kevin.moment_jeux.selenium.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;

public final class TestData {
    private static final String DATABASE = "db_momentjeux_test";
    private static final Properties CONFIG = loadConfig();
    private static final Path IMAGES = Path.of("src/main/webapp/resources/image/game");

    private TestData() {
    }

    private static Properties loadConfig() {
        try (var input = TestData.class.getResourceAsStream("/application-test.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing application-test.properties");
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read the test profile", failure);
        }
    }

    public static String property(String key) {
        return CONFIG.getProperty(key);
    }

    public static void verifyTestUrl(String url) {
        if (url == null || !url.matches("jdbc:mariadb://[^/?;]+/" + DATABASE)) {
            throw new IllegalStateException("Refusing to use a datasource outside " + DATABASE);
        }
    }

    private static Connection connect() throws SQLException {
        String url = property("spring.datasource.url");
        verifyTestUrl(url);
        Connection connection = DriverManager.getConnection(url, property("spring.datasource.username"),
                property("spring.datasource.password"));
        try {
            if (!DATABASE.equals(connection.getCatalog())) {
                throw new IllegalStateException("Unexpected JDBC catalogue");
            }
            return connection;
        } catch (SQLException | RuntimeException failure) {
            connection.close();
            throw failure;
        }
    }

    public static void requireUnusedGame(String slug) throws SQLException {
        Path image = imagePath(slug);
        try (var connection = connect();
                var statement = connection.prepareStatement("SELECT id FROM game WHERE slug = ?")) {
            statement.setString(1, slug);
            try (var rows = statement.executeQuery()) {
                if (rows.next() || Files.exists(image, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                    throw new IllegalStateException("The generated game identifier is already in use");
                }
            }
        }
    }

    public static void deleteGame(String slug) throws SQLException, IOException {
        Path image = imagePath(slug);
        boolean uploaded;
        try (var connection = connect()) {
            connection.setAutoCommit(false);
            try (var statement = connection.prepareStatement("SELECT image FROM game WHERE slug = ? FOR UPDATE")) {
                statement.setString(1, slug);
                try (var rows = statement.executeQuery()) {
                    uploaded = rows.next() && ("/resources/image/game/" + image.getFileName()).equals(rows.getString(1));
                }
                update(connection, "DELETE FROM review WHERE game_id IN (SELECT id FROM game WHERE slug = ?)", slug);
                update(connection, "DELETE FROM game_platforms WHERE games_id IN (SELECT id FROM game WHERE slug = ?)", slug);
                update(connection, "DELETE FROM game WHERE slug = ?", slug);
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                connection.rollback();
                throw failure;
            }
        }
        if (uploaded) {
            Files.deleteIfExists(image);
        }
    }

    private static Path imagePath(String slug) {
        if (!slug.matches("[a-z0-9-]+")) {
            throw new IllegalArgumentException("Invalid game slug");
        }
        return IMAGES.resolve(slug + ".jpg");
    }

    public static void deleteReview(String description) throws SQLException {
        try (var connection = connect()) {
            update(connection, "DELETE FROM review WHERE description = ?", description);
        }
    }

    public static void deleteAccount(String nickname, String email) throws SQLException {
        try (var connection = connect()) {
            update(connection, "DELETE FROM user WHERE nickname = ? AND email = ?", nickname, email);
        }
    }

    public static ModerationState moderationState(long id) throws SQLException {
        try (var connection = connect();
                var statement = connection.prepareStatement(
                        "SELECT moderator_id, moderated_at FROM review WHERE id = ?")) {
            statement.setLong(1, id);
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new IllegalStateException("Review to moderate does not exist");
                }
                return new ModerationState(id, rows.getObject(1, Long.class), rows.getTimestamp(2));
            }
        }
    }

    public record ModerationState(long id, Long moderatorId, Timestamp moderatedAt) {
        public void restore() throws SQLException {
            try (var connection = connect()) {
                update(connection, "UPDATE review SET moderator_id = ?, moderated_at = ? WHERE id = ?",
                        moderatorId, moderatedAt, id);
            }
        }
    }

    private static void update(Connection connection, String sql, Object... parameters) throws SQLException {
        try (var statement = connection.prepareStatement(sql)) {
            for (int index = 0; index < parameters.length; index++) {
                statement.setObject(index + 1, parameters[index]);
            }
            statement.executeUpdate();
        }
    }
}
