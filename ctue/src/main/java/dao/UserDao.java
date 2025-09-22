package dao;

import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {

    private final Connection connection;

    public UserDao(Connection connection) {
        this.connection = connection;
    }

    // ------------ Create ------------
    public void save(User user) throws SQLException {
        String sql = "INSERT INTO users (email, password_hash, provider, role, name, picture_url) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getEmail());

            // password_hash peut être NULL (ex: provider = GOOGLE)
            if (user.getPasswordHash() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, user.getPasswordHash());
            }

            ps.setString(3, user.getProvider());

            // role enum → string stockée en base (ENUM MySQL)
            ps.setString(4, user.getRole().name());

            // name peut être NULL
            if (user.getName() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, user.getName());
            }

            // picture_url peut être NULL
            if (user.getPictureUrl() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, user.getPictureUrl());
            }

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getLong(1));
                }
            }
        }
    }

    // ------------ Read by ID ------------
    public Optional<User> findById(long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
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

    // ------------ Read by Email ------------
    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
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

    // ------------ List all ------------
    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    // ------------ Update ------------
    public void update(User user) throws SQLException {
        String sql = "UPDATE users SET email = ?, password_hash = ?, provider = ?, role = ?, name = ?, picture_url = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getEmail());

            if (user.getPasswordHash() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, user.getPasswordHash());
            }

            ps.setString(3, user.getProvider());
            ps.setString(4, user.getRole().name());

            if (user.getName() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, user.getName());
            }

            if (user.getPictureUrl() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, user.getPictureUrl());
            }

            ps.setLong(7, user.getId());
            ps.executeUpdate();
        }
    }

    // ------------ Delete ------------
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // ------------ Helper: map SQL row → User object ------------
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setProvider(rs.getString("provider"));

        // MySQL ENUM renvoie une chaîne; on convertit en enum Java en sécurité
        String roleStr = rs.getString("role");
        user.setRole(parseRole(roleStr));

        user.setName(rs.getString("name"));
        user.setPictureUrl(rs.getString("picture_url"));
        return user;
    }

    private User.Role parseRole(String dbValue) {
        if (dbValue == null) return User.Role.USER; // fallback
        try {
            return User.Role.valueOf(dbValue);
        } catch (IllegalArgumentException e) {
            // si la base contient une valeur inattendue, on évite de crasher
            return User.Role.USER;
        }
    }
    public void updatePasswordHash(long userId, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
}}
