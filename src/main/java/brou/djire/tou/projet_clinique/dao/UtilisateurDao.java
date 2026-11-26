package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Role;
import brou.djire.tou.projet_clinique.model.Utilisateur;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDao {

    public Optional<Utilisateur> findByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE login = ? AND actif = TRUE";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Utilisateur> findAll() throws SQLException {
        List<Utilisateur> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM utilisateur ORDER BY nom")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public boolean existsByLogin(String login) throws SQLException {
        return findByLogin(login).isPresent();
    }

    public void insert(Utilisateur u) throws SQLException {
        insertAndReturnId(u);
    }

    public int insertAndReturnId(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO utilisateur (login, mot_de_passe, nom, prenom, role, id_patient) VALUES (?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotDePasse());
            ps.setString(3, u.getNom());
            ps.setString(4, u.getPrenom());
            ps.setString(5, u.getRole().name());
            if (u.getIdPatient() != null) {
                ps.setInt(6, u.getIdPatient());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Insertion utilisateur sans clé générée");
    }

    private Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id_utilisateur"));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setRole(Role.valueOf(rs.getString("role")));
        int idPat = rs.getInt("id_patient");
        if (!rs.wasNull()) {
            u.setIdPatient(idPat);
        }
        u.setActif(rs.getBoolean("actif"));
        return u;
    }
}
