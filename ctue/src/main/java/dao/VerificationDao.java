package dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

public class VerificationDao {
    private final Connection conn;
    public VerificationDao(Connection conn){ this.conn = conn; }

    public String createCode(long userId, int validMinutes) throws SQLException {
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        Timestamp expires = Timestamp.valueOf(LocalDateTime.now().plusMinutes(validMinutes));
        try (PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO email_verifications (user_id,code,expires_at,used,created_at) VALUES (?,?,?,?,NOW())")) {
            ps.setLong(1, userId);
            ps.setString(2, code);
            ps.setTimestamp(3, expires);
            ps.setInt(4, 0);
            ps.executeUpdate();
        }
        return code;
    }

    public Long verifyCode(String code) throws SQLException {
        String sql = "SELECT id,user_id,expires_at,used FROM email_verifications WHERE code = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                long id = rs.getLong("id");
                long userId = rs.getLong("user_id");
                Timestamp expires = rs.getTimestamp("expires_at");
                boolean used = rs.getInt("used") == 1;
                if (used) return null;
                if (expires == null || expires.before(new Timestamp(System.currentTimeMillis()))) return null;
                // mark used
                try (PreparedStatement up = conn.prepareStatement("UPDATE email_verifications SET used=1 WHERE id=?")) {
                    up.setLong(1, id); up.executeUpdate();
                }
                return userId;
            }
        }
    }
}
