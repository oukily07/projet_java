package com.centrecommerce.dao;

import com.centrecommerce.config.DatabaseConnection;
import com.centrecommerce.model.Utilisateur;
import com.centrecommerce.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDAO {

    /**
     * Vérifie le login et le mot de passe.
     * @return l'utilisateur (sans son mot de passe) si les identifiants sont corrects, sinon Optional.empty()
     */
    public Optional<Utilisateur> authentifier(String login, String motDePasse) throws SQLException {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            return Optional.empty();
        }
        String sql = "SELECT id, login FROM utilisateur WHERE login = ? AND password = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login.trim());
            ps.setString(2, PasswordUtil.hash(motDePasse));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Utilisateur(rs.getInt("id"), rs.getString("login"), null));
                }
            }
        }
        return Optional.empty();
    }

    /** Crée un compte : le mot de passe passé dans l'objet est en clair, il est haché avant l'INSERT. */
    public void ajouter(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO utilisateur (login, password) VALUES (?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getLogin().trim());
            ps.setString(2, PasswordUtil.hash(u.getPassword()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
            }
        }
    }

    public void modifierLogin(int id, String nouveauLogin) throws SQLException {
        String sql = "UPDATE utilisateur SET login = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nouveauLogin.trim());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void modifierMotDePasse(int id, String nouveauMotDePasse) throws SQLException {
        String sql = "UPDATE utilisateur SET password = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(nouveauMotDePasse));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM utilisateur WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public boolean loginExiste(String login) throws SQLException {
        String sql = "SELECT 1 FROM utilisateur WHERE login = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Liste des comptes (les mots de passe ne sont jamais renvoyés). */
    public List<Utilisateur> listerTous() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT id, login FROM utilisateur ORDER BY login";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Utilisateur(rs.getInt("id"), rs.getString("login"), null));
            }
        }
        return liste;
    }
}
