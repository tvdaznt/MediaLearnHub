package medialearnhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import medialearnhub.config.Database;
import medialearnhub.model.Rating;

public class RatingDao {

    public void upsert(Rating rating) throws SQLException {
        String sql = """
                INSERT INTO ratings(user_id, media_id, value)
                VALUES(?, ?, ?)
                ON CONFLICT(user_id, media_id)
                DO UPDATE SET value = excluded.value, created_at = CURRENT_TIMESTAMP
                """;
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, rating.getUserId());
            ps.setLong(2, rating.getMediaId());
            ps.setInt(3, rating.getValue());
            ps.executeUpdate();
        }
    }

    public double getAverageRating(long mediaId) throws SQLException {
        String sql = "SELECT COALESCE(AVG(value), 0) AS avg_rating FROM ratings WHERE media_id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("avg_rating");
                }
            }
        }
        return 0.0;
    }

    public Map<Long, Double> getAverageRatingsForAllMedia() throws SQLException {
        Map<Long, Double> averages = new HashMap<>();
        String sql = """
                SELECT media_id, AVG(value) AS avg_rating
                FROM ratings
                GROUP BY media_id
                """;
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                averages.put(rs.getLong("media_id"), rs.getDouble("avg_rating"));
            }
        }
        return averages;
    }
}
