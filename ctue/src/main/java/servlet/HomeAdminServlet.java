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
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@WebServlet({"/homeadmin", "/homeadmin/add"})
public class HomeAdminServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // ------ Helpers ------
    private boolean ensureAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        User current = (User) session.getAttribute("user");
        if (current.getRole() != User.Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Admins only");
            return false;
        }
        return true;
    }

    private void flash(HttpServletRequest req, String ok, String err) {
        HttpSession s = req.getSession();
        if (ok != null) s.setAttribute("adminMsg", ok);
        if (err != null) s.setAttribute("adminError", err);
    }

    private void drainFlashToRequest(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return;
        Object ok = s.getAttribute("adminMsg");
        Object err = s.getAttribute("adminError");
        if (ok != null) {
            req.setAttribute("adminMsg", ok);
            s.removeAttribute("adminMsg");
        }
        if (err != null) {
            req.setAttribute("adminError", err);
            s.removeAttribute("adminError");
        }
    }

    // ------ GET ------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!ensureAdmin(req, resp)) return;

        // determine which page
        String servletPath = req.getServletPath(); // "/homeadmin" or "/homeadmin/add"

        if ("/homeadmin/add".equals(servletPath)) {
            // عرض صفحة الإضافة
            req.getRequestDispatcher("/WEB-INF/add.jsp").forward(req, resp);
            return;
        }

        // صفحة القائمة
        drainFlashToRequest(req);
        try (Connection cn = SqlConector.get()) {
            UserDao userDao = new UserDao(cn);
            List<User> users = userDao.findAll();
            req.setAttribute("users", users);
            req.getRequestDispatcher("/WEB-INF/homeadmin.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("adminError", "حدث خطأ أثناء جلب الحسابات.");
            req.getRequestDispatcher("/WEB-INF/homeadmin.jsp").forward(req, resp);
        }
    }

    // ------ POST ------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!ensureAdmin(req, resp)) return;

        String servletPath = req.getServletPath();

        if ("/homeadmin/add".equals(servletPath)) {
            handleCreate(req, resp);
            return;
        }

        // otherwise: /homeadmin actions (delete)
        String action = req.getParameter("action");
        if ("delete".equalsIgnoreCase(action)) {
            handleDelete(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/homeadmin");
        }
    }

    // ------ Create user (POST /homeadmin/add) ------
    private void handleCreate(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String name  = safe(req.getParameter("name"));
        String email = safe(req.getParameter("email")).toLowerCase(Locale.ROOT);
        String pass  = safe(req.getParameter("password"));
        String roleP = safe(req.getParameter("role")).toUpperCase(Locale.ROOT);

        // تحقق بسيط
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || roleP.isEmpty()) {
            req.setAttribute("error", "جميع الحقول مطلوبة.");
            req.getRequestDispatcher("/WEB-INF/add.jsp").forward(req, resp);
            return;
        }
        User.Role role;
        try {
            role = User.Role.valueOf(roleP); // ADMIN or USER
        } catch (IllegalArgumentException ex) {
            req.setAttribute("error", "قيمة الدور غير صالحة.");
            req.getRequestDispatcher("/WEB-INF/add.jsp").forward(req, resp);
            return;
        }
        if (pass.length() < 8) {
            req.setAttribute("error", "كلمة المرور يجب أن تكون 8 أحرف على الأقل.");
            req.getRequestDispatcher("/WEB-INF/add.jsp").forward(req, resp);
            return;
        }

        try (Connection cn = SqlConector.get()) {
            UserDao userDao = new UserDao(cn);

            if (userDao.findByEmail(email).isPresent()) {
                req.setAttribute("error", "هذا البريد مستخدم بالفعل.");
                req.getRequestDispatcher("/WEB-INF/add.jsp").forward(req, resp);
                return;
            }

            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setProvider("LOCAL");
            u.setRole(role);
            u.setPasswordHash(BCrypt.hashpw(pass, BCrypt.gensalt(12)));

            userDao.save(u);

            flash(req, "تم إنشاء المستخدم بنجاح.", null);
            resp.sendRedirect(req.getContextPath() + "/homeadmin");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "حدث خطأ أثناء إنشاء المستخدم.");
            req.getRequestDispatcher("/WEB-INF/add.jsp").forward(req, resp);
        }
    }

    // ------ Delete user (POST /homeadmin with action=delete) ------
    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User current = (User) session.getAttribute("user");

        String idStr = req.getParameter("id");
        long idToDelete;
        try {
            idToDelete = Long.parseLong(idStr);
        } catch (Exception e) {
            flash(req, null, "مُعرّف الحساب غير صالح.");
            resp.sendRedirect(req.getContextPath() + "/homeadmin");
            return;
        }

        if (idToDelete == current.getId()) {
            flash(req, null, "لا يمكنك حذف حسابك الشخصي.");
            resp.sendRedirect(req.getContextPath() + "/homeadmin");
            return;
        }

        try (Connection cn = SqlConector.get()) {
            UserDao userDao = new UserDao(cn);
            Optional<User> maybe = userDao.findById(idToDelete);
            if (maybe.isEmpty()) {
                flash(req, null, "الحساب غير موجود.");
                resp.sendRedirect(req.getContextPath() + "/homeadmin");
                return;
            }

            userDao.delete(idToDelete);
            flash(req, "تم حذف الحساب بنجاح.", null);
            resp.sendRedirect(req.getContextPath() + "/homeadmin");
        } catch (Exception e) {
            e.printStackTrace();
            flash(req, null, "خطأ أثناء محاولة حذف الحساب.");
            resp.sendRedirect(req.getContextPath() + "/homeadmin");
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
