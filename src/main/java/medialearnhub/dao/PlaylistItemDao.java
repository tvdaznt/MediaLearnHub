package medialearnhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import medialearnhub.config.Database;
import medialearnhub.model.MediaItem;
import medialearnhub.model.MediaType;

public class PlaylistItemDao {

    public boolean addMediaToPlaylist(long playlistId, long mediaId) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return addMediaToPlaylist(connection, playlistId, mediaId);
        }
    }

    public boolean addMediaToPlaylist(Connection connection, long playlistId, long mediaId) throws SQLException {
        String sql = "INSERT INTO playlist_items(playlist_id, media_id) VALUES(?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, playlistId);
            ps.setLong(2, mediaId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean removeMediaFromPlaylist(long playlistId, long mediaId) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return removeMediaFromPlaylist(connection, playlistId, mediaId);
        }
    }

    public boolean removeMediaFromPlaylist(Connection connection, long playlistId, long mediaId) throws SQLException {
        String sql = "DELETE FROM playlist_items WHERE playlist_id = ? AND media_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, playlistId);
            ps.setLong(2, mediaId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<MediaItem> findMediaByPlaylistId(long playlistId) throws SQLException {
        List<MediaItem> mediaItems = new ArrayList<>();
        String sql = """
                SELECT m.id, m.title, m.type, m.file_path, m.tags, m.duration_seconds, m.uploader_id, m.created_at
                FROM playlist_items pi
                JOIN media_items m ON m.id = pi.media_id
                WHERE pi.playlist_id = ?
                ORDER BY pi.added_at DESC
                """;
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, playlistId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mediaItems.add(new MediaItem(
                            rs.getLong("id"),
                            rs.getString("title"),
                            MediaType.fromString(rs.getString("type")),
                            rs.getString("file_path"),
                            rs.getString("tags"),
                            rs.getInt("duration_seconds"),
                            rs.getLong("uploader_id"),
                            rs.getString("created_at")
                    ));
                }
            }
        }
        return mediaItems;
    }
}
