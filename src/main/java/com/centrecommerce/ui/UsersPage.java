package com.centrecommerce.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.centrecommerce.dao.UtilisateurDAO;
import com.centrecommerce.model.Utilisateur;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Gestion des comptes utilisateurs : création, changement de login,
 * changement de mot de passe et suppression. Les mots de passe sont hachés
 * par UtilisateurDAO avant d'être enregistrés.
 */
public class UsersPage extends JFrame {

    private static final int MIN_PASSWORD_LENGTH = 4;

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(30, 41, 59);

    private JTable usersTable;
    private DefaultTableModel tableModel;
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public UsersPage() {
        setTitle("Gestion Commerciale | Utilisateurs");
        setSize(1150, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(950, 600));

        createInterface();
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 25, 20));

        JLabel logo = new JLabel("GESTION");
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);

        JLabel logo2 = new JLabel("COMMERCIALE");
        logo2.setFont(new Font("Arial", Font.BOLD, 17));
        logo2.setForeground(new Color(147, 197, 253));

        sidebar.add(logo);
        sidebar.add(logo2);
        sidebar.add(Box.createVerticalStrut(45));

        JLabel menuTitle = new JLabel("MENU PRINCIPAL");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 11));
        menuTitle.setForeground(new Color(170, 185, 215));
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(18));

        addMenuButton(sidebar, "Tableau de bord");
        addMenuButton(sidebar, "Produits");
        addMenuButton(sidebar, "Catégories");
        addMenuButton(sidebar, "Clients");
        addMenuButton(sidebar, "Ventes");
        addMenuButton(sidebar, "Bilan mensuel");
        addMenuButton(sidebar, "Utilisateurs");

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("Déconnexion");
        styleLogoutButton(logoutButton);

        logoutButton.addActionListener(e -> {
            dispose();
            new loginPage().setVisible(true);
        });

        sidebar.add(logoutButton);

        // CONTENU PRINCIPAL
        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(30, 30, 30, 30));

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(BACKGROUND);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Gestion des utilisateurs");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Créez et gérez les comptes qui peuvent se connecter à l'application"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        header.add(title);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        // PANNEAU PRINCIPAL
        JPanel actionsPanel = new JPanel(new BorderLayout(10, 15));
        actionsPanel.setBackground(Color.WHITE);
        actionsPanel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topActions.setBackground(Color.WHITE);

        JButton addButton = new JButton("+ Ajouter un utilisateur");
        styleActionButton(addButton, BLUE);
        addButton.setPreferredSize(new Dimension(200, 38));
        topActions.add(addButton);

        // TABLEAU DES UTILISATEURS
        String[] columns = {"ID", "Login"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        usersTable = new JTable(tableModel);
        usersTable.setRowHeight(45);
        usersTable.setFont(new Font("Arial", Font.PLAIN, 13));
        usersTable.setSelectionBackground(new Color(219, 234, 254));
        usersTable.setSelectionForeground(TEXT);
        usersTable.setGridColor(new Color(235, 238, 243));
        usersTable.setShowVerticalLines(false);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        usersTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        usersTable.getTableHeader().setBackground(new Color(241, 245, 249));
        usersTable.getTableHeader().setForeground(TEXT);
        usersTable.getTableHeader().setPreferredSize(new Dimension(0, 45));

        JScrollPane scrollPane = new JScrollPane(usersTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // BOUTONS DU BAS
        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomActions.setBackground(Color.WHITE);

        JButton editLoginButton = new JButton("Modifier le login");
        JButton passwordButton = new JButton("Mot de passe");
        JButton deleteButton = new JButton("Supprimer");

        styleActionButton(editLoginButton, new Color(16, 145, 120));
        styleActionButton(passwordButton, new Color(217, 119, 6));
        styleActionButton(deleteButton, new Color(220, 38, 38));

        bottomActions.add(editLoginButton);
        bottomActions.add(passwordButton);
        bottomActions.add(deleteButton);

        actionsPanel.add(topActions, BorderLayout.NORTH);
        actionsPanel.add(scrollPane, BorderLayout.CENTER);
        actionsPanel.add(bottomActions, BorderLayout.SOUTH);

        // ACTIONS
        addButton.addActionListener(e -> addUser());
        editLoginButton.addActionListener(e -> editLogin());
        passwordButton.addActionListener(e -> changePassword());
        deleteButton.addActionListener(e -> deleteUser());

        content.add(header, BorderLayout.NORTH);
        content.add(actionsPanel, BorderLayout.CENTER);

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        setContentPane(mainPanel);

        loadUsers();
    }

    // NAVIGATION ENTRE LES INTERFACES
    private void addMenuButton(JPanel sidebar, String text) {

        JButton button = new JButton(text);
        styleMenuButton(button);

        if (text.equals("Utilisateurs")) {
            button.setBackground(BLUE);
        }

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(10));

        button.addActionListener(e -> {

            switch (text) {

                case "Tableau de bord":
                    new Dashboard().setVisible(true);
                    dispose();
                    break;

                case "Produits":
                    new ProductsPage().setVisible(true);
                    dispose();
                    break;

                case "Catégories":
                    new CategoriesPage().setVisible(true);
                    dispose();
                    break;

                case "Clients":
                    new ClientsPage().setVisible(true);
                    dispose();
                    break;

                case "Ventes":
                    new SalesPage().setVisible(true);
                    dispose();
                    break;

                case "Bilan mensuel":
                    new MonthlyReportPage().setVisible(true);
                    dispose();
                    break;

                case "Utilisateurs":
                    break;
            }
        });
    }

    // CHARGER LES UTILISATEURS DEPUIS LA BASE
    private void loadUsers() {
        try {
            tableModel.setRowCount(0);
            for (Utilisateur u : utilisateurDAO.listerTous()) {
                tableModel.addRow(new Object[]{u.getId(), u.getLogin()});
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            "Erreur base de données :\n" + ex.getMessage(),
            "Erreur",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(
            this, message, "Information", JOptionPane.WARNING_MESSAGE
        );
    }

    // LIGNE SÉLECTIONNÉE (-1 si aucune, avec message)
    private int selectedRow() {
        int row = usersTable.getSelectedRow();
        if (row < 0) {
            showWarning("Veuillez sélectionner un utilisateur dans le tableau.");
        }
        return row;
    }

    private int idAt(int row) {
        return ((Number) tableModel.getValueAt(row, 0)).intValue();
    }

    private String loginAt(int row) {
        return String.valueOf(tableModel.getValueAt(row, 1));
    }

    // AJOUTER UN UTILISATEUR
    private void addUser() {

        JTextField loginField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Login :"));
        form.add(loginField);
        form.add(new JLabel("Mot de passe (" + MIN_PASSWORD_LENGTH + " caractères minimum) :"));
        form.add(passwordField);
        form.add(new JLabel("Confirmer le mot de passe :"));
        form.add(confirmField);

        int result = JOptionPane.showConfirmDialog(
            this, form, "Nouvel utilisateur",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (login.isEmpty()) {
            showWarning("Le login est obligatoire.");
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            showWarning("Le mot de passe doit contenir au moins "
                + MIN_PASSWORD_LENGTH + " caractères.");
            return;
        }
        if (!password.equals(confirm)) {
            showWarning("Les deux mots de passe ne correspondent pas.");
            return;
        }

        try {
            if (utilisateurDAO.loginExiste(login)) {
                showWarning("Ce login existe déjà.");
                return;
            }
            utilisateurDAO.ajouter(new Utilisateur(login, password));
            loadUsers();
            JOptionPane.showMessageDialog(
                this, "Utilisateur « " + login + " » créé.",
                "Succès", JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SQLIntegrityConstraintViolationException ex) {
            showWarning("Ce login existe déjà.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // MODIFIER LE LOGIN
    private void editLogin() {

        int row = selectedRow();
        if (row < 0) {
            return;
        }

        int id = idAt(row);
        String current = loginAt(row);

        String input = (String) JOptionPane.showInputDialog(
            this, "Nouveau login :", "Modifier le login",
            JOptionPane.PLAIN_MESSAGE, null, null, current
        );
        if (input == null) {
            return;
        }

        String newLogin = input.trim();
        if (newLogin.isEmpty()) {
            showWarning("Le login est obligatoire.");
            return;
        }
        if (newLogin.equals(current)) {
            return;
        }

        try {
            if (utilisateurDAO.loginExiste(newLogin)) {
                showWarning("Ce login existe déjà.");
                return;
            }
            utilisateurDAO.modifierLogin(id, newLogin);
            loadUsers();
        } catch (SQLIntegrityConstraintViolationException ex) {
            showWarning("Ce login existe déjà.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // CHANGER LE MOT DE PASSE
    private void changePassword() {

        int row = selectedRow();
        if (row < 0) {
            return;
        }

        int id = idAt(row);
        String login = loginAt(row);

        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Nouveau mot de passe pour « " + login + " » :"));
        form.add(passwordField);
        form.add(new JLabel("Confirmer le mot de passe :"));
        form.add(confirmField);

        int result = JOptionPane.showConfirmDialog(
            this, form, "Changer le mot de passe",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (password.length() < MIN_PASSWORD_LENGTH) {
            showWarning("Le mot de passe doit contenir au moins "
                + MIN_PASSWORD_LENGTH + " caractères.");
            return;
        }
        if (!password.equals(confirm)) {
            showWarning("Les deux mots de passe ne correspondent pas.");
            return;
        }

        try {
            utilisateurDAO.modifierMotDePasse(id, password);
            JOptionPane.showMessageDialog(
                this, "Mot de passe modifié.",
                "Succès", JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // SUPPRIMER UN UTILISATEUR
    private void deleteUser() {

        int row = selectedRow();
        if (row < 0) {
            return;
        }

        if (tableModel.getRowCount() <= 1) {
            showWarning("Impossible de supprimer le dernier compte : "
                + "plus personne ne pourrait se connecter.");
            return;
        }

        int id = idAt(row);
        String login = loginAt(row);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Supprimer l'utilisateur « " + login + " » ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            utilisateurDAO.supprimer(id);
            loadUsers();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // STYLE DU MENU
    private void styleMenuButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // STYLE DÉCONNEXION
    private void styleLogoutButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(190, 55, 65));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMaximumSize(new Dimension(200, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // STYLE DES BOUTONS D'ACTION
    private void styleActionButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(160, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new UsersPage().setVisible(true)
        );
    }
}