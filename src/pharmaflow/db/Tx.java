package pharmaflow.db;

import java.sql.Connection;
import java.sql.SQLException;

/** Execute un bloc de requetes dans une transaction (tout ou rien). */
public final class Tx {

    @FunctionalInterface
    public interface Work<T> {
        T run(Connection cn) throws SQLException;
    }

    private Tx() { }

    public static <T> T run(Work<T> work) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                T result = work.run(cn);
                cn.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    /** Une valeur vide est enregistree comme NULL en base. */
    public static String orNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
