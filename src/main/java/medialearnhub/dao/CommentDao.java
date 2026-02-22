package medialearnhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import medialearnhub.config.Database;
import medialearnhub.model.Comment;

public class CommentDao {

    public long create(Comment comment) throws SQLException {
        String sql = "INSERT INTO comments(user_id, media_id, text) VALUES(?, ?, ?)";
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, comment.getUserId());
            ps.setLong(2, comment.getMediaId());
            ps.setString(3, comment.getText());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    comment.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to add comment.");
    }

    public List<Comment> findByMediaId(long mediaId) throws SQLException {
        List<Comment> comments = new ArrayList<>();
        String sql = """
                SELECT id, user_id, media_id, text, created_at
                FROM comments
                WHERE media_id = ?
                ORDER BY created_at DESC
                """;
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    comments.add(new Comment(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            rs.getLong("media_id"),
                            rs.getString("text"),
                            rs.getString("created_at")
                    ));
                }
            }
        }
        return comments;
    }
}
