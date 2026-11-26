package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Assurance;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssuranceDao {

    public List<Assurance> findAll() throws SQLException {
        List<Assurance> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM assurance ORDER BY nom")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    /** Retourne les assurances liées à un patient (avec le n° de police). */
    public List<Assurance> findByPatient(int idPatient) throws SQLException {
        List<Assurance> list = new ArrayList<>();
        String sql = """
            SELECT a.*, ap.numero_police FROM assurance a
            JOIN assurance_patient ap ON a.id_assurance = ap.id_assurance
            WHERE ap.id_patient = ? AND ap.actif = 1
            ORDER BY ap.id
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Assurance a = map(rs);
                    a.setNumeroPolice(rs.getString("numero_police"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    /** Supprime tous les rattachements d'assurance d'un patient (utilisé lors d'une mise à jour). */
    public void deleteLinksForPatient(int idPatient) throws SQLException {
        String sql = "DELETE FROM assurance_patient WHERE id_patient = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPatient);
            ps.executeUpdate();
        }
    }

    /** Rattache une assurance à un patient (avec son numéro de police / carte). */
    public void linkPatient(int idPatient, int idAssurance, String numeroPolice) throws SQLException {
        String sql = "INSERT INTO assurance_patient (id_patient, id_assurance, numero_police, actif) VALUES (?,?,?,1)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPatient);
            ps.setInt(2, idAssurance);
            ps.setString(3, (numeroPolice == null || numeroPolice.isBlank()) ? null : numeroPolice.trim());
            ps.executeUpdate();
        }
    }

    private Assurance map(ResultSet rs) throws SQLException {
        Assurance a = new Assurance();
        a.setId(rs.getInt("id_assurance"));
        a.setNom(rs.getString("nom"));
        a.setTauxPriseEnCharge(rs.getBigDecimal("taux_prise_en_charge"));
        a.setContact(rs.getString("contact"));
        return a;
    }
}
