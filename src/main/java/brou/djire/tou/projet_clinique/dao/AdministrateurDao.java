package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Administrateur;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.Optional;

public class AdministrateurDao {

    public Optional<Administrateur> findByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM administrateur WHERE login = ? AND actif = 1";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public boolean existsByLogin(String login) throws SQLException {
        String sql = "SELECT 1 FROM administrateur WHERE login = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Administrateur map(ResultSet rs) throws SQLException {
        Administrateur a = new Administrateur();
        a.setId(rs.getInt("id_admin"));
        a.setNom(rs.getString("nom"));
        a.setPrenom(rs.getString("prenom"));
        a.setLogin(rs.getString("login"));
        a.setMotDePasse(rs.getString("mot_de_passe"));
        a.setEmail(rs.getString("email"));
        a.setActif(rs.getBoolean("actif"));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) a.setDateCreation(ts.toLocalDateTime());
        return a;
    }
}
