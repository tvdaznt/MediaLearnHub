package medialearnhub.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import medialearnhub.config.Database;
import medialearnhub.dao.UserDao;
import medialearnhub.model.Role;
import medialearnhub.model.User;

public class AuthService {

    private static final String DEFAULT_ADMIN_EMAIL = "admin@medialearn.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin123";
    private static final String DEFAULT_ADMIN_NAME = "System Admin";

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public void ensureDefaultAdmin() {
        try {
            Optional<User> existingAdmin = userDao.findByEmail(DEFAULT_ADMIN_EMAIL);
            if (existingAdmin.isEmpty()) {
                User admin = new User(
                        DEFAULT_ADMIN_NAME,
                        DEFAULT_ADMIN_EMAIL,
                        hashPassword(DEFAULT_ADMIN_PASSWORD),
                        Role.ADMIN,
                        true
                );
                userDao.create(admin);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to ensure default admin user.", ex);
        }
    }

    public void register(String name, String email, String password, Role role) {
        validateRegistrationInput(name, email, password, role);

        Connection connection = null;
        try {
            connection = Database.getConnection();
            connection.setAutoCommit(false);

            String normalizedEmail = email.trim().toLowerCase();
            if (userDao.findByEmail(connection, normalizedEmail).isPresent()) {
                throw new IllegalArgumentException("Email already exists.");
            }

            User user = new User(
                    name.trim(),
                    normalizedEmail,
                    hashPassword(password),
                    role,
                    true
            );
            userDao.create(connection, user);
            connection.commit();
        } catch (SQLException ex) {
            rollbackQuietly(connection);
            throw new IllegalStateException("Registration failed due to database error.", ex);
        } catch (RuntimeException ex) {
            rollbackQuietly(connection);
            throw ex;
        } finally {
            closeQuietly(connection);
        }
    }

    public Optional<User> login(String email, String password) {
        if (isBlank(email) || isBlank(password)) {
            throw new IllegalArgumentException("Email and password are required.");
        }

        try {
            Optional<User> userOpt = userDao.findByEmail(email.trim().toLowerCase());
            if (userOpt.isEmpty()) {
                return Optional.empty();
            }

            User user = userOpt.get();
            if (!user.isActive()) {
                throw new IllegalArgumentException("User account is deactivated.");
            }

            String hashed = hashPassword(password);
            if (!hashed.equals(user.getPasswordHash())) {
                return Optional.empty();
            }
            return Optional.of(user);
        } catch (SQLException ex) {
            throw new IllegalStateException("Login failed due to database error.", ex);
        }
    }

    public String hashPassword(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte value : hash) {
                hex.append(String.format("%02x", value));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 hashing is unavailable.", ex);
        }
    }

    private void validateRegistrationInput(String name, String email, String password, Role role) {
        if (isBlank(name) || isBlank(email) || isBlank(password)) {
            throw new IllegalArgumentException("Name, email, and password are required.");
        }
        if (role == null || role == Role.ADMIN) {
            throw new IllegalArgumentException("Registration role must be Viewer or Creator.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must contain at least 6 characters.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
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
