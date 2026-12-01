package com.centrecommerce.dao;

import com.centrecommerce.config.DatabaseConnection;
import com.centrecommerce.model.Categorie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategorieDAO {

    public void ajouter(Categorie c) throws SQLException {
        String sql = "INSERT INTO categorie (designation, description) VALUES (?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getDesignation());
            ps.setString(2, c.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
        }
    }

    public void modifier(Categorie c) throws SQLException {
        String sql = "UPDATE categorie SET designation = ?, description = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getDesignation());
            ps.setString(2, c.getDescription());
            ps.setInt(3, c.getId());
            ps.executeUpdate();
        }
    }

    /** Échoue (SQLException) si des produits utilisent encore cette catégorie (ON DELETE RESTRICT). */
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM categorie WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Optional<Categorie> trouverParId(int id) throws SQLException {
        String sql = "SELECT id, designation, description FROM categorie WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Categorie> listerToutes() throws SQLException {
        List<Categorie> liste = new ArrayList<>();
        String sql = "SELECT id, designation, description FROM categorie ORDER BY designation";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(map(rs));
            }
        }
        return liste;
    }

    private Categorie map(ResultSet rs) throws SQLException {
        return new Categorie(rs.getInt("id"), rs.getString("designation"), rs.getString("description"));
    }
}
