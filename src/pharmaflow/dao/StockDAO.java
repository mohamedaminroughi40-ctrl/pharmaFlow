package pharmaflow.dao;

import pharmaflow.db.DatabaseConnection;
import pharmaflow.db.Tx;
import pharmaflow.model.Demande;
import pharmaflow.model.Stock;
import pharmaflow.model.StockLine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Stocks (RG-14 a RG-16) et demandes aux fournisseurs (F17). */
public class StockDAO {

    /** RG-14 : liste des stocks. */
    public List<Stock> list() throws SQLException {
        List<Stock> stocks = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT id_stock, label_stock, adresse_stock FROM stock ORDER BY id_stock");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) stocks.add(new Stock(rs.getInt(1), rs.getString(2), rs.getString(3)));
        }
        return stocks;
    }

    /** RG-14 : tous les medicaments avec leur quantite dans ce stock (0 si absent) et leur quantite totale. */
    public List<StockLine> contents(int idStock) throws SQLException {
        String sql = "SELECT m.id_med, m.nom_med, COALESCE(s.quantite_stock, 0), "
                   + "COALESCE((SELECT SUM(t.quantite_stock) FROM stocker t WHERE t.id_med = m.id_med), 0), "
                   + "m.seuil_minimal "
                   + "FROM medicament m LEFT JOIN stocker s ON s.id_med = m.id_med AND s.id_stock = ? "
                   + "ORDER BY m.nom_med";
        List<StockLine> lines = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idStock);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add(new StockLine(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getInt(5)));
                }
            }
        }
        return lines;
    }

    /** RG-15 / F16 : fixe la quantite d'un medicament dans un stock (>= 0). */
    public void ajuster(int idStock, int idMed, int quantite) throws SQLException {
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative.");
        }
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO stocker (id_stock, id_med, quantite_stock) VALUES (?,?,?) "
                   + "ON DUPLICATE KEY UPDATE quantite_stock = ?")) {
            ps.setInt(1, idStock);
            ps.setInt(2, idMed);
            ps.setInt(3, quantite);
            ps.setInt(4, quantite);
            ps.executeUpdate();
        }
    }

    /** RG-16 / F18 : reception de marchandise ; le stock augmente automatiquement. */
    public void approvisionner(int idFourn, int idMed, int idStock, int quantite) throws SQLException {
        Tx.run(cn -> {
            applySupply(cn, idFourn, idMed, idStock, quantite);
            return null;
        });
    }

    /** F17 : demande de nouvelles quantites a un fournisseur (les demandes identiques s'additionnent). */
    public void demander(int idFourn, int idMed, int quantite) throws SQLException {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité demandée doit être strictement supérieure à zéro.");
        }
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO demander (id_fourn, id_med, quantite_dem) VALUES (?,?,?) "
                   + "ON DUPLICATE KEY UPDATE quantite_dem = quantite_dem + ?")) {
            ps.setInt(1, idFourn);
            ps.setInt(2, idMed);
            ps.setInt(3, quantite);
            ps.setInt(4, quantite);
            ps.executeUpdate();
        }
    }

    public List<Demande> demandes() throws SQLException {
        String sql = "SELECT d.id_fourn, f.nom_fourn, d.id_med, m.nom_med, d.quantite_dem "
                   + "FROM demander d JOIN fournisseur f ON f.id_fourn = d.id_fourn "
                   + "JOIN medicament m ON m.id_med = d.id_med ORDER BY f.nom_fourn, m.nom_med";
        List<Demande> list = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Demande(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getInt(5)));
            }
        }
        return list;
    }

    public void annuler(int idFourn, int idMed) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "DELETE FROM demander WHERE id_fourn = ? AND id_med = ?")) {
            ps.setInt(1, idFourn);
            ps.setInt(2, idMed);
            ps.executeUpdate();
        }
    }

    /** Le fournisseur a livre ce qui etait demande : le stock augmente et la demande est cloturee. */
    public void recevoir(int idFourn, int idMed, int idStock) throws SQLException {
        Tx.run(cn -> {
            int quantite;
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT quantite_dem FROM demander WHERE id_fourn = ? AND id_med = ? FOR UPDATE")) {
                ps.setInt(1, idFourn);
                ps.setInt(2, idMed);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new IllegalStateException("Cette demande n'existe plus.");
                    quantite = rs.getInt(1);
                }
            }
            applySupply(cn, idFourn, idMed, idStock, quantite);
            try (PreparedStatement ps = cn.prepareStatement(
                    "DELETE FROM demander WHERE id_fourn = ? AND id_med = ?")) {
                ps.setInt(1, idFourn);
                ps.setInt(2, idMed);
                ps.executeUpdate();
            }
            return null;
        });
    }

    /** Met a jour "stocker" (+), "remplir" (cumul fournisseur/stock) et "garantir". */
    private void applySupply(Connection cn, int idFourn, int idMed, int idStock, int quantite) throws SQLException {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité fournie doit être strictement supérieure à zéro.");
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO stocker (id_stock, id_med, quantite_stock) VALUES (?,?,?) "
              + "ON DUPLICATE KEY UPDATE quantite_stock = quantite_stock + ?")) {
            ps.setInt(1, idStock);
            ps.setInt(2, idMed);
            ps.setInt(3, quantite);
            ps.setInt(4, quantite);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO remplir (id_fourn, id_stock, quantite_fourn) VALUES (?,?,?) "
              + "ON DUPLICATE KEY UPDATE quantite_fourn = quantite_fourn + ?")) {
            ps.setInt(1, idFourn);
            ps.setInt(2, idStock);
            ps.setInt(3, quantite);
            ps.setInt(4, quantite);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT IGNORE INTO garantir (id_fourn, id_med) VALUES (?,?)")) {
            ps.setInt(1, idFourn);
            ps.setInt(2, idMed);
            ps.executeUpdate();
        }
    }
}
