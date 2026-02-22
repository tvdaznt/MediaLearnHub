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
import medialearnhub.model.Playlist;

public class PlaylistDao {

    public long create(Playlist playlist) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return create(connection, playlist);
        }
    }

    public long create(Connection connection, Playlist playlist) throws SQLException {
        String sql = "INSERT INTO playlists(name, owner_id) VALUES(?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, playlist.getName());
            ps.setLong(2, playlist.getOwnerId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    playlist.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create playlist.");
    }

    public Optional<Playlist> findById(long playlistId) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return findById(connection, playlistId);
        }
    }

    public Optional<Playlist> findById(Connection connection, long playlistId) throws SQLException {
        String sql = "SELECT id, name, owner_id, created_at FROM playlists WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, playlistId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Playlist> findByOwnerId(long ownerId) throws SQLException {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT id, name, owner_id, created_at FROM playlists WHERE owner_id = ? ORDER BY created_at DESC";
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapRow(rs));
                }
            }
        }
        return playlists;
    }

    private Playlist mapRow(ResultSet rs) throws SQLException {
        return new Playlist(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getLong("owner_id"),
                rs.getString("created_at")
        );
    }
}
