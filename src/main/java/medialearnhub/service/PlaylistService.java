package medialearnhub.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import medialearnhub.config.Database;
import medialearnhub.dao.MediaItemDao;
import medialearnhub.dao.PlaylistDao;
import medialearnhub.dao.PlaylistItemDao;
import medialearnhub.model.MediaItem;
import medialearnhub.model.Playlist;
import medialearnhub.model.Role;
import medialearnhub.model.User;

public class PlaylistService {

    private final PlaylistDao playlistDao;
    private final PlaylistItemDao playlistItemDao;
    private final MediaItemDao mediaItemDao;

    public PlaylistService(PlaylistDao playlistDao, PlaylistItemDao playlistItemDao, MediaItemDao mediaItemDao) {
        this.playlistDao = playlistDao;
        this.playlistItemDao = playlistItemDao;
        this.mediaItemDao = mediaItemDao;
    }

    public long createPlaylist(User owner, String name) {
        ensureViewerOrCreator(owner);
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Playlist name is required.");
        }
        try {
            Playlist playlist = new Playlist(name.trim(), owner.getId());
            return playlistDao.create(playlist);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to create playlist.", ex);
        }
    }

    public List<Playlist> getUserPlaylists(User owner) {
        ensureViewerOrCreator(owner);
        try {
            return playlistDao.findByOwnerId(owner.getId());
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load playlists.", ex);
        }
    }

    public void addMediaToPlaylist(User owner, long playlistId, long mediaId) {
        ensureViewerOrCreator(owner);
        if (playlistId <= 0 || mediaId <= 0) {
            throw new IllegalArgumentException("Playlist id and media id must be positive.");
        }

        Connection connection = null;
        try {
            connection = Database.getConnection();
            connection.setAutoCommit(false);

            Playlist playlist = requireOwnedPlaylist(connection, owner, playlistId);
            mediaItemDao.findById(connection, mediaId)
                    .orElseThrow(() -> new IllegalArgumentException("Media item not found."));
            if (playlist.getId() <= 0) {
                throw new IllegalArgumentException("Invalid playlist.");
            }

            playlistItemDao.addMediaToPlaylist(connection, playlistId, mediaId);
            connection.commit();
        } catch (SQLException ex) {
            rollbackQuietly(connection);
            throw new IllegalStateException("Failed to add media to playlist.", ex);
        } catch (RuntimeException ex) {
            rollbackQuietly(connection);
            throw ex;
        } finally {
            closeQuietly(connection);
        }
    }

    public void removeMediaFromPlaylist(User owner, long playlistId, long mediaId) {
        ensureViewerOrCreator(owner);
        if (playlistId <= 0 || mediaId <= 0) {
            throw new IllegalArgumentException("Playlist id and media id must be positive.");
        }

        Connection connection = null;
        try {
            connection = Database.getConnection();
            connection.setAutoCommit(false);

            requireOwnedPlaylist(connection, owner, playlistId);
            playlistItemDao.removeMediaFromPlaylist(connection, playlistId, mediaId);
            connection.commit();
        } catch (SQLException ex) {
            rollbackQuietly(connection);
            throw new IllegalStateException("Failed to remove media from playlist.", ex);
        } catch (RuntimeException ex) {
            rollbackQuietly(connection);
            throw ex;
        } finally {
            closeQuietly(connection);
        }
    }

    public List<MediaItem> getPlaylistContents(User owner, long playlistId) {
        ensureViewerOrCreator(owner);
        if (playlistId <= 0) {
            return Collections.emptyList();
        }
        try {
            Optional<Playlist> playlistOpt = playlistDao.findById(playlistId);
            if (playlistOpt.isEmpty() || playlistOpt.get().getOwnerId() != owner.getId()) {
                throw new IllegalArgumentException("Playlist not found or access denied.");
            }
            return playlistItemDao.findMediaByPlaylistId(playlistId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load playlist content.", ex);
        }
    }

    private Playlist requireOwnedPlaylist(Connection connection, User owner, long playlistId) throws SQLException {
        Optional<Playlist> playlistOpt = playlistDao.findById(connection, playlistId);
        if (playlistOpt.isEmpty()) {
            throw new IllegalArgumentException("Playlist not found.");
        }
        Playlist playlist = playlistOpt.get();
        if (playlist.getOwnerId() != owner.getId()) {
            throw new IllegalArgumentException("Access denied. Playlist belongs to another user.");
        }
        return playlist;
    }

    private void ensureViewerOrCreator(User user) {
        if (user == null || (user.getRole() != Role.VIEWER && user.getRole() != Role.CREATOR)) {
            throw new IllegalArgumentException("Only Viewer or Creator can perform this action.");
        }
    }

    private void rollbackQuietly(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
