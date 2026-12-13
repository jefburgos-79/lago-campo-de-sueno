package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private ConexionBD() { }

    public static Connection obtener() throws SQLException {
        String url  = System.getenv().getOrDefault("DB_URL",
                "jdbc:mysql://localhost:3306/lago_campo_de_sueno?useUnicode=true&characterEncoding=UTF-8");
        String user = System.getenv().getOrDefault("DB_USER", "root");
        String pass = System.getenv().getOrDefault("DB_PASS", "");
        return DriverManager.getConnection(url, user, pass);
    }
}
