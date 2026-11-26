package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Facture;
import brou.djire.tou.projet_clinique.model.StatutFacture;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FactureDao {

    private static final String SELECT_BASE = """
        SELECT f.*, CONCAT(p.prenom,' ',p.nom) AS nom_patient
        FROM facture f
        JOIN consultation c ON f.id_consultation = c.id_consultation
        JOIN patient p ON c.id_patient = p.id_patient
        """;

    public List<Facture> findAll() throws SQLException {
        List<Facture> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SELECT_BASE + " ORDER BY f.date_facture DESC")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Optional<Facture> findByConsultation(int idConsultation) throws SQLException {
        String sql = SELECT_BASE + " WHERE f.id_consultation = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public List<Facture> findByPatient(int idPatient) throws SQLException {
        List<Facture> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE c.id_patient = ? ORDER BY f.date_facture DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Facture f) throws SQLException {
        String sql = """
            INSERT INTO facture (id_consultation, numero_facture, montant_soins,
              montant_consultation, montant_total, taux_assurance1, montant_assurance1,
              taux_assurance2, montant_assurance2, montant_patient, montant_paye, statut, notes_caisse)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, f.getIdConsultation());
            ps.setString(2, f.getNumeroFacture());
            ps.setBigDecimal(3, f.getMontantSoins());
            ps.setBigDecimal(4, f.getMontantConsultation());
            ps.setBigDecimal(5, f.getMontantTotal());
            ps.setBigDecimal(6, f.getTauxAssurance1());
            ps.setBigDecimal(7, f.getMontantAssurance1());
            ps.setBigDecimal(8, f.getTauxAssurance2());
            ps.setBigDecimal(9, f.getMontantAssurance2());
            ps.setBigDecimal(10, f.getMontantPatient());
            ps.setBigDecimal(11, f.getMontantPaye());
            ps.setString(12, f.getStatut().name());
            ps.setString(13, f.getNotesCaisse());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insertion facture sans clé");
    }

    public void updatePaiement(int id, BigDecimal montantPaye, StatutFacture statut) throws SQLException {
        String sql = "UPDATE facture SET montant_paye=?, statut=? WHERE id_facture=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, montantPaye);
            ps.setString(2, statut.name());
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public BigDecimal recettesDuJour() throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant_paye),0) FROM facture WHERE DATE(date_facture)=CURDATE()";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    public String genererNumero() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_facture),0)+1 FROM facture";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return String.format("FAC-2026-%05d", rs.getLong(1));
        }
    }

    private Facture map(ResultSet rs) throws SQLException {
        Facture f = new Facture();
        f.setId(rs.getInt("id_facture"));
        f.setIdConsultation(rs.getInt("id_consultation"));
        f.setNumeroFacture(rs.getString("numero_facture"));
        Timestamp ts = rs.getTimestamp("date_facture");
        if (ts != null) f.setDateFacture(ts.toLocalDateTime());
        f.setMontantSoins(rs.getBigDecimal("montant_soins"));
        f.setMontantConsultation(rs.getBigDecimal("montant_consultation"));
        f.setMontantTotal(rs.getBigDecimal("montant_total"));
        f.setTauxAssurance1(rs.getBigDecimal("taux_assurance1"));
        f.setMontantAssurance1(rs.getBigDecimal("montant_assurance1"));
        f.setTauxAssurance2(rs.getBigDecimal("taux_assurance2"));
        f.setMontantAssurance2(rs.getBigDecimal("montant_assurance2"));
        f.setMontantPatient(rs.getBigDecimal("montant_patient"));
        f.setMontantPaye(rs.getBigDecimal("montant_paye"));
        f.setStatut(StatutFacture.valueOf(rs.getString("statut")));
        f.setNotesCaisse(rs.getString("notes_caisse"));
        f.setNomPatient(rs.getString("nom_patient"));
        return f;
    }
}
