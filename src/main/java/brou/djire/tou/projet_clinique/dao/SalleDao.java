package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Salle;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SalleDao {

    public List<Salle> findAll() throws SQLException {
        List<Salle> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM salle ORDER BY nom")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Optional<Salle> findById(int id) throws SQLException {
        String sql = "SELECT * FROM salle WHERE id_salle = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    private Salle map(ResultSet rs) throws SQLException {
        Salle s = new Salle();
        s.setId(rs.getInt("id_salle"));
        s.setNom(rs.getString("nom"));
        s.setTypeSalle(rs.getString("type_salle"));
        s.setCapacite(rs.getInt("capacite"));
        s.setDisponible(rs.getBoolean("disponible"));
        return s;
    }
}
