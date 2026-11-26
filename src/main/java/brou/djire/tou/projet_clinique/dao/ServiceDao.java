package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Service;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDao {

    public List<Service> findAll() throws SQLException {
        List<Service> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM service ORDER BY libelle")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Service map(ResultSet rs) throws SQLException {
        Service s = new Service();
        s.setId(rs.getInt("id_service"));
        s.setLibelle(rs.getString("libelle"));
        s.setDescription(rs.getString("description"));
        return s;
    }
}
