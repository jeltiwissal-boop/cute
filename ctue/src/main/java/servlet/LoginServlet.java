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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // Landing pages
    private static final String ADMIN_LANDING = "/homeadmin";
    private static final String USER_LANDING  = "/home";

    // Basic anti-bruteforce delay (keeps UX ok but slows scripts)
    private static final long FAIL_DELAY_MS = 350L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        final String emailRaw = req.getParameter("email");
        final String passRaw  = req.getParameter("password");
        final String redirect = req.getParameter("redirect"); // optional

        final String email = emailRaw == null ? "" : emailRaw.trim().toLowerCase(Locale.ROOT);
        final String pass  = passRaw  == null ? "" : passRaw;

        if (email.isEmpty() || pass.isEmpty()) {
            fail(req, resp, email, "الرجاء إدخال البريد الإلكتروني وكلمة المرور.");
            return;
        }

        try (Connection cn = SqlConector.get()) {
            UserDao userDao = new UserDao(cn);
            Optional<User> opt = userDao.findByEmail(email);

            if (opt.isEmpty()) {
                fail(req, resp, email, "لا يوجد حساب بهذا البريد الإلكتروني.");
                return;
            }

            User u = opt.get();

            // Only allow local-password accounts here
            final String provider = String.valueOf(u.getProvider()); // null-safe
            if (!"LOCAL".equalsIgnoreCase(provider)) {
                fail(req, resp, email,
                        "هذا الحساب مسجّل عبر " + provider + ". الرجاء تسجيل الدخول عبر نفس المزوّد.");
                return;
            }

            // BCrypt check (null/format safe)
            boolean ok = false;
            final String hash = u.getPasswordHash();
            if (hash != null && !hash.isBlank()) {
                try {
                    ok = BCrypt.checkpw(pass, hash);
                } catch (IllegalArgumentException badHash) {
                    ok = false; // malformed hash -> treat as invalid
                }
            }
            if (!ok) {
                fail(req, resp, email, "بيانات الدخول غير صحيحة.");
                return;
            }

            // ---- Success: rotate session to avoid fixation
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();

            HttpSession session = req.getSession(true);
            session.setAttribute("user", u);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            // Choose landing page
            User.Role role = u.getRole();
            String defaultLanding = (role == User.Role.ADMIN) ? ADMIN_LANDING : USER_LANDING;
            String target = isSafeInternalRedirect(redirect) ? redirect : defaultLanding;

            resp.sendRedirect(req.getContextPath() + target);

        } catch (Exception e) {
            e.printStackTrace();
            fail(req, resp, email, "حدث خطأ غير متوقع. حاول مجددًا.");
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String email, String msg)
            throws ServletException, IOException {
        // Small delay to slow brute-force without hurting normal users
        try { Thread.sleep(FAIL_DELAY_MS); } catch (InterruptedException ignored) {}

        req.setAttribute("error", msg);
        req.setAttribute("prefillEmail", email);
        req.getRequestDispatcher("/WEB-INF/login.jsp").forward(req, resp);
    }

    private boolean isSafeInternalRedirect(String value) {
        if (value == null) return false;
        String v = value.trim();
        if (v.isEmpty() || !v.startsWith("/") || v.startsWith("//")) return false;
        String l = v.toLowerCase(Locale.ROOT);
        return !(l.startsWith("http://") || l.startsWith("https://") || l.startsWith("javascript:"));
    }
}
