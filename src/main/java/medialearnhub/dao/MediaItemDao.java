package medialearnhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import medialearnhub.config.Database;
import medialearnhub.model.MediaItem;
import medialearnhub.model.MediaType;

public class MediaItemDao {

    public long create(MediaItem item) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return create(connection, item);
        }
    }

    public long create(Connection connection, MediaItem item) throws SQLException {
        String sql = """
                INSERT INTO media_items(title, type, file_path, tags, duration_seconds, uploader_id)
                VALUES(?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getTitle());
            ps.setString(2, item.getType().name());
            ps.setString(3, item.getFilePath());
            ps.setString(4, item.getTags());
            ps.setInt(5, item.getDurationSeconds());
            ps.setLong(6, item.getUploaderId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    item.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to insert media item.");
    }

    public boolean update(MediaItem item) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return update(connection, item);
        }
    }

    public boolean update(Connection connection, MediaItem item) throws SQLException {
        String sql = """
                UPDATE media_items
                SET title = ?, type = ?, file_path = ?, tags = ?, duration_seconds = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, item.getTitle());
            ps.setString(2, item.getType().name());
            ps.setString(3, item.getFilePath());
            ps.setString(4, item.getTags());
            ps.setInt(5, item.getDurationSeconds());
            ps.setLong(6, item.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<MediaItem> findById(long id) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return findById(connection, id);
        }
    }

    public Optional<MediaItem> findById(Connection connection, long id) throws SQLException {
        String sql = """
                SELECT id, title, type, file_path, tags, duration_seconds, uploader_id, created_at
                FROM media_items
                WHERE id = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<MediaItem> findAll() throws SQLException {
        String sql = """
                SELECT id, title, type, file_path, tags, duration_seconds, uploader_id, created_at
                FROM media_items
                ORDER BY created_at DESC
                """;
        return listFromQuery(sql, null);
    }

    public List<MediaItem> searchByTitleOrTags(String query) throws SQLException {
        String sql = """
                SELECT id, title, type, file_path, tags, duration_seconds, uploader_id, created_at
                FROM media_items
                WHERE LOWER(title) LIKE ? OR LOWER(COALESCE(tags, '')) LIKE ?
                ORDER BY created_at DESC
                """;
        String keyword = "%" + query.toLowerCase() + "%";
        return listFromQuery(sql, ps -> {
            ps.setString(1, keyword);
            ps.setString(2, keyword);
        });
    }

    public List<MediaItem> filterByType(MediaType type) throws SQLException {
        String sql = """
                SELECT id, title, type, file_path, tags, duration_seconds, uploader_id, created_at
                FROM media_items
                WHERE type = ?
                ORDER BY created_at DESC
                """;
        return listFromQuery(sql, ps -> ps.setString(1, type.name()));
    }

    public List<MediaItem> findByUploaderId(long uploaderId) throws SQLException {
        String sql = """
                SELECT id, title, type, file_path, tags, duration_seconds, uploader_id, created_at
                FROM media_items
                WHERE uploader_id = ?
                ORDER BY created_at DESC
                """;
        return listFromQuery(sql, ps -> ps.setLong(1, uploaderId));
    }

    public boolean deleteById(long mediaId) throws SQLException {
        String sql = "DELETE FROM media_items WHERE id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, mediaId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<String> reportTopRatedMedia(int limit) throws SQLException {
        List<String> report = new ArrayList<>();
        String sql = """
                SELECT m.title AS title,
                       ROUND(AVG(r.value), 2) AS avg_rating,
                       COUNT(r.id) AS rating_count
                FROM media_items m
                JOIN ratings r ON r.media_id = m.id
                GROUP BY m.id
                ORDER BY avg_rating DESC, rating_count DESC, m.title ASC
                LIMIT ?
                """;
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    report.add(String.format("%s | Avg Rating: %.2f | Ratings: %d",
                            rs.getString("title"),
                            rs.getDouble("avg_rating"),
                            rs.getInt("rating_count")));
                }
            }
        }
        return report;
    }

    public List<String> reportMostCommentedMedia(int limit) throws SQLException {
        List<String> report = new ArrayList<>();
        String sql = """
                SELECT m.title AS title,
                       COUNT(c.id) AS comment_count
                FROM media_items m
                JOIN comments c ON c.media_id = m.id
                GROUP BY m.id
                ORDER BY comment_count DESC, m.title ASC
                LIMIT ?
                """;
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    report.add(String.format("%s | Comments: %d",
                            rs.getString("title"),
                            rs.getInt("comment_count")));
                }
            }
        }
        return report;
    }

    public List<String> reportMediaCountPerCreator() throws SQLException {
        List<String> report = new ArrayList<>();
        String sql = """
                SELECT u.name AS creator_name,
                       u.email AS creator_email,
                       COUNT(m.id) AS media_count
                FROM users u
                LEFT JOIN media_items m ON m.uploader_id = u.id
                WHERE u.role = 'CREATOR'
                GROUP BY u.id
                ORDER BY media_count DESC, creator_name ASC
                """;
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                report.add(String.format("%s (%s) | Media Count: %d",
                        rs.getString("creator_name"),
                        rs.getString("creator_email"),
                        rs.getInt("media_count")));
            }
        }
        return report;
    }

    private List<MediaItem> listFromQuery(String sql, SqlConsumer<PreparedStatement> binder) throws SQLException {
        List<MediaItem> items = new ArrayList<>();
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            if (binder != null) {
                binder.accept(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    private MediaItem mapRow(ResultSet rs) throws SQLException {
        return new MediaItem(
                rs.getLong("id"),
                rs.getString("title"),
                MediaType.fromString(rs.getString("type")),
                rs.getString("file_path"),
                rs.getString("tags"),
                rs.getInt("duration_seconds"),
                rs.getLong("uploader_id"),
                rs.getString("created_at")
        );
    }

    @FunctionalInterface
    private interface SqlConsumer<T> {

        void accept(T t) throws SQLException;
    }
}
