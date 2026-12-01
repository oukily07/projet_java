package com.centrecommerce;

import com.centrecommerce.config.DatabaseConnection;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Point d'entrée de l'application : applique le thème FlatLaf, vérifie la connexion
 * MySQL, puis ouvre la fenêtre de connexion.
 */
public class Main {

    public static void main(String[] args) {
        // Thème moderne FlatLaf (doit être appliqué avant de créer toute fenêtre Swing)
        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection.getInstance();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Impossible de se connecter à MySQL :\n" + e.getMessage()
                        + "\n\nVérifiez que MySQL est démarré, que schema.sql a été exécuté\n"
                        + "et que l'utilisateur / mot de passe sont corrects (DatabaseConnection).",
                    "Erreur de connexion", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }

            ouvrirFenetreConnexion();
        });
    }

    /**
     * TODO (frontend) : remplacer le corps de cette méthode par
     *     new LoginFrame().setVisible(true);
     * LoginFrame doit appeler UtilisateurDAO.authentifier(login, motDePasse),
     * puis ouvrir la fenêtre principale si le résultat n'est pas vide.
     * La fenêtre ci-dessous n'est qu'un espace réservé.
     */
    private static void ouvrirFenetreConnexion() {
        JFrame frame = new JFrame("Gestion des ventes - Centre de commerce");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new JLabel("Connexion MySQL OK - écran de login à brancher ici",
            SwingConstants.CENTER), BorderLayout.CENTER);
        frame.setSize(480, 200);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
