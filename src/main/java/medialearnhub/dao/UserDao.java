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
import medialearnhub.model.Role;
import medialearnhub.model.User;

public class UserDao {

    public Optional<User> findByEmail(String email) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return findByEmail(connection, email);
        }
    }

    public Optional<User> findByEmail(Connection connection, String email) throws SQLException {
        String sql = "SELECT id, name, email, password_hash, role, is_active FROM users WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> findById(long id) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return findById(connection, id);
        }
    }

    public Optional<User> findById(Connection connection, long id) throws SQLException {
        String sql = "SELECT id, name, email, password_hash, role, is_active FROM users WHERE id = ?";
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

    public long create(User user) throws SQLException {
        try (Connection connection = Database.getConnection()) {
            return create(connection, user);
        }
    }

    public long create(Connection connection, User user) throws SQLException {
        String sql = "INSERT INTO users(name, email, password_hash, role, is_active) VALUES(?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole().name());
            ps.setInt(5, user.isActive() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    user.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create user.");
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, email, password_hash, role, is_active FROM users ORDER BY id ASC";
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    public boolean deactivateUser(long userId) throws SQLException {
        String sql = "UPDATE users SET is_active = 0 WHERE id = ? AND role <> 'ADMIN'";
        try (Connection connection = Database.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                Role.fromString(rs.getString("role")),
                rs.getInt("is_active") == 1
        );
    }
}
