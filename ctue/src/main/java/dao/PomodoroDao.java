package dao;

import model.PomodoroSession;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PomodoroDao {
    private final Connection conn;
    public PomodoroDao(Connection conn) { this.conn = conn; }

    // ---------- CREATE ----------
    public void insert(PomodoroSession s) throws SQLException {
        String sql = "INSERT INTO pomodoro_sessions (start_time,end_time,duration_min,label,created_at) " +
                     "VALUES (?,?,?,?,NOW())";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(s.getStartTime()));
            ps.setTimestamp(2, Timestamp.valueOf(s.getEndTime()));
            ps.setInt(3, s.getDurationMin());
            ps.setString(4, s.getLabel());
            ps.executeUpdate();
        }
    }

    // ---------- READ ----------
    public int totalMinutesAll() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(duration_min),0) FROM pomodoro_sessions")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<PomodoroSession> findAll() throws SQLException {
        List<PomodoroSession> list = new ArrayList<>();
        String sql = "SELECT id,start_time,end_time,duration_min,label,created_at " +
                     "FROM pomodoro_sessions ORDER BY id DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                PomodoroSession s = new PomodoroSession();
                s.setId(rs.getLong("id"));
                s.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                s.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                s.setDurationMin(rs.getInt("duration_min"));
                s.setLabel(rs.getString("label"));
                s.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                list.add(s);
            }
        }
        return list;
    }

    // ---------- DELETE ----------
    /** Delete one row by id (handy for unit tests / future UI) */
    public int deleteById(long id) throws SQLException {
        String sql = "DELETE FROM pomodoro_sessions WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }

    /** Delete many rows by their ids. Returns number of rows deleted. */
    public int deleteByIds(List<Long> ids) throws SQLException {
        if (ids == null || ids.isEmpty()) return 0;

        // Build dynamic IN (?, ?, ?, ...)
        StringBuilder sb = new StringBuilder("DELETE FROM pomodoro_sessions WHERE id IN (");
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append('?');
        }
        sb.append(')');

        try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            for (Long id : ids) ps.setLong(idx++, id);
            return ps.executeUpdate();
        }
    }

    /** Delete ALL rows. Returns number of rows deleted. */
    public int deleteAll() throws SQLException {
        String sql = "DELETE FROM pomodoro_sessions";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
        // If you prefer TRUNCATE (faster, resets AUTO_INCREMENT):
        // try (Statement st = conn.createStatement()) { st.execute("TRUNCATE TABLE pomodoro_sessions"); return 0; }
        // Note: TRUNCATE may require higher privileges.
    }
}
