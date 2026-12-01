package com.centrecommerce;

import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import com.centrecommerce.config.DatabaseConnection;
import com.centrecommerce.ui.loginPage;
import com.formdev.flatlaf.FlatLightLaf;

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

    private static void ouvrirFenetreConnexion() {
        new loginPage().setVisible(true);
    }
}