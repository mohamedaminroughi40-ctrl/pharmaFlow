package pharmaflow.dao;

import pharmaflow.db.DatabaseConnection;
import pharmaflow.db.Tx;
import pharmaflow.model.Medicament;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Medicaments : CRUD, recherche, categories (via "appartenir") et quantite totale en stock (via "stocker"). */
public class MedicamentDAO {

    private static final String BASE =
            "SELECT m.id_med AS id, m.nom_med AS nom, m.desc_med AS descr, m.prix_unitaire AS prix, "
          + "m.seuil_minimal AS seuil, "
          + "COALESCE((SELECT SUM(s.quantite_stock) FROM stocker s WHERE s.id_med = m.id_med), 0) AS qte, "
          + "COALESCE((SELECT GROUP_CONCAT(c.label_cat ORDER BY c.label_cat SEPARATOR ', ') FROM appartenir a "
          + "JOIN categorie c ON c.id_cat = a.id_cat WHERE a.id_med = m.id_med), '') AS cats "
          + "FROM medicament m";

    /** Recherche par nom ou par identifiant (texte vide = tous les medicaments). */
    public List<Medicament> search(String text) throws SQLException {
        boolean filtered = text != null && !text.isBlank();
        String sql = "SELECT * FROM (" + BASE + ") t "
                + (filtered ? "WHERE nom LIKE ? OR id = ? " : "") + "ORDER BY nom";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (filtered) {
                ps.setString(1, "%" + text.trim() + "%");
                int id;
                try { id = Integer.parseInt(text.trim()); } catch (NumberFormatException e) { id = -1; }
                ps.setInt(2, id);
            }
            return read(ps);
        }
    }

    /** RG-17 : medicaments dont la quantite est inferieure au seuil minimal. */
    public List<Medicament> lowStock() throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT * FROM (" + BASE + ") t WHERE qte < seuil ORDER BY nom")) {
            return read(ps);
        }
    }

    /** RG-04 : un medicament est rattache a au moins une categorie. Le stock est gere dans le module Stock. */
    public int insert(Medicament m, List<String> categories) throws SQLException {
        return Tx.run(cn -> {
            int id;
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO medicament (nom_med, desc_med, prix_unitaire, seuil_minimal) VALUES (?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, m.nom());
                ps.setString(2, Tx.orNull(m.desc()));
                ps.setBigDecimal(3, m.prix());
                ps.setInt(4, m.seuil());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }
            }
            link(cn, id, categories);
            return id;
        });
    }

    /** RG-06 */
    public void update(int id, Medicament m, List<String> categories) throws SQLException {
        Tx.run(cn -> {
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE medicament SET nom_med = ?, desc_med = ?, prix_unitaire = ?, seuil_minimal = ? "
                  + "WHERE id_med = ?")) {
                ps.setString(1, m.nom());
                ps.setString(2, Tx.orNull(m.desc()));
                ps.setBigDecimal(3, m.prix());
                ps.setInt(4, m.seuil());
                ps.setInt(5, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM appartenir WHERE id_med = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            link(cn, id, categories);
            return null;
        });
    }

    /** RG-07 : supprime aussi les entrees de stock ; refuse si le medicament figure deja dans une vente. */
    public void delete(int id) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM medicament WHERE id_med = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void link(Connection cn, int idMed, List<String> categories) throws SQLException {
        if (categories.isEmpty()) {
            throw new IllegalStateException("Choisissez au moins une catégorie.");
        }
        for (String categorie : categories) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO appartenir (id_med, id_cat) SELECT ?, id_cat FROM categorie WHERE label_cat = ?")) {
                ps.setInt(1, idMed);
                ps.setString(2, categorie);
                if (ps.executeUpdate() == 0) {
                    throw new IllegalStateException("Catégorie introuvable : " + categorie);
                }
            }
        }
    }

    private List<Medicament> read(PreparedStatement ps) throws SQLException {
        List<Medicament> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Medicament(rs.getInt("id"), rs.getString("nom"), rs.getString("descr"),
                        rs.getBigDecimal("prix"), rs.getInt("seuil"), rs.getInt("qte"), rs.getString("cats")));
            }
        }
        return list;
    }
}
