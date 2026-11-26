package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Consultation;
import brou.djire.tou.projet_clinique.model.StatutConsultation;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsultationDao {

    private static final String SELECT_BASE = """
        SELECT c.*,
               CONCAT(p.prenom,' ',p.nom) AS nom_patient,
               CONCAT(m.prenom,' ',m.nom) AS nom_medecin,
               s.libelle AS libelle_service
        FROM consultation c
        JOIN patient p ON c.id_patient = p.id_patient
        JOIN medecin m ON c.id_medecin = m.id_medecin
        JOIN service s ON c.id_service = s.id_service
        """;

    public List<Consultation> findAll() throws SQLException {
        return query(SELECT_BASE + " ORDER BY c.date_consultation DESC");
    }

    public List<Consultation> findByPatient(int idPatient) throws SQLException {
        List<Consultation> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE c.id_patient = ? ORDER BY c.date_consultation DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Consultation> findByMedecin(int idMedecin) throws SQLException {
        List<Consultation> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE c.id_medecin = ? ORDER BY c.date_consultation DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMedecin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Optional<Consultation> findById(int id) throws SQLException {
        String sql = SELECT_BASE + " WHERE c.id_consultation = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public long countDuJour() throws SQLException {
        String sql = "SELECT COUNT(*) FROM consultation WHERE DATE(date_consultation) = CURDATE()";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public int insert(Consultation cons) throws SQLException {
        String sql = """
            INSERT INTO consultation (id_patient, id_medecin, id_rdv, id_service,
              taille, poids, temperature, tension, pouls, motif_consultation,
              diagnostic, prescription, acte_medical, acte_consultation, autres,
              date_controle, statut)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cons.getIdPatient());
            ps.setInt(2, cons.getIdMedecin());
            if (cons.getIdRdv() != null) ps.setInt(3, cons.getIdRdv()); else ps.setNull(3, Types.INTEGER);
            ps.setInt(4, cons.getIdService());
            ps.setString(5, cons.getTaille());
            ps.setString(6, cons.getPoids());
            ps.setString(7, cons.getTemperature());
            ps.setString(8, cons.getTension());
            ps.setString(9, cons.getPouls());
            ps.setString(10, cons.getMotifConsultation());
            ps.setString(11, cons.getDiagnostic());
            ps.setString(12, cons.getPrescription());
            ps.setString(13, cons.getActeMedical());
            ps.setString(14, cons.getActeConsultation());
            ps.setString(15, cons.getAutres());
            ps.setDate(16, cons.getDateControle() != null ? Date.valueOf(cons.getDateControle()) : null);
            ps.setString(17, cons.getStatut() != null ? cons.getStatut().name() : StatutConsultation.EN_COURS.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insertion consultation sans clé");
    }

    public void update(Consultation cons) throws SQLException {
        String sql = """
            UPDATE consultation SET taille=?, poids=?, temperature=?, tension=?, pouls=?,
              motif_consultation=?, diagnostic=?, prescription=?, acte_medical=?,
              acte_consultation=?, autres=?, date_controle=?, statut=?
            WHERE id_consultation=?
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cons.getTaille());
            ps.setString(2, cons.getPoids());
            ps.setString(3, cons.getTemperature());
            ps.setString(4, cons.getTension());
            ps.setString(5, cons.getPouls());
            ps.setString(6, cons.getMotifConsultation());
            ps.setString(7, cons.getDiagnostic());
            ps.setString(8, cons.getPrescription());
            ps.setString(9, cons.getActeMedical());
            ps.setString(10, cons.getActeConsultation());
            ps.setString(11, cons.getAutres());
            ps.setDate(12, cons.getDateControle() != null ? Date.valueOf(cons.getDateControle()) : null);
            ps.setString(13, cons.getStatut().name());
            ps.setInt(14, cons.getId());
            ps.executeUpdate();
        }
    }

    private List<Consultation> query(String sql) throws SQLException {
        List<Consultation> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Consultation map(ResultSet rs) throws SQLException {
        Consultation c = new Consultation();
        c.setId(rs.getInt("id_consultation"));
        c.setIdPatient(rs.getInt("id_patient"));
        c.setIdMedecin(rs.getInt("id_medecin"));
        int idRdv = rs.getInt("id_rdv");
        if (!rs.wasNull()) c.setIdRdv(idRdv);
        c.setIdService(rs.getInt("id_service"));
        Timestamp ts = rs.getTimestamp("date_consultation");
        if (ts != null) c.setDateConsultation(ts.toLocalDateTime());
        c.setTaille(rs.getString("taille"));
        c.setPoids(rs.getString("poids"));
        c.setTemperature(rs.getString("temperature"));
        c.setTension(rs.getString("tension"));
        c.setPouls(rs.getString("pouls"));
        c.setMotifConsultation(rs.getString("motif_consultation"));
        c.setDiagnostic(rs.getString("diagnostic"));
        c.setPrescription(rs.getString("prescription"));
        c.setActeMedical(rs.getString("acte_medical"));
        c.setActeConsultation(rs.getString("acte_consultation"));
        c.setAutres(rs.getString("autres"));
        Date dc = rs.getDate("date_controle");
        if (dc != null) c.setDateControle(dc.toLocalDate());
        String statut = rs.getString("statut");
        if (statut != null) c.setStatut(StatutConsultation.valueOf(statut));
        c.setNomPatient(rs.getString("nom_patient"));
        c.setNomMedecin(rs.getString("nom_medecin"));
        c.setLibelleService(rs.getString("libelle_service"));
        return c;
    }
}
