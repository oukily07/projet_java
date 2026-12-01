package com.centrecommerce.dao;

import com.centrecommerce.config.DatabaseConnection;
import com.centrecommerce.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDAO {

    public void ajouter(Client c) throws SQLException {
        String sql = "INSERT INTO client (nom, telephone, email) VALUES (?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNom());
            ps.setString(2, videEnNull(c.getTelephone()));
            ps.setString(3, videEnNull(c.getEmail()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
        }
    }

    public void modifier(Client c) throws SQLException {
        String sql = "UPDATE client SET nom = ?, telephone = ?, email = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, videEnNull(c.getTelephone()));
            ps.setString(3, videEnNull(c.getEmail()));
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        }
    }

    /** Échoue (SQLException) si le client a déjà des ventes (ON DELETE RESTRICT). */
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM client WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Optional<Client> trouverParId(int id) throws SQLException {
        String sql = "SELECT id, nom, telephone, email FROM client WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Client> listerTous() throws SQLException {
        String sql = "SELECT id, nom, telephone, email FROM client ORDER BY nom";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapAll(rs);
        }
    }

    /** Recherche par nom, téléphone ou email. */
    public List<Client> rechercher(String motCle) throws SQLException {
        String sql = """
            SELECT id, nom, telephone, email FROM client
            WHERE nom LIKE ? OR telephone LIKE ? OR email LIKE ?
            ORDER BY nom
        """;
        String pattern = "%" + motCle + "%";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        }
    }

    private List<Client> mapAll(ResultSet rs) throws SQLException {
        List<Client> liste = new ArrayList<>();
        while (rs.next()) {
            liste.add(map(rs));
        }
        return liste;
    }

    private Client map(ResultSet rs) throws SQLException {
        return new Client(rs.getInt("id"), rs.getString("nom"), rs.getString("telephone"), rs.getString("email"));
    }

    /** La colonne email est UNIQUE : une chaîne vide doit être stockée comme NULL (sinon 2 clients sans email = erreur). */
    private String videEnNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
