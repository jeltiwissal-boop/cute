package servlet;

import dao.PomodoroDao;
import dao.SqlConector;
import model.PomodoroSession;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet({"/pomodoro", "/stats"})
public class StatsServlet extends HttpServlet {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        final String path = req.getServletPath();

        // ----- POST /pomodoro : Stop & Save (NO REDIRECT) -----
        if ("/pomodoro".equals(path)) {
            final String label      = req.getParameter("label");
            final String duration   = req.getParameter("durationMin");
            final String startIso   = req.getParameter("startIso");
            final String endIso     = req.getParameter("endIso");

            // Basic validation
            if (duration == null || startIso == null || endIso == null) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing required fields.");
                return;
            }

            final int durationMin;
            final LocalDateTime startTime;
            final LocalDateTime endTime;
            try {
                durationMin = Math.max(1, Integer.parseInt(duration)); // clamp to >=1
                startTime   = LocalDateTime.parse(startIso, ISO);
                endTime     = LocalDateTime.parse(endIso, ISO);
            } catch (NumberFormatException | DateTimeParseException ex) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid payload.");
                return;
            }

            try (Connection c = SqlConector.get()) {
                PomodoroDao dao = new PomodoroDao(c);
                PomodoroSession s = new PomodoroSession();
                s.setLabel((label == null || label.trim().isEmpty()) ? "Pomodoro" : label.trim());
                s.setDurationMin(durationMin);
                s.setStartTime(startTime);
                s.setEndTime(endTime);
                dao.insert(s);
            } catch (Exception e) {
                throw new ServletException("Error saving Pomodoro session", e);
            }

            // ✅ Stay on the same page (front-end uses fetch)
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204
            return;
        }

        // ----- POST /stats : deletions (redirect back to /stats) -----
        if ("/stats".equals(path)) {
            final String action = req.getParameter("action"); // "deleteSelected" or "deleteAll"

            try (Connection c = SqlConector.get()) {
                PomodoroDao dao = new PomodoroDao(c);

                if ("deleteAll".equals(action)) {
                    dao.deleteAll();
                } else if ("deleteSelected".equals(action)) {
                    String[] ids = req.getParameterValues("ids");
                    if (ids != null && ids.length > 0) {
                        List<Long> toDelete = new ArrayList<>();
                        for (String id : ids) {
                            try { toDelete.add(Long.parseLong(id)); } catch (NumberFormatException ignored) {}
                        }
                        if (!toDelete.isEmpty()) {
                            dao.deleteByIds(toDelete);
                        }
                    }
                }
            } catch (Exception e) {
                throw new ServletException("Error updating stats", e);
            }

            resp.sendRedirect(req.getContextPath() + "/stats");
            return;
        }

        // Fallback
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        final String path = req.getServletPath();

        if ("/pomodoro".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/pomodoro.jsp").forward(req, resp);
            return;
        }

        // /stats
        try (Connection c = SqlConector.get()) {
            PomodoroDao dao = new PomodoroDao(c);
            req.setAttribute("totalMinutes", dao.totalMinutesAll());
            req.setAttribute("sessions", dao.findAll());
        } catch (Exception e) {
            throw new ServletException("Error loading stats", e);
        }
        req.getRequestDispatcher("/WEB-INF/stats.jsp").forward(req, resp);
    }
}
