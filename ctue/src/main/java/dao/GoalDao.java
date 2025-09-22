package dao;

import model.Goal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GoalDao {
    private final Connection conn;
    public GoalDao(Connection conn){ this.conn = conn; }

    public List<Goal> list(String scope, java.time.LocalDate targetDate) throws SQLException {
        String sql = "SELECT id, scope, title, done, target_date, order_idx " +
                     "FROM goals WHERE scope=? AND target_date=? ORDER BY order_idx, id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, scope);
            ps.setDate(2, Date.valueOf(targetDate));
            try (ResultSet rs = ps.executeQuery()) {
                List<Goal> out = new ArrayList<>();
                while (rs.next()) {
                    Goal g = new Goal();
                    g.setId(rs.getLong("id"));
                    g.setScope(rs.getString("scope"));
                    g.setTitle(rs.getString("title"));
                    g.setDone(rs.getBoolean("done"));
                    g.setTargetDate(rs.getDate("target_date").toLocalDate());
                    g.setOrderIdx(rs.getInt("order_idx"));
                    out.add(g);
                }
                return out;
            }
        }
    }

    public void upsertBatch(String scope, java.time.LocalDate targetDate, List<Goal> items) throws SQLException {
        conn.setAutoCommit(false);
        try {
            // Insert new ones (id==0 and non-empty title)
            String ins = "INSERT INTO goals(scope, title, done, target_date, order_idx) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(ins)) {
                int order = 0;
                for (Goal g : items) {
                    if (g.getId() == 0 && g.getTitle() != null && !g.getTitle().trim().isEmpty()) {
                        ps.setString(1, scope);
                        ps.setString(2, g.getTitle().trim());
                        ps.setBoolean(3, g.isDone());
                        ps.setDate(4, Date.valueOf(targetDate));
                        ps.setInt(5, order++);
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
            }

            // Update existing
            String upd = "UPDATE goals SET title=?, done=?, order_idx=? WHERE id=? AND scope=? AND target_date=?";
            try (PreparedStatement ps = conn.prepareStatement(upd)) {
                int order = 0;
                for (Goal g : items) {
                    if (g.getId() > 0) {
                        ps.setString(1, g.getTitle() == null ? "" : g.getTitle().trim());
                        ps.setBoolean(2, g.isDone());
                        ps.setInt(3, order++);
                        ps.setLong(4, g.getId());
                        ps.setString(5, scope);
                        ps.setDate(6, Date.valueOf(targetDate));
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
