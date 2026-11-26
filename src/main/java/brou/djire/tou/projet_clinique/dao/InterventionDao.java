package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Intervention;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InterventionDao {

    private static final String SELECT_BASE = """
        SELECT i.*, 
               CONCAT(p.prenom, ' ', p.nom) AS nom_patient, 
               CONCAT(u.prenom, ' ', u.nom) AS nom_medecin,
               s.nom AS nom_salle
        FROM intervention i
        JOIN patient p ON i.id_patient = p.id_patient
        JOIN salle s ON i.id_salle = s.id_salle
        LEFT JOIN medecin m ON i.id_medecin = m.id_medecin
        LEFT JOIN utilisateur u ON m.id_utilisateur = u.id_utilisateur
        """;

    public List<Intervention> findAll() throws SQLException {
        return query(SELECT_BASE + " ORDER BY i.date_intervention DESC");
    }

    public List<Intervention> findByCriteria(String searchType, String filterStatut) throws SQLException {
        StringBuilder sb = new StringBuilder(SELECT_BASE);
        List<Object> params = new ArrayList<>();
        boolean hasWhere = false;

        if (searchType != null && !searchType.isBlank()) {
            sb.append(" WHERE i.type_intervention LIKE ?");
            params.add("%" + searchType.trim() + "%");
            hasWhere = true;
        }

        if (filterStatut != null && !filterStatut.equals("Tous") && !filterStatut.isBlank()) {
            if (hasWhere) {
                sb.append(" AND i.statut = ?");
            } else {
                sb.append(" WHERE i.statut = ?");
            }
            params.add(filterStatut);
        }

        sb.append(" ORDER BY i.date_intervention DESC");

        List<Intervention> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public int insert(Intervention i) throws SQLException {
        String sql = """
            INSERT INTO intervention (id_patient, id_salle, id_medecin, date_intervention, type_intervention, description, statut)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, i.getIdPatient());
            ps.setInt(2, i.getIdSalle());
            if (i.getIdMedecin() != null) {
                ps.setInt(3, i.getIdMedecin());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setTimestamp(4, Timestamp.valueOf(i.getDateIntervention()));
            ps.setString(5, i.getTypeIntervention());
            ps.setString(6, i.getDescription());
            ps.setString(7, i.getStatut());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Impossible d'insérer l'intervention.");
    }

    public void updateStatut(int id, String statut) throws SQLException {
        String sql = "UPDATE intervention SET statut = ? WHERE id_intervention = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private List<Intervention> query(String sql) throws SQLException {
        List<Intervention> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    private Intervention map(ResultSet rs) throws SQLException {
        Intervention i = new Intervention();
        i.setId(rs.getInt("id_intervention"));
        i.setIdPatient(rs.getInt("id_patient"));
        i.setIdSalle(rs.getInt("id_salle"));
        int idMed = rs.getInt("id_medecin");
        if (!rs.wasNull()) {
            i.setIdMedecin(idMed);
        }
        Timestamp ts = rs.getTimestamp("date_intervention");
        if (ts != null) {
            i.setDateIntervention(ts.toLocalDateTime());
        }
        i.setTypeIntervention(rs.getString("type_intervention"));
        i.setDescription(rs.getString("description"));
        i.setStatut(rs.getString("statut"));
        i.setNomPatient(rs.getString("nom_patient"));
        i.setNomMedecin(rs.getString("nom_medecin"));
        if (i.getNomMedecin() == null) {
            i.setNomMedecin("Non assigné");
        }
        i.setNomSalle(rs.getString("nom_salle"));
        return i;
    }
}
