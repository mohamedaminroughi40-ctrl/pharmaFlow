package pharmaflow.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Connexion JDBC a MySQL.
 * L'utilisateur et le mot de passe ne sont plus ecrits dans le code : ils sont
 * demandes au demarrage (voir DbCredentialsDialog) puis memorises en memoire seulement.
 */
public final class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/pharmaflow?useSSL=false&allowPublicKeyRetrieval=true"
          + "&serverTimezone=UTC&characterEncoding=UTF-8&connectTimeout=5000";

    private static volatile String user = "";
    private static volatile String password = "";

    private DatabaseConnection() { }

    /** Memorise les identifiants a utiliser pour toutes les prochaines connexions. */
    public static void setCredentials(String user, String password) {
        DatabaseConnection.user = user;
        DatabaseConnection.password = password;
    }

    /** Teste des identifiants sans les memoriser. Leve une SQLException s'ils sont refuses. */
    public static void verify(String user, String password) throws SQLException {
        try (Connection ignored = DriverManager.getConnection(URL, user, password)) {
            // la connexion s'ouvre puis se referme : c'est tout ce qu'on veut savoir
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, user, password);
    }
}
