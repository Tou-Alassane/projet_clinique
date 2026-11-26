package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.ReportRdv;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportRdvDao {

    public int insert(ReportRdv report) throws SQLException {
        String sql = """
            INSERT INTO report_rdv (id_rdv, id_medecin, ancienne_date, nouvelle_date, motif_report)
            VALUES (?,?,?,?,?)
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, report.getIdRdv());
            ps.setInt(2, report.getIdMedecin());
            ps.setTimestamp(3, Timestamp.valueOf(report.getAncienneDate()));
            ps.setTimestamp(4, Timestamp.valueOf(report.getNouvelleDate()));
            ps.setString(5, report.getMotifReport());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insertion report_rdv sans clé");
    }

    public List<ReportRdv> findNonLus() throws SQLException {
        List<ReportRdv> list = new ArrayList<>();
        String sql = """
            SELECT rr.*,
                   CONCAT(m.prenom,' ',m.nom) AS nom_medecin,
                   CONCAT(p.prenom,' ',p.nom) AS nom_patient
            FROM report_rdv rr
            JOIN rendez_vous rv ON rr.id_rdv = rv.id_rdv
            JOIN patient p ON rv.id_patient = p.id_patient
            JOIN medecin m ON rr.id_medecin = m.id_medecin
            WHERE rr.notif_admin_lue = 0
            ORDER BY rr.date_report DESC
            """;
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void marquerLu(int idReport) throws SQLException {
        String sql = "UPDATE report_rdv SET notif_admin_lue = 1 WHERE id_report = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idReport);
            ps.executeUpdate();
        }
    }

    private ReportRdv map(ResultSet rs) throws SQLException {
        ReportRdv r = new ReportRdv();
        r.setId(rs.getInt("id_report"));
        r.setIdRdv(rs.getInt("id_rdv"));
        r.setIdMedecin(rs.getInt("id_medecin"));
        Timestamp ts1 = rs.getTimestamp("ancienne_date");
        if (ts1 != null) r.setAncienneDate(ts1.toLocalDateTime());
        Timestamp ts2 = rs.getTimestamp("nouvelle_date");
        if (ts2 != null) r.setNouvelleDate(ts2.toLocalDateTime());
        r.setMotifReport(rs.getString("motif_report"));
        r.setNotifAdminLue(rs.getBoolean("notif_admin_lue"));
        Timestamp ts3 = rs.getTimestamp("date_report");
        if (ts3 != null) r.setDateReport(ts3.toLocalDateTime());
        r.setNomMedecin(rs.getString("nom_medecin"));
        r.setNomPatient(rs.getString("nom_patient"));
        return r;
    }
}
