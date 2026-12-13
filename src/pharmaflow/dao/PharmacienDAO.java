package pharmaflow.dao;

import pharmaflow.db.DatabaseConnection;
import pharmaflow.model.Pharmacien;
import pharmaflow.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Acces a la table pharmacien (RG-01 : connexion du pharmacien). */
public class PharmacienDAO {

    private static final String SQL_LOGIN =
            "SELECT id_pharm, nom_pharm, prenom_pharm, login_pharm, password_pharm "
          + "FROM pharmacien WHERE login_pharm = ?";

    /**
     * @return le pharmacien si les identifiants sont valides, sinon null.
     * @throws SQLException si la base est inaccessible.
     */
    public Pharmacien authenticate(String login, String password) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_LOGIN)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_pharm"))) {
                    return new Pharmacien(
                            rs.getInt("id_pharm"),
                            rs.getString("nom_pharm"),
                            rs.getString("prenom_pharm"),
                            rs.getString("login_pharm"));
                }
            }
        }
        return null;
    }
}
