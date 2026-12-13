package pharmaflow.dao;

import pharmaflow.db.DatabaseConnection;
import pharmaflow.db.Tx;
import pharmaflow.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<Client> search(String text) throws SQLException {
        boolean filtered = text != null && !text.isBlank();
        String sql = "SELECT id_cl, nom_cl, prenom_cl, email_cl, tele_cl, adresse_cl FROM client "
                + (filtered ? "WHERE nom_cl LIKE ? OR prenom_cl LIKE ? OR id_cl = ? " : "")
                + "ORDER BY nom_cl, prenom_cl";
        List<Client> list = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (filtered) {
                String like = "%" + text.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                int id;
                try { id = Integer.parseInt(text.trim()); } catch (NumberFormatException e) { id = -1; }
                ps.setInt(3, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Client(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5), rs.getString(6)));
                }
            }
        }
        return list;
    }

    public void insert(Client c) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO client (nom_cl, prenom_cl, email_cl, tele_cl, adresse_cl) VALUES (?,?,?,?,?)")) {
            fill(ps, c);
            ps.executeUpdate();
        }
    }

    public void update(int id, Client c) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE client SET nom_cl = ?, prenom_cl = ?, email_cl = ?, tele_cl = ?, adresse_cl = ? "
                   + "WHERE id_cl = ?")) {
            fill(ps, c);
            ps.setInt(6, id);
            ps.executeUpdate();
        }
    }

    /** RG-13 : refuse si le client a deja des ventes (cle etrangere). */
    public void delete(int id) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM client WHERE id_cl = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, Client c) throws SQLException {
        ps.setString(1, c.nom());
        ps.setString(2, c.prenom());
        ps.setString(3, Tx.orNull(c.email()));
        ps.setString(4, Tx.orNull(c.tele()));
        ps.setString(5, Tx.orNull(c.adresse()));
    }
}
