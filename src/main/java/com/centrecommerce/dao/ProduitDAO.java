package com.centrecommerce.dao;

import com.centrecommerce.config.DatabaseConnection;
import com.centrecommerce.model.Categorie;
import com.centrecommerce.model.Produit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDAO {

    private static final String SELECT_BASE = """
        SELECT p.id, p.designation, p.prix_unitaire, p.quantite_stock,
               c.id AS cat_id, c.designation AS cat_designation, c.description AS cat_description
        FROM produit p
        JOIN categorie c ON p.categorie_id = c.id
    """;

    public void ajouter(Produit p) throws SQLException {
        String sql = "INSERT INTO produit (designation, prix_unitaire, quantite_stock, categorie_id) VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getDesignation());
            ps.setDouble(2, p.getPrixUnitaire());
            ps.setInt(3, p.getQuantiteStock());
            ps.setInt(4, p.getCategorie().getId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }
    }

    public void modifier(Produit p) throws SQLException {
        String sql = "UPDATE produit SET designation = ?, prix_unitaire = ?, quantite_stock = ?, categorie_id = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getDesignation());
            ps.setDouble(2, p.getPrixUnitaire());
            ps.setInt(3, p.getQuantiteStock());
            ps.setInt(4, p.getCategorie().getId());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    /** Échoue (SQLException) si le produit apparaît déjà dans une vente (ON DELETE RESTRICT). */
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM produit WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Optional<Produit> trouverParId(int id) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Produit> listerTous() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " ORDER BY p.designation");
             ResultSet rs = ps.executeQuery()) {
            return mapAll(rs);
        }
    }

    /** Produits dont la désignation contient le mot-clé (insensible à la casse). */
    public List<Produit> rechercher(String motCle) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " WHERE p.designation LIKE ? ORDER BY p.designation")) {
            ps.setString(1, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        }
    }

    public List<Produit> listerParCategorie(int categorieId) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " WHERE c.id = ? ORDER BY p.designation")) {
            ps.setInt(1, categorieId);
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        }
    }

    /** Produits en stock (quantité > 0) : utile pour la liste déroulante de l'écran de vente. */
    public List<Produit> listerDisponibles() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " WHERE p.quantite_stock > 0 ORDER BY p.designation");
             ResultSet rs = ps.executeQuery()) {
            return mapAll(rs);
        }
    }

    private List<Produit> mapAll(ResultSet rs) throws SQLException {
        List<Produit> liste = new ArrayList<>();
        while (rs.next()) {
            liste.add(map(rs));
        }
        return liste;
    }

    private Produit map(ResultSet rs) throws SQLException {
        Categorie cat = new Categorie(
            rs.getInt("cat_id"),
            rs.getString("cat_designation"),
            rs.getString("cat_description")
        );
        return new Produit(
            rs.getInt("id"),
            rs.getString("designation"),
            rs.getDouble("prix_unitaire"),
            rs.getInt("quantite_stock"),
            cat
        );
    }
}
