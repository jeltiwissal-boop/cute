package servlet;

import dao.SqlConector;
import dao.UserDao;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.Locale;
import java.util.Optional;

@WebServlet("/forgot")
public class ForgotPasswordServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/forgot.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String nameRaw  = req.getParameter("name");
        String emailRaw = req.getParameter("email");
        String p1       = req.getParameter("password");
        String p2       = req.getParameter("password2");

        String name  = nameRaw  == null ? "" : nameRaw.trim();
        String email = emailRaw == null ? "" : emailRaw.trim().toLowerCase(Locale.ROOT);

        // Basic validations
        if (name.isEmpty() || email.isEmpty()) {
            req.setAttribute("error", "Please enter your name and email.");
            req.getRequestDispatcher("/WEB-INF/forgot.jsp").forward(req, resp);
            return;
        }
        if (p1 == null || p2 == null || p1.length() < 8 || p1.length() > 72) {
            req.setAttribute("error", "Password must be 8–72 characters.");
            req.getRequestDispatcher("/WEB-INF/forgot.jsp").forward(req, resp);
            return;
        }
        if (!p1.equals(p2)) {
            req.setAttribute("error", "Passwords do not match.");
            req.getRequestDispatcher("/WEB-INF/forgot.jsp").forward(req, resp);
            return;
        }

        try (Connection cn = SqlConector.get()) {
            UserDao userDao = new UserDao(cn);
            Optional<User> opt = userDao.findByEmail(email);

            if (opt.isEmpty()) {
                req.setAttribute("error", "No account found for this email.");
                req.getRequestDispatcher("/WEB-INF/forgot.jsp").forward(req, resp);
                return;
            }

            User u = opt.get();

            // Only local accounts can be reset here (skip Google/etc.)
            if (!"LOCAL".equalsIgnoreCase(u.getProvider())) {
                req.setAttribute("error", "This account uses " + u.getProvider() + ". Please sign in with that provider.");
                req.getRequestDispatcher("/WEB-INF/forgot.jsp").forward(req, resp);
                return;
            }

            // Compare provided name with stored name (case-insensitive, trimmed).
            String storedName = u.getName() == null ? "" : u.getName().trim();
            if (storedName.isEmpty() || !storedName.equalsIgnoreCase(name)) {
                req.setAttribute("error", "Name and email do not match.");
                req.getRequestDispatcher("/WEB-INF/forgot.jsp").forward(req, resp);
                return;
            }

            // All good → update password
            String hash = BCrypt.hashpw(p1, BCrypt.gensalt(12));
            userDao.updatePasswordHash(u.getId(), hash);

            req.setAttribute("info", "Password has been reset. You can now log in.");
            req.getRequestDispatcher("/WEB-INF/login.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Unexpected error: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/forgot.jsp").forward(req, resp);
        }
    }
}
