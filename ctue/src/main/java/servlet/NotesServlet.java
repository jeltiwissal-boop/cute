package servlet;

import dao.NoteDao;
import dao.SqlConector;
import model.Note;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.List;

@WebServlet("/notes")
public class NotesServlet extends HttpServlet {

    private long parseId(String s) {
        try { return Long.parseLong(s); } catch (Exception e) { return 0L; }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idStr = req.getParameter("id");
        try (Connection c = SqlConector.get()) {
            NoteDao dao = new NoteDao(c);

            List<Note> notes = dao.listAll();
            req.setAttribute("notes", notes);

            Note current = null;
            long id = parseId(idStr);
            if (id > 0) {
                current = dao.find(id);
            }
            if (current == null) {
                current = new Note();          // note vide par défaut
                current.setTitle("");
                current.setContent("");
            }

            // IMPORTANT : la JSP lit "note", pas "current"
            req.setAttribute("note", current);
        } catch (Exception e) {
            throw new ServletException("Error loading notes", e);
        }

        req.getRequestDispatcher("/WEB-INF/notes.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        long id       = parseId(req.getParameter("id"));
        String title  = req.getParameter("title");
        String content= req.getParameter("content");

        try (Connection c = SqlConector.get()) {
            NoteDao dao = new NoteDao(c);

            // --- DELETE ---
            if ("delete".equalsIgnoreCase(action) && id > 0) {
                dao.delete(id);
                resp.sendRedirect(req.getContextPath() + "/notes");
                return;
            }

            // --- UPDATE ---
            if (id > 0) {
                Note n = new Note();
                n.setId(id);
                n.setTitle(title != null ? title.trim() : "");
                n.setContent(content != null ? content : "");
                dao.update(n);
                resp.sendRedirect(req.getContextPath() + "/notes?id=" + n.getId());
                return;
            }

            // --- INSERT ---
            Note n = new Note();
            n.setTitle((title == null || title.isBlank()) ? "Sans titre" : title.trim());
            n.setContent(content != null ? content : "");
            long newId = dao.insert(n);
            resp.sendRedirect(req.getContextPath() + "/notes?id=" + newId);

        } catch (Exception e) {
            throw new ServletException("Error saving note", e);
        }
    }
}
