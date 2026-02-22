package medialearnhub.service;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import medialearnhub.dao.CommentDao;
import medialearnhub.dao.MediaItemDao;
import medialearnhub.dao.RatingDao;
import medialearnhub.model.Comment;
import medialearnhub.model.Rating;
import medialearnhub.model.Role;
import medialearnhub.model.User;

public class InteractionService {

    private final CommentDao commentDao;
    private final RatingDao ratingDao;
    private final MediaItemDao mediaItemDao;

    public InteractionService(CommentDao commentDao, RatingDao ratingDao, MediaItemDao mediaItemDao) {
        this.commentDao = commentDao;
        this.ratingDao = ratingDao;
        this.mediaItemDao = mediaItemDao;
    }

    public void addComment(User user, long mediaId, String text) {
        ensureViewerOrCreator(user);
        if (mediaId <= 0) {
            throw new IllegalArgumentException("Invalid media id.");
        }
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment text cannot be empty.");
        }

        try {
            mediaItemDao.findById(mediaId)
                    .orElseThrow(() -> new IllegalArgumentException("Media not found."));

            Comment comment = new Comment(user.getId(), mediaId, text.trim());
            commentDao.create(comment);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to add comment.", ex);
        }
    }

    public void rateMedia(User user, long mediaId, int value) {
        ensureViewerOrCreator(user);
        if (mediaId <= 0) {
            throw new IllegalArgumentException("Invalid media id.");
        }
        if (value < 1 || value > 5) {
            throw new IllegalArgumentException("Rating value must be between 1 and 5.");
        }

        try {
            mediaItemDao.findById(mediaId)
                    .orElseThrow(() -> new IllegalArgumentException("Media not found."));

            Rating rating = new Rating(user.getId(), mediaId, value);
            ratingDao.upsert(rating);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to save rating.", ex);
        }
    }

    public double getAverageRating(long mediaId) {
        if (mediaId <= 0) {
            return 0.0;
        }
        try {
            return ratingDao.getAverageRating(mediaId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to fetch average rating.", ex);
        }
    }

    public Map<Long, Double> getAverageRatingsForAllMedia() {
        try {
            return ratingDao.getAverageRatingsForAllMedia();
        } catch (SQLException ex) {
            return Collections.emptyMap();
        }
    }

    public List<Comment> getCommentsForMedia(long mediaId) {
        if (mediaId <= 0) {
            return Collections.emptyList();
        }
        try {
            return commentDao.findByMediaId(mediaId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to fetch comments.", ex);
        }
    }

    private void ensureViewerOrCreator(User user) {
        if (user == null || (user.getRole() != Role.VIEWER && user.getRole() != Role.CREATOR)) {
            throw new IllegalArgumentException("Only Viewer or Creator can perform this action.");
        }
    }
}
