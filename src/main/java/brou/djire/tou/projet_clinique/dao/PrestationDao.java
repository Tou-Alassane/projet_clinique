package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Prestation;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestationDao {

    public List<Prestation> findAll() throws SQLException {
        List<Prestation> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM prestation ORDER BY libelle")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    private Prestation map(ResultSet rs) throws SQLException {
        Prestation p = new Prestation();
        p.setId(rs.getInt("id_prestation"));
        p.setLibelle(rs.getString("libelle"));
        p.setPrix(rs.getBigDecimal("prix"));
        p.setCategorie(rs.getString("categorie"));
        return p;
    }
}
