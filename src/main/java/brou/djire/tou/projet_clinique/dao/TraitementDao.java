package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Traitement;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TraitementDao {

    public List<Traitement> findByConsultation(int idConsultation) throws SQLException {
        List<Traitement> list = new ArrayList<>();
        String sql = "SELECT * FROM traitement WHERE id_consultation = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Traitement t) throws SQLException {
        String sql = """
            INSERT INTO traitement (id_consultation, libelle, type, dosage, duree, quantite, prix_unitaire, notes)
            VALUES (?,?,?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getIdConsultation());
            ps.setString(2, t.getLibelle());
            ps.setString(3, t.getType());
            ps.setString(4, t.getDosage());
            ps.setString(5, t.getDuree());
            ps.setInt(6, t.getQuantite());
            ps.setBigDecimal(7, t.getPrixUnitaire());
            ps.setString(8, t.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insertion traitement sans clé");
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM traitement WHERE id_traitement = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public java.math.BigDecimal totalByConsultation(int idConsultation) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantite * prix_unitaire), 0) FROM traitement WHERE id_consultation = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    private Traitement map(ResultSet rs) throws SQLException {
        Traitement t = new Traitement();
        t.setId(rs.getInt("id_traitement"));
        t.setIdConsultation(rs.getInt("id_consultation"));
        t.setLibelle(rs.getString("libelle"));
        t.setType(rs.getString("type"));
        t.setDosage(rs.getString("dosage"));
        t.setDuree(rs.getString("duree"));
        t.setQuantite(rs.getInt("quantite"));
        t.setPrixUnitaire(rs.getBigDecimal("prix_unitaire"));
        t.setNotes(rs.getString("notes"));
        return t;
    }
}
