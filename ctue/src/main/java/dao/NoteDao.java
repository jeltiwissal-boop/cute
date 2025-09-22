package dao;

import model.Note;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoteDao {
    private final Connection conn;
    public NoteDao(Connection conn){ this.conn = conn; }

    public List<Note> listAll() throws SQLException {
        String sql = "SELECT id,title,updated_at FROM notes ORDER BY updated_at DESC";
        List<Note> out = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Note n = new Note();
                n.setId(rs.getLong("id"));
                n.setTitle(rs.getString("title"));
                Timestamp u = rs.getTimestamp("updated_at");
                n.setUpdatedAt(u!=null? u.toLocalDateTime(): null);
                out.add(n);
            }
        }
        return out;
    }

    public Note find(long id) throws SQLException {
        String sql = "SELECT id,title,content,created_at,updated_at FROM notes WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Note n = new Note();
                    n.setId(rs.getLong("id"));
                    n.setTitle(rs.getString("title"));
                    n.setContent(rs.getString("content"));
                    Timestamp c = rs.getTimestamp("created_at");
                    Timestamp u = rs.getTimestamp("updated_at");
                    n.setCreatedAt(c!=null? c.toLocalDateTime(): null);
                    n.setUpdatedAt(u!=null? u.toLocalDateTime(): null);
                    return n;
                }
                return null;
            }
        }
    }

    public long insert(Note n) throws SQLException {
        String sql = "INSERT INTO notes(title,content) VALUES(?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, n.getTitle());
            ps.setString(2, n.getContent());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next()? keys.getLong(1): 0L;
            }
        }
    }

    public void update(Note n) throws SQLException {
        String sql = "UPDATE notes SET title=?, content=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, n.getTitle());
            ps.setString(2, n.getContent());
            ps.setLong(3, n.getId());
            ps.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM notes WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}
