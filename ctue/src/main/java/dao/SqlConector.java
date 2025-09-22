package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class SqlConector {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/ctue?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";   // your MySQL user
    private static final String PASS = "";       // empty if no password in XAMPP

    public static Connection get() throws Exception {
        Class.forName(DRIVER);
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
