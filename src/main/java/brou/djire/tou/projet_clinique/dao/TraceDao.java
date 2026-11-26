package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.OperationTrace;
import brou.djire.tou.projet_clinique.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TraceDao {

    public void enregistrer(String acteur, String action, String details) throws SQLException {
        String sql = "INSERT INTO operation_trace (acteur, action, details) VALUES (?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, acteur);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        }
    }

    public List<OperationTrace> findAll() throws SQLException {
        List<OperationTrace> list = new ArrayList<>();
        String sql = "SELECT * FROM operation_trace ORDER BY date_operation DESC";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                OperationTrace o = new OperationTrace();
                o.setId(rs.getInt("id_trace"));
                o.setActeur(rs.getString("acteur"));
                o.setAction(rs.getString("action"));
                o.setDetails(rs.getString("details"));
                Timestamp ts = rs.getTimestamp("date_operation");
                if (ts != null) o.setDateOperation(ts.toLocalDateTime());
                list.add(o);
            }
        }
        return list;
    }
}
