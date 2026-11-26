package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Examen;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamenDao {

    public List<Examen> findByConsultation(int idConsultation) throws SQLException {
        List<Examen> list = new ArrayList<>();
        String sql = """
            SELECT e.*, p.libelle AS libelle_prestation, p.categorie AS categorie_prestation
            FROM examen e
            JOIN prestation p ON e.id_prestation = p.id_prestation
            WHERE e.id_consultation = ?
            ORDER BY e.date_examen DESC
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public int insert(Examen e) throws SQLException {
        String sql = "INSERT INTO examen (id_consultation, id_prestation, resultat, date_examen) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getIdConsultation());
            ps.setInt(2, e.getIdPrestation());
            ps.setString(3, e.getResultat());
            ps.setTimestamp(4, e.getDateExamen() != null ? Timestamp.valueOf(e.getDateExamen()) : new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Impossible d'insérer l'examen.");
    }

    private Examen map(ResultSet rs) throws SQLException {
        Examen e = new Examen();
        e.setId(rs.getInt("id_examen"));
        e.setIdConsultation(rs.getInt("id_consultation"));
        e.setIdPrestation(rs.getInt("id_prestation"));
        e.setResultat(rs.getString("resultat"));
        Timestamp ts = rs.getTimestamp("date_examen");
        if (ts != null) {
            e.setDateExamen(ts.toLocalDateTime());
        }
        e.setLibellePrestation(rs.getString("libelle_prestation"));
        e.setCategoriePrestation(rs.getString("categorie_prestation"));
        return e;
    }
}
