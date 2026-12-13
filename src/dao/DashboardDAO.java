package pharmaflow.dao;

import pharmaflow.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Indicateurs du tableau de bord. */
public class DashboardDAO {

    public record Stats(int medicaments, int clients, int fournisseurs, int ventes, BigDecimal chiffreAffaires) { }

    public Stats load() throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM medicament), (SELECT COUNT(*) FROM client), "
                   + "(SELECT COUNT(*) FROM fournisseur), (SELECT COUNT(*) FROM vente), "
                   + "(SELECT COALESCE(SUM(montant_total), 0) FROM vente)";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new Stats(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4), rs.getBigDecimal(5));
        }
    }
}
