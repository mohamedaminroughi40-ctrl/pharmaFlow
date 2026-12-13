package pharmaflow.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Connexion JDBC a MySQL. Modifier les constantes ci-dessous selon votre installation. */
public final class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/pharmaflow?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASSWORD = "066902";   // <-- votre mot de passe MySQL

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
