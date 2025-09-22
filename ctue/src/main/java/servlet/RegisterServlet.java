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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String nameRaw  = req.getParameter("name");
        String emailRaw = req.getParameter("email");
        String pass     = req.getParameter("password");

        String name  = nameRaw  == null ? "" : nameRaw.trim();
        String email = emailRaw == null ? "" : emailRaw.trim().toLowerCase(Locale.ROOT);
        pass = pass == null ? "" : pass;

        // Champs requis
        if (email.isEmpty() || pass.isEmpty() || name.isEmpty()) {
            req.setAttribute("error", "الاسم، البريد الإلكتروني وكلمة المرور مطلوبة.");
            req.setAttribute("prefillName", name);
            req.setAttribute("prefillEmail", email);
            req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
            return;
        }

        try (Connection cn = SqlConector.get()) {
            UserDao userDao = new UserDao(cn);

            // Si l'email existe déjà → rester sur la page d'inscription et afficher un message
            if (userDao.findByEmail(email).isPresent()) {
                req.setAttribute("error", "هذا البريد مستخدم بالفعل. جرّب بريدًا آخر.");
                req.setAttribute("prefillName", name);
                req.setAttribute("prefillEmail", email);
                req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
                return;
            }

            // Créer l'utilisateur
            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setProvider("LOCAL");        // "LOCAL" ou "GOOGLE"
            u.setRole(User.Role.USER);     // enum

            // Hash du mot de passe
            String hash = BCrypt.hashpw(pass, BCrypt.gensalt(12));
            u.setPasswordHash(hash);

            userDao.save(u);

            // Succès → redirection vers login (avec email prérempli)
            resp.sendRedirect(req.getContextPath() + "/login?registered=1&email=" + urlEncode(email));

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "حدث خطأ غير متوقع. حاول مجددًا.");
            req.setAttribute("prefillName", name);
            req.setAttribute("prefillEmail", email);
            req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
        }
    }

    private String urlEncode(String s) {
        try { return java.net.URLEncoder.encode(s, "UTF-8"); }
        catch (Exception e) { return s; }
    }
}
