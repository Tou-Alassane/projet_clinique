package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Patient;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientDao {

    public List<Patient> findAll() throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patient ORDER BY nom, prenom";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    /** Liste des patients avec le résumé de leurs assurances (pour l'écran secrétaire). */
    public List<Patient> findAllAvecAssurances() throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = """
            SELECT p.*, GROUP_CONCAT(a.nom ORDER BY a.nom SEPARATOR ', ') AS assurances
            FROM patient p
            LEFT JOIN assurance_patient ap ON ap.id_patient = p.id_patient AND ap.actif = 1
            LEFT JOIN assurance a ON a.id_assurance = ap.id_assurance
            GROUP BY p.id_patient
            ORDER BY p.nom, p.prenom
            """;
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Patient p = map(rs);
                p.setAssurances(rs.getString("assurances"));
                list.add(p);
            }
        }
        return list;
    }

    public Optional<Patient> findById(int id) throws SQLException {
        String sql = "SELECT * FROM patient WHERE id_patient = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public Optional<Patient> findByNumeroDossier(String numero) throws SQLException {
        String sql = "SELECT * FROM patient WHERE numero_dossier = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public int insert(Patient p) throws SQLException {
        String sql = """
            INSERT INTO patient (numero_dossier, nom, prenom, date_naissance, lieu_naissance,
              sexe, cni, telephone, email, profession, groupe_sanguin, antecedents, adresse, photo)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNumeroDossier());
            ps.setString(2, p.getNom());
            ps.setString(3, p.getPrenom());
            ps.setDate(4, p.getDateNaissance() != null ? Date.valueOf(p.getDateNaissance()) : null);
            ps.setString(5, p.getLieuNaissance());
            ps.setString(6, p.getSexe());
            ps.setString(7, p.getCni());
            ps.setString(8, p.getTelephone());
            ps.setString(9, p.getEmail());
            ps.setString(10, p.getProfession());
            ps.setString(11, p.getGroupeSanguin());
            ps.setString(12, p.getAntecedents());
            ps.setString(13, p.getAdresse());
            ps.setString(14, p.getPhoto());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insertion patient sans clé générée");
    }

    public void update(Patient p) throws SQLException {
        String sql = """
            UPDATE patient SET nom=?, prenom=?, date_naissance=?, lieu_naissance=?, sexe=?,
              cni=?, telephone=?, email=?, profession=?, groupe_sanguin=?, antecedents=?, adresse=?
            WHERE id_patient=?
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setDate(3, p.getDateNaissance() != null ? Date.valueOf(p.getDateNaissance()) : null);
            ps.setString(4, p.getLieuNaissance());
            ps.setString(5, p.getSexe());
            ps.setString(6, p.getCni());
            ps.setString(7, p.getTelephone());
            ps.setString(8, p.getEmail());
            ps.setString(9, p.getProfession());
            ps.setString(10, p.getGroupeSanguin());
            ps.setString(11, p.getAntecedents());
            ps.setString(12, p.getAdresse());
            ps.setInt(13, p.getId());
            ps.executeUpdate();
        }
    }

    public long count() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM patient")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public String genererNumeroDossier() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_patient), 0) + 1 FROM patient";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return String.format("DOS-2026-%03d", rs.getLong(1));
        }
    }

    private Patient map(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id_patient"));
        p.setNumeroDossier(rs.getString("numero_dossier"));
        p.setNom(rs.getString("nom"));
        p.setPrenom(rs.getString("prenom"));
        Date d = rs.getDate("date_naissance");
        if (d != null) p.setDateNaissance(d.toLocalDate());
        p.setLieuNaissance(rs.getString("lieu_naissance"));
        p.setSexe(rs.getString("sexe"));
        p.setCni(rs.getString("cni"));
        p.setTelephone(rs.getString("telephone"));
        p.setEmail(rs.getString("email"));
        p.setProfession(rs.getString("profession"));
        p.setGroupeSanguin(rs.getString("groupe_sanguin"));
        p.setAntecedents(rs.getString("antecedents"));
        p.setAdresse(rs.getString("adresse"));
        p.setPhoto(rs.getString("photo"));
        return p;
    }
}
