package medialearnhub.service;

import java.sql.SQLException;
import java.util.List;
import medialearnhub.dao.MediaItemDao;
import medialearnhub.dao.UserDao;
import medialearnhub.model.Role;
import medialearnhub.model.User;

public class AdminService {

    private final UserDao userDao;
    private final MediaItemDao mediaItemDao;

    public AdminService(UserDao userDao, MediaItemDao mediaItemDao) {
        this.userDao = userDao;
        this.mediaItemDao = mediaItemDao;
    }

    public List<User> listUsers(User admin) {
        ensureAdmin(admin);
        try {
            return userDao.findAll();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load users.", ex);
        }
    }

    public boolean deactivateUser(User admin, long userId) {
        ensureAdmin(admin);
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user id.");
        }
        if (admin.getId() == userId) {
            throw new IllegalArgumentException("Admin cannot deactivate itself.");
        }

        try {
            return userDao.deactivateUser(userId);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to deactivate user.", ex);
        }
    }

    public List<String> getTopRatedMediaReport(User admin) {
        ensureAdmin(admin);
        try {
            return mediaItemDao.reportTopRatedMedia(10);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load top rated report.", ex);
        }
    }

    public List<String> getMostCommentedMediaReport(User admin) {
        ensureAdmin(admin);
        try {
            return mediaItemDao.reportMostCommentedMedia(10);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load most commented report.", ex);
        }
    }

    public List<String> getMediaCountPerCreatorReport(User admin) {
        ensureAdmin(admin);
        try {
            return mediaItemDao.reportMediaCountPerCreator();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load media per creator report.", ex);
        }
    }

    private void ensureAdmin(User user) {
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only Admin can perform this action.");
        }
    }
}
