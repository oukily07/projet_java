
package com.centrecommerce.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.centrecommerce.dao.UtilisateurDAO;
import com.centrecommerce.model.Utilisateur;
import java.sql.SQLException;
import java.util.Optional;

public class loginPage extends JFrame {

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color TEXT = new Color(30, 41, 59);
    private final Color LIGHT = new Color(248, 250, 252);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public loginPage() {
        setTitle("Gestion Commerciale | Connexion");
        setSize(1000, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        createInterface();
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // PANNEAU GAUCHE
        JPanel panelLeft = new JPanel();
        panelLeft.setBackground(NAVY);
        panelLeft.setLayout(new BoxLayout(panelLeft, BoxLayout.Y_AXIS));
        panelLeft.setBorder(new EmptyBorder(150, 50, 50, 40));

        JLabel logo = new JLabel("GESTION");
        logo.setFont(new Font("Arial", Font.BOLD, 38));
        logo.setForeground(Color.WHITE);

        JLabel logo2 = new JLabel("COMMERCIALE");
        logo2.setFont(new Font("Arial", Font.BOLD, 30));
        logo2.setForeground(new Color(147, 197, 253));

        JLabel description = new JLabel(
            "<html>Une solution simple et efficace<br>"
            + "pour gérer votre activité commerciale.</html>"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 17));
        description.setForeground(new Color(220, 230, 245));

        JLabel footer = new JLabel(
            "GESTION • ORGANISATION • PERFORMANCE"
        );
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setForeground(new Color(180, 195, 220));

        panelLeft.add(logo);
        panelLeft.add(logo2);
        panelLeft.add(Box.createVerticalStrut(30));
        panelLeft.add(description);
        panelLeft.add(Box.createVerticalGlue());
        panelLeft.add(footer);

        // PANNEAU DROIT
        JPanel panelRight = new JPanel();
        panelRight.setBackground(Color.WHITE);
        panelRight.setLayout(new BoxLayout(panelRight, BoxLayout.Y_AXIS));
        panelRight.setBorder(new EmptyBorder(90, 75, 70, 75));

        JLabel welcome = new JLabel("Bienvenue !");
        welcome.setFont(new Font("Arial", Font.BOLD, 32));
        welcome.setForeground(TEXT);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Connectez-vous à votre espace"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel usernameLabel = new JLabel("Nom d'utilisateur");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        styleField(usernameField);

        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        styleField(passwordField);

        // AFFICHER / MASQUER LE MOT DE PASSE
        JCheckBox showPassword = new JCheckBox(
            "Afficher le mot de passe"
        );
        showPassword.setBackground(Color.WHITE);
        showPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        char defaultEcho = passwordField.getEchoChar();

        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(defaultEcho);
            }
        });

        // BOUTON DE CONNEXION
        JButton loginButton = new JButton("Se connecter");
        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setBackground(BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginButton.addActionListener(e -> {
            String login = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (login.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Veuillez saisir votre nom d'utilisateur et votre mot de passe.",
                    "Champs manquants",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            try {
                Optional<Utilisateur> user =
                    utilisateurDAO.authentifier(login, password);

                if (user.isPresent()) {
                    dispose();
                    new Dashboard().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Nom d'utilisateur ou mot de passe incorrect.",
                        "Connexion refusée",
                        JOptionPane.ERROR_MESSAGE
                    );
                    passwordField.setText("");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Erreur base de données :\n" + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // La touche Entrée valide la connexion
        getRootPane().setDefaultButton(loginButton);

        // AJOUT DES COMPOSANTS
        panelRight.add(welcome);
        panelRight.add(Box.createVerticalStrut(10));
        panelRight.add(subtitle);
        panelRight.add(Box.createVerticalStrut(45));
        panelRight.add(usernameLabel);
        panelRight.add(Box.createVerticalStrut(10));
        panelRight.add(usernameField);
        panelRight.add(Box.createVerticalStrut(25));
        panelRight.add(passwordLabel);
        panelRight.add(Box.createVerticalStrut(10));
        panelRight.add(passwordField);
        panelRight.add(Box.createVerticalStrut(12));
        panelRight.add(showPassword);
        panelRight.add(Box.createVerticalStrut(30));
        panelRight.add(loginButton);
        panelRight.add(Box.createVerticalGlue());

        mainPanel.add(panelLeft);
        mainPanel.add(panelRight);

        setContentPane(mainPanel);
    }

    // STYLE DES CHAMPS
    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setBackground(LIGHT);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(220, 226, 235)
            ),
            new EmptyBorder(10, 12, 10, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // LANCEMENT DE L'INTERFACE
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new loginPage().setVisible(true);
        });
    }
}
