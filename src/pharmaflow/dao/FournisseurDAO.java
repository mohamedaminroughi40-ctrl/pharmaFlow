package pharmaflow.dao;

import pharmaflow.db.DatabaseConnection;
import pharmaflow.db.Tx;
import pharmaflow.model.Fournisseur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {

    public List<Fournisseur> search(String text) throws SQLException {
        boolean filtered = text != null && !text.isBlank();
        String sql = "SELECT id_fourn, nom_fourn, email_fourn, tele_fourn, adresse_fourn FROM fournisseur "
                + (filtered ? "WHERE nom_fourn LIKE ? OR id_fourn = ? " : "") + "ORDER BY nom_fourn";
        List<Fournisseur> list = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (filtered) {
                ps.setString(1, "%" + text.trim() + "%");
                int id;
                try { id = Integer.parseInt(text.trim()); } catch (NumberFormatException e) { id = -1; }
                ps.setInt(2, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Fournisseur(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5)));
                }
            }
        }
        return list;
    }

    public void insert(Fournisseur f) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO fournisseur (nom_fourn, email_fourn, tele_fourn, adresse_fourn) VALUES (?,?,?,?)")) {
            fill(ps, f);
            ps.executeUpdate();
        }
    }

    public void update(int id, Fournisseur f) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE fournisseur SET nom_fourn = ?, email_fourn = ?, tele_fourn = ?, adresse_fourn = ? "
                   + "WHERE id_fourn = ?")) {
            fill(ps, f);
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM fournisseur WHERE id_fourn = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, Fournisseur f) throws SQLException {
        ps.setString(1, f.nom());
        ps.setString(2, Tx.orNull(f.email()));
        ps.setString(3, Tx.orNull(f.tele()));
        ps.setString(4, Tx.orNull(f.adresse()));
    }
}
