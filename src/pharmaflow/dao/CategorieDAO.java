package pharmaflow.dao;

import pharmaflow.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {

    public List<String> list() throws SQLException {
        List<String> result = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT label_cat FROM categorie ORDER BY label_cat");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(rs.getString(1));
        }
        return result;
    }

    public void add(String label) throws SQLException {
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("INSERT INTO categorie (label_cat) VALUES (?)")) {
            ps.setString(1, label);
            ps.executeUpdate();
        }
    }
}
