package dao;

import model.PasswordResetToken;

import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class PasswordResetDao {
    private final Connection cn;
    private static final SecureRandom RNG = new SecureRandom();
    public PasswordResetDao(Connection cn) { this.cn = cn; }

    /** Generates a 64-hex token */
    public static String newToken() {
        byte[] b = new byte[32]; // 256-bit
        RNG.nextBytes(b);
        StringBuilder sb = new StringBuilder(64);
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    public String createToken(long userId, String requesterIp, LocalDateTime expiresAt) throws SQLException {
        String token = newToken();
        String sql = "INSERT INTO password_reset_token (user_id, token, expires_at, requester_ip) VALUES (?,?,?,?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, token);
            ps.setTimestamp(3, Timestamp.valueOf(expiresAt));
            ps.setString(4, requesterIp);
            ps.executeUpdate();
        }
        return token;
    }

    public Optional<PasswordResetToken> findActiveByToken(String token) throws SQLException {
        String sql = "SELECT id,user_id,token,expires_at,used_at,created_at,requester_ip " +
                     "FROM password_reset_token WHERE token=? AND used_at IS NULL AND expires_at > NOW()";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                PasswordResetToken t = map(rs);
                return Optional.of(t);
            }
        }
    }

    public void markUsed(long id) throws SQLException {
        String sql = "UPDATE password_reset_token SET used_at = NOW() WHERE id = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public int deleteExpired() throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM password_reset_token WHERE expires_at <= NOW()")) {
            return ps.executeUpdate();
        }
    }

    private PasswordResetToken map(ResultSet rs) throws SQLException {
        PasswordResetToken t = new PasswordResetToken();
        t.setId(rs.getLong("id"));
        t.setUserId(rs.getLong("user_id"));
        t.setToken(rs.getString("token"));
        t.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
        Timestamp u = rs.getTimestamp("used_at");
        if (u != null) t.setUsedAt(u.toLocalDateTime());
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        t.setRequesterIp(rs.getString("requester_ip"));
        return t;
    }
}
