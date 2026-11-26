package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Medecin;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedecinDao {

    public Optional<Medecin> findByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM medecin WHERE login = ? AND actif = 1";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public Optional<Medecin> findById(int id) throws SQLException {
        String sql = "SELECT * FROM medecin WHERE id_medecin = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public List<Medecin> findAll() throws SQLException {
        List<Medecin> list = new ArrayList<>();
        String sql = "SELECT * FROM medecin WHERE actif = 1 ORDER BY nom, prenom";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public boolean existsByLogin(String login) throws SQLException {
        String sql = "SELECT 1 FROM medecin WHERE login = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(Medecin m) throws SQLException {
        String sql = """
            INSERT INTO medecin (nom, prenom, login, mot_de_passe, contact, email, grade, specialite, cni, disponible, actif)
            VALUES (?,?,?,?,?,?,?,?,?,1,1)
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getPrenom());
            ps.setString(3, m.getLogin());
            ps.setString(4, m.getMotDePasse());
            ps.setString(5, m.getContact());
            ps.setString(6, m.getEmail());
            ps.setString(7, m.getGrade());
            ps.setString(8, m.getSpecialite());
            ps.setString(9, m.getCni());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insertion médecin sans clé générée");
    }

    public long countDisponibles() throws SQLException {
        String sql = "SELECT COUNT(*) FROM medecin WHERE disponible = 1 AND actif = 1";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private Medecin map(ResultSet rs) throws SQLException {
        Medecin m = new Medecin();
        m.setId(rs.getInt("id_medecin"));
        m.setNom(rs.getString("nom"));
        m.setPrenom(rs.getString("prenom"));
        m.setLogin(rs.getString("login"));
        m.setMotDePasse(rs.getString("mot_de_passe"));
        m.setContact(rs.getString("contact"));
        m.setEmail(rs.getString("email"));
        m.setGrade(rs.getString("grade"));
        m.setSpecialite(rs.getString("specialite"));
        m.setCni(rs.getString("cni"));
        m.setDisponible(rs.getBoolean("disponible"));
        m.setActif(rs.getBoolean("actif"));
        return m;
    }
}
