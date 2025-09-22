package servlet;

import dao.GoalDao;
import dao.SqlConector;
import model.Goal;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.*;

/**
 * /goals : Affiche et enregistre les objectifs par scope (DAY/WEEK/MONTH/YEAR)
 */
@WebServlet("/goals")
public class GoalsServlet extends HttpServlet {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** Normalise une date selon le scope (lundi de la semaine, 1er du mois, 1er jan, ou jour tel quel). */
    private LocalDate normalize(String scope, LocalDate d) {
        if (d == null) d = LocalDate.now();
        switch (scope) {
            case "WEEK":
                return d.with(DayOfWeek.MONDAY);
            case "MONTH":
                return d.withDayOfMonth(1);
            case "YEAR":
                return d.withDayOfYear(1);
            default:
                return d; // DAY
        }
    }

    private String validScope(String s) {
        if ("WEEK".equalsIgnoreCase(s))  return "WEEK";
        if ("MONTH".equalsIgnoreCase(s)) return "MONTH";
        if ("YEAR".equalsIgnoreCase(s))  return "YEAR";
        return "DAY";
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String scope = validScope(req.getParameter("scope"));

        // 1) Essaye week/month/year s'ils sont fournis dans l'URL
        LocalDate target = null;
        try {
            String yearStr = req.getParameter("year");
            Integer year = (yearStr == null || yearStr.isEmpty()) ? null : Integer.parseInt(yearStr);

            if ("WEEK".equals(scope)) {
                String wStr = req.getParameter("week"); // 1..53
                if (year != null && wStr != null && !wStr.isEmpty()) {
                    int week = Integer.parseInt(wStr);
                    WeekFields WF = WeekFields.ISO;
                    // astuce ISO: prendre le jeudi de la semaine puis revenir au lundi
                    LocalDate thursday = LocalDate.of(year, 1, 4)
                            .with(WF.weekOfWeekBasedYear(), week);
                    target = thursday.with(WF.dayOfWeek(), 1); // lundi
                }
            } else if ("MONTH".equals(scope)) {
                String mStr = req.getParameter("month"); // 1..12
                if (year != null && mStr != null && !mStr.isEmpty()) {
                    int month = Integer.parseInt(mStr);
                    target = LocalDate.of(year, month, 1);
                }
            } else if ("YEAR".equals(scope)) {
                if (year != null) {
                    target = LocalDate.of(year, 1, 1);
                }
            }
        } catch (Exception ignored) {}

        // 2) Sinon, fallback sur date=yyyy-MM-dd ou aujourd'hui
        if (target == null) {
            LocalDate raw = null;
            try {
                String p = req.getParameter("date");
                if (p != null && !p.isEmpty()) raw = LocalDate.parse(p, ISO_DATE);
            } catch (Exception ignored) {}
            target = normalize(scope, raw);
        }

        // Préparer attributs pour la JSP (pré-sélection des menus)
        int yearSel  = target.getYear();
        int monthSel = target.getMonthValue();
        // Pour avoir un numéro de semaine ISO correct, prendre le jeudi de la même semaine
        WeekFields WF = WeekFields.ISO;
        int weekSel  = target.plusDays(3).get(WF.weekOfWeekBasedYear());

        try (Connection c = SqlConector.get()) {
            GoalDao dao = new GoalDao(c);
            req.setAttribute("scope", scope);
            req.setAttribute("date", target.format(ISO_DATE));
            req.setAttribute("yearSel", yearSel);
            req.setAttribute("monthSel", monthSel);
            req.setAttribute("weekSel", weekSel);
            req.setAttribute("goals", dao.list(scope, target));
        } catch (Exception e) {
            throw new ServletException("Error loading goals", e);
        }

        req.getRequestDispatcher("/WEB-INF/goals.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String scope = validScope(req.getParameter("scope"));

        // on continue d'utiliser un champ date=yyyy-MM-dd caché pour la sauvegarde
        LocalDate date;
        try {
            date = LocalDate.parse(req.getParameter("date"), ISO_DATE);
        } catch (Exception e) {
            date = LocalDate.now();
        }
        LocalDate target = normalize(scope, date);

        try (Connection c = SqlConector.get()) {
            GoalDao dao = new GoalDao(c);

            // Récupère tableaux id/title/done pour le scope courant
            String pref = scope.toLowerCase(); // day/week/month/year
            String[] ids    = req.getParameterValues(pref + "_id");
            String[] titles = req.getParameterValues(pref + "_title");
            String[] done   = req.getParameterValues(pref + "_done"); // indices cochés

            Set<Integer> checked = new HashSet<>();
            if (done != null) {
                for (String s : done) {
                    try { checked.add(Integer.parseInt(s)); } catch (NumberFormatException ignored) {}
                }
            }

            int n = (titles == null) ? 0 : titles.length;
            List<Goal> items = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                Goal g = new Goal();
                long id = 0;
                if (ids != null && i < ids.length && ids[i] != null && !ids[i].isEmpty()) {
                    try { id = Long.parseLong(ids[i]); } catch (NumberFormatException ignored) {}
                }
                g.setId(id);
                g.setScope(scope);
                g.setTitle(titles[i] == null ? "" : titles[i].trim());
                g.setDone(checked.contains(i));
                g.setTargetDate(target);
                g.setOrderIdx(i);
                items.add(g);
            }

            dao.upsertBatch(scope, target, items);

        } catch (Exception e) {
            throw new ServletException("Error saving goals", e);
        }

        // Rester sur la même vue (et la même date normalisée)
        resp.sendRedirect(req.getContextPath() + "/goals?scope=" + scope + "&date=" + target.format(ISO_DATE));
    }
}
