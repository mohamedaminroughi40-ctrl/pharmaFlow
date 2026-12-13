package pharmaflow.dao;

import pharmaflow.db.DatabaseConnection;
import pharmaflow.db.Tx;
import pharmaflow.model.LigneVente;
import pharmaflow.model.SaleResult;
import pharmaflow.model.Vente;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VenteDAO {

    // Le client d'une vente est lu dans "acheter" (relation ternaire Vente - Medicament - Client).
    private static final String HEADER =
            "SELECT v.id_vt, v.date_vt, v.montant_total, CONCAT(p.prenom_pharm, ' ', p.nom_pharm), "
          + "COALESCE((SELECT CONCAT(c.prenom_cl, ' ', c.nom_cl) FROM acheter a "
          + "JOIN client c ON c.id_cl = a.id_cl WHERE a.id_vt = v.id_vt LIMIT 1), '-') "
          + "FROM vente v JOIN pharmacien p ON p.id_pharm = v.id_pharm ";

    /**
     * Enregistre une vente en une seule transaction :
     * RG-18 client + pharmacien, RG-19 verifie le stock, RG-20 calcule le total, RG-21 diminue le stock.
     * Si une ligne est refusee, rien n'est enregistre.
     */
    public SaleResult create(int idPharm, int idClient, List<LigneVente> lignes) throws SQLException {
        if (lignes.isEmpty()) {
            throw new IllegalStateException("La vente ne contient aucun médicament.");
        }
        return Tx.run(cn -> {
            // RG-19 : disponibilite (tous stocks confondus), et prix pris dans la base (RG-20)
            BigDecimal total = BigDecimal.ZERO;
            for (LigneVente l : lignes) {
                if (l.quantite() <= 0) {
                    throw new IllegalStateException("Les quantités vendues doivent être supérieures à zéro.");
                }
                int dispo;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT COALESCE(SUM(quantite_stock), 0) FROM stocker WHERE id_med = ? FOR UPDATE")) {
                    ps.setInt(1, l.idMed());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        dispo = rs.getInt(1);
                    }
                }
                BigDecimal prix;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT prix_unitaire FROM medicament WHERE id_med = ?")) {
                    ps.setInt(1, l.idMed());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Médicament introuvable : " + l.nomMed());
                        }
                        prix = rs.getBigDecimal(1);
                    }
                }
                if (l.quantite() > dispo) {
                    throw new IllegalStateException("Stock insuffisant pour « " + l.nomMed()
                            + " » : disponible " + dispo + ", demandé " + l.quantite() + ".");
                }
                total = total.add(prix.multiply(BigDecimal.valueOf(l.quantite())));
            }

            int idVente;
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO vente (id_pharm, montant_total) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idPharm);
                ps.setBigDecimal(2, total);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    idVente = keys.getInt(1);
                }
            }

            List<String> alertes = new ArrayList<>();
            for (LigneVente l : lignes) {
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO acheter (id_vt, id_med, id_cl, quantite_med) VALUES (?,?,?,?)")) {
                    ps.setInt(1, idVente);
                    ps.setInt(2, l.idMed());
                    ps.setInt(3, idClient);
                    ps.setInt(4, l.quantite());
                    ps.executeUpdate();
                }
                deduct(cn, l.idMed(), l.quantite());
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT m.nom_med, m.seuil_minimal, COALESCE(SUM(s.quantite_stock), 0) "
                      + "FROM medicament m LEFT JOIN stocker s ON s.id_med = m.id_med "
                      + "WHERE m.id_med = ? GROUP BY m.id_med, m.nom_med, m.seuil_minimal")) {
                    ps.setInt(1, l.idMed());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(3) < rs.getInt(2)) {
                            alertes.add(rs.getString(1) + " : reste " + rs.getInt(3)
                                    + " (seuil minimal " + rs.getInt(2) + ")");
                        }
                    }
                }
            }
            return new SaleResult(idVente, alertes);
        });
    }

    /** RG-21 : retire la quantite vendue des stocks, dans l'ordre des stocks. */
    private void deduct(Connection cn, int idMed, int quantite) throws SQLException {
        int remaining = quantite;
        try (PreparedStatement sel = cn.prepareStatement(
                "SELECT id_stock, quantite_stock FROM stocker "
              + "WHERE id_med = ? AND quantite_stock > 0 ORDER BY id_stock FOR UPDATE");
             PreparedStatement upd = cn.prepareStatement(
                "UPDATE stocker SET quantite_stock = quantite_stock - ? WHERE id_stock = ? AND id_med = ?")) {
            sel.setInt(1, idMed);
            try (ResultSet rs = sel.executeQuery()) {
                while (remaining > 0 && rs.next()) {
                    int take = Math.min(remaining, rs.getInt(2));
                    upd.setInt(1, take);
                    upd.setInt(2, rs.getInt(1));
                    upd.setInt(3, idMed);
                    upd.executeUpdate();
                    remaining -= take;
                }
            }
        }
    }

    /** Historique des ventes (sans les lignes). */
    public List<Vente> list() throws SQLException {
        List<Vente> list = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(HEADER + "ORDER BY v.date_vt DESC, v.id_vt DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Vente(rs.getInt(1), rs.getTimestamp(2).toLocalDateTime(), rs.getBigDecimal(3),
                        rs.getString(4), rs.getString(5), List.of()));
            }
        }
        return list;
    }

    /** Une vente avec le detail de ses lignes. */
    public Vente get(int id) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection()) {
            Vente header;
            try (PreparedStatement ps = cn.prepareStatement(HEADER + "WHERE v.id_vt = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new IllegalStateException("Vente introuvable.");
                    header = new Vente(rs.getInt(1), rs.getTimestamp(2).toLocalDateTime(), rs.getBigDecimal(3),
                            rs.getString(4), rs.getString(5), List.of());
                }
            }
            List<LigneVente> lignes = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT a.id_med, m.nom_med, m.prix_unitaire, a.quantite_med "
                  + "FROM acheter a JOIN medicament m ON m.id_med = a.id_med "
                  + "WHERE a.id_vt = ? ORDER BY m.nom_med")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lignes.add(new LigneVente(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3), rs.getInt(4)));
                    }
                }
            }
            return new Vente(header.id(), header.date(), header.montant(), header.pharmacien(),
                    header.client(), lignes);
        }
    }
}
