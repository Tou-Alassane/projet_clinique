package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.RendezVous;
import brou.djire.tou.projet_clinique.model.StatutRdv;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RendezVousDao {

    private static final String SELECT_BASE = """
        SELECT r.*,
               CONCAT(p.prenom,' ',p.nom) AS nom_patient,
               p.telephone AS telephone_patient,
               CONCAT(m.prenom,' ',m.nom) AS nom_medecin
        FROM rendez_vous r
        JOIN patient p ON r.id_patient = p.id_patient
        JOIN medecin m ON r.id_medecin = m.id_medecin
        """;

    public List<RendezVous> findAll() throws SQLException {
        return query(SELECT_BASE + " ORDER BY r.date_rdv DESC");
    }

    public List<RendezVous> findByMedecin(int idMedecin) throws SQLException {
        List<RendezVous> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE r.id_medecin = ? ORDER BY r.date_rdv ASC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMedecin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<RendezVous> findDuJourByMedecin(int idMedecin) throws SQLException {
        List<RendezVous> list = new ArrayList<>();
        String sql = SELECT_BASE +
            " WHERE r.id_medecin = ? AND DATE(r.date_rdv) = CURDATE()" +
            " AND r.statut NOT IN ('ANNULE','TERMINE') ORDER BY r.date_rdv ASC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMedecin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<RendezVous> findAVenirByMedecin(int idMedecin) throws SQLException {
        List<RendezVous> list = new ArrayList<>();
        String sql = SELECT_BASE +
            " WHERE r.id_medecin = ? AND r.date_rdv > NOW()" +
            " AND r.statut NOT IN ('ANNULE','TERMINE') ORDER BY r.date_rdv ASC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMedecin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<RendezVous> findByPatient(int idPatient) throws SQLException {
        List<RendezVous> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE r.id_patient = ? ORDER BY r.date_rdv DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public long countEnAttente() throws SQLException {
        String sql = "SELECT COUNT(*) FROM rendez_vous WHERE statut = 'EN_ATTENTE'";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public int insert(RendezVous r) throws SQLException {
        String sql = """
            INSERT INTO rendez_vous (id_patient, id_medecin, id_admin, date_rdv, motif, urgence, statut, notes)
            VALUES (?,?,?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getIdPatient());
            ps.setInt(2, r.getIdMedecin());
            if (r.getIdAdmin() != null) ps.setInt(3, r.getIdAdmin()); else ps.setNull(3, Types.INTEGER);
            ps.setTimestamp(4, Timestamp.valueOf(r.getDateRdv()));
            ps.setString(5, r.getMotif());
            ps.setBoolean(6, r.isUrgence());
            ps.setString(7, r.getStatut().name());
            ps.setString(8, r.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insertion RDV sans clé générée");
    }

    public void updateStatut(int id, StatutRdv statut) throws SQLException {
        String sql = "UPDATE rendez_vous SET statut = ? WHERE id_rdv = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void updateDate(int id, java.time.LocalDateTime nouvelleDate, StatutRdv statut) throws SQLException {
        String sql = "UPDATE rendez_vous SET date_rdv = ?, statut = ? WHERE id_rdv = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(nouvelleDate));
            ps.setString(2, statut.name());
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    private List<RendezVous> query(String sql) throws SQLException {
        List<RendezVous> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private RendezVous map(ResultSet rs) throws SQLException {
        RendezVous r = new RendezVous();
        r.setId(rs.getInt("id_rdv"));
        r.setIdPatient(rs.getInt("id_patient"));
        r.setIdMedecin(rs.getInt("id_medecin"));
        int idAdmin = rs.getInt("id_admin");
        if (!rs.wasNull()) r.setIdAdmin(idAdmin);
        Timestamp ts = rs.getTimestamp("date_rdv");
        if (ts != null) r.setDateRdv(ts.toLocalDateTime());
        r.setMotif(rs.getString("motif"));
        r.setUrgence(rs.getBoolean("urgence"));
        r.setStatut(StatutRdv.valueOf(rs.getString("statut")));
        r.setNotes(rs.getString("notes"));
        r.setNomPatient(rs.getString("nom_patient"));
        r.setNomMedecin(rs.getString("nom_medecin"));
        r.setTelephonePatient(rs.getString("telephone_patient"));
        return r;
    }
}
