package medialearnhub.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import medialearnhub.config.Database;
import medialearnhub.dao.MediaItemDao;
import medialearnhub.model.MediaItem;
import medialearnhub.model.MediaType;
import medialearnhub.model.Role;
import medialearnhub.model.User;

public class MediaService {

    private final MediaItemDao mediaItemDao;

    public MediaService(MediaItemDao mediaItemDao) {
        this.mediaItemDao = mediaItemDao;
    }

    public List<MediaItem> browseLibrary() {
        try {
            return mediaItemDao.findAll();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load media library.", ex);
        }
    }

    public List<MediaItem> searchMedia(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            return mediaItemDao.searchByTitleOrTags(keyword.trim());
        } catch (SQLException ex) {
            throw new IllegalStateException("Search failed.", ex);
        }
    }

    public List<MediaItem> filterByType(MediaType type) {
        if (type == null) {
            return Collections.emptyList();
        }
        try {
            return mediaItemDao.filterByType(type);
        } catch (SQLException ex) {
            throw new IllegalStateException("Filter failed.", ex);
        }
    }

    public Optional<MediaItem> getMediaById(long mediaId) {
        if (mediaId <= 0) {
            return Optional.empty();
        }
        try {
            return mediaItemDao.findById(mediaId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load media.", ex);
        }
    }

    public long uploadMedia(User creator, String title, MediaType type, String filePath, String tags, int durationSeconds) {
        ensureCreator(creator);
        validateMediaFields(title, type, filePath, durationSeconds);

        MediaItem item = new MediaItem(
                title.trim(),
                type,
                filePath.trim(),
                tags == null ? "" : tags.trim(),
                durationSeconds,
                creator.getId()
        );
        try {
            return mediaItemDao.create(item);
        } catch (SQLException ex) {
            throw new IllegalStateException("Media upload failed.", ex);
        }
    }

    public boolean editOwnMedia(User creator, long mediaId, String title, MediaType type,
            String filePath, String tags, int durationSeconds) {
        ensureCreator(creator);
        validateMediaFields(title, type, filePath, durationSeconds);
        if (mediaId <= 0) {
            throw new IllegalArgumentException("Invalid media id.");
        }

        Connection connection = null;
        try {
            connection = Database.getConnection();
            connection.setAutoCommit(false);

            Optional<MediaItem> mediaOpt = mediaItemDao.findById(connection, mediaId);
            if (mediaOpt.isEmpty()) {
                throw new IllegalArgumentException("Media not found.");
            }
            MediaItem existing = mediaOpt.get();
            if (existing.getUploaderId() != creator.getId()) {
                throw new IllegalArgumentException("You can only edit your own media.");
            }

            existing.setTitle(title.trim());
            existing.setType(type);
            existing.setFilePath(filePath.trim());
            existing.setTags(tags == null ? "" : tags.trim());
            existing.setDurationSeconds(durationSeconds);

            boolean updated = mediaItemDao.update(connection, existing);
            connection.commit();
            return updated;
        } catch (SQLException ex) {
            rollbackQuietly(connection);
            throw new IllegalStateException("Media update failed due to database error.", ex);
        } catch (RuntimeException ex) {
            rollbackQuietly(connection);
            throw ex;
        } finally {
            closeQuietly(connection);
        }
    }

    public boolean deleteMedia(User admin, long mediaId) {
        ensureAdmin(admin);
        if (mediaId <= 0) {
            throw new IllegalArgumentException("Invalid media id.");
        }
        try {
            return mediaItemDao.deleteById(mediaId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Delete media failed.", ex);
        }
    }

    private void validateMediaFields(String title, MediaType type, String filePath, int durationSeconds) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Media type is required.");
        }
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path is required.");
        }
        if (durationSeconds < 0) {
            throw new IllegalArgumentException("Duration must be >= 0.");
        }
    }

    private void ensureCreator(User user) {
        if (user == null || user.getRole() != Role.CREATOR) {
            throw new IllegalArgumentException("Only Creator can perform this action.");
        }
    }

    private void ensureAdmin(User user) {
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Admin can perform this action.");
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
