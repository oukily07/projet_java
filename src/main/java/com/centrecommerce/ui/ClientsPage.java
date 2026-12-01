
package com.centrecommerce.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.centrecommerce.dao.ClientDAO;
import com.centrecommerce.model.Client;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class ClientsPage extends JFrame {

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(30, 41, 59);

    private JTable clientsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private final ClientDAO clientDAO = new ClientDAO();

    public ClientsPage() {
        setTitle("Gestion Commerciale | Clients");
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

        JLabel title = new JLabel("Gestion des clients");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Consultez et gérez les informations de vos clients"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        header.add(title);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        // PANNEAU DES ACTIONS
        JPanel actionsPanel = new JPanel(new BorderLayout(10, 15));
        actionsPanel.setBackground(Color.WHITE);
        actionsPanel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel topActions = new JPanel(new BorderLayout(10, 0));
        topActions.setBackground(Color.WHITE);

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(250, 40));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 226, 235)),
            new EmptyBorder(8, 12, 8, 12)
        ));
        searchField.setToolTipText("Rechercher un client...");

        JButton addButton = new JButton("+ Ajouter un client");
        styleActionButton(addButton, BLUE);

        topActions.add(searchField, BorderLayout.WEST);
        topActions.add(addButton, BorderLayout.EAST);

        // TABLEAU DES CLIENTS
        String[] columns = {
            "ID", "Nom complet", "Téléphone", "Email"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        loadClients();

        clientsTable = new JTable(tableModel);
        clientsTable.setRowHeight(45);
        clientsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        clientsTable.setSelectionBackground(new Color(219, 234, 254));
        clientsTable.setSelectionForeground(TEXT);
        clientsTable.setGridColor(new Color(235, 238, 243));
        clientsTable.setShowVerticalLines(false);

        clientsTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );
        clientsTable.getTableHeader().setBackground(
            new Color(241, 245, 249)
        );
        clientsTable.getTableHeader().setForeground(TEXT);
        clientsTable.getTableHeader().setPreferredSize(
            new Dimension(0, 45)
        );

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(tableModel);

        clientsTable.setRowSorter(sorter);

        // RECHERCHE
        searchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

                public void insertUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filter();
                }

                public void removeUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filter();
                }

                public void changedUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filter();
                }

                private void filter() {
                    String text = searchField.getText().trim();

                    if (text.isEmpty()) {
                        sorter.setRowFilter(null);
                    } else {
                        sorter.setRowFilter(
                            RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(text)
                            )
                        );
                    }
                }
            }
        );

        JScrollPane scrollPane = new JScrollPane(clientsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // BOUTONS DU BAS
        JPanel bottomActions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        bottomActions.setBackground(Color.WHITE);

        JButton editButton = new JButton("Modifier");
        JButton deleteButton = new JButton("Supprimer");

        styleActionButton(editButton, new Color(16, 145, 120));
        styleActionButton(deleteButton, new Color(220, 38, 38));

        bottomActions.add(editButton);
        bottomActions.add(deleteButton);

        actionsPanel.add(topActions, BorderLayout.NORTH);
        actionsPanel.add(scrollPane, BorderLayout.CENTER);
        actionsPanel.add(bottomActions, BorderLayout.SOUTH);

        // ACTIONS
        addButton.addActionListener(e -> addClient());
        editButton.addActionListener(e -> editClient());
        deleteButton.addActionListener(e -> deleteClient());

        content.add(header, BorderLayout.NORTH);
        content.add(actionsPanel, BorderLayout.CENTER);

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    // NAVIGATION ENTRE LES INTERFACES
    private void addMenuButton(JPanel sidebar, String text) {

        JButton button = new JButton(text);
        styleMenuButton(button);

        if (text.equals("Clients")) {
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
                    break;

                case "Ventes":
                    new SalesPage().setVisible(true);
                    dispose();
                    break;

                case "Utilisateurs":
                    new UsersPage().setVisible(true);
                    dispose();
                    break;

                case "Bilan mensuel":
                    new MonthlyReportPage().setVisible(true);
                    dispose();
                    break;
            }
        });
    }


    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            "Erreur base de données :\n" + ex.getMessage(),
            "Erreur",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // CHARGER LES CLIENTS DEPUIS LA BASE
    private void loadClients() {
        try {
            tableModel.setRowCount(0);
            for (Client c : clientDAO.listerTous()) {
                tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getNom(),
                    c.getTelephone() == null ? "" : c.getTelephone(),
                    c.getEmail() == null ? "" : c.getEmail()
                });
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // FORMULAIRE AJOUT / MODIFICATION (retourne null si annulé ou invalide)
    private Client showClientForm(String title, Client existing) {

        JTextField nameField = new JTextField(
            existing != null ? existing.getNom() : ""
        );
        JTextField phoneField = new JTextField(
            existing != null && existing.getTelephone() != null
                ? existing.getTelephone() : ""
        );
        JTextField emailField = new JTextField(
            existing != null && existing.getEmail() != null
                ? existing.getEmail() : ""
        );

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));

        form.add(new JLabel("Nom complet :"));
        form.add(nameField);

        form.add(new JLabel("Téléphone :"));
        form.add(phoneField);

        form.add(new JLabel("Email :"));
        form.add(emailField);

        int result = JOptionPane.showConfirmDialog(
            this, form, title, JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Le nom du client est obligatoire."
            );
            return null;
        }

        if (!email.isEmpty() && !email.contains("@")) {
            JOptionPane.showMessageDialog(
                this, "L'adresse email n'est pas valide."
            );
            return null;
        }

        Client c = existing != null ? existing : new Client();
        c.setNom(name);
        c.setTelephone(phone);
        c.setEmail(email);
        return c;
    }

    // AJOUTER UN CLIENT
    private void addClient() {
        Client c = showClientForm("Ajouter un client", null);
        if (c == null) {
            return;
        }
        try {
            clientDAO.ajouter(c);
            loadClients();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(
                this, "Cet email est déjà utilisé par un autre client.",
                "Erreur", JOptionPane.ERROR_MESSAGE
            );
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // MODIFIER UN CLIENT
    private void editClient() {

        int selectedRow = clientsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Veuillez sélectionner un client."
            );
            return;
        }

        int row = clientsTable.convertRowIndexToModel(selectedRow);
        int id = (Integer) tableModel.getValueAt(row, 0);

        try {
            Client existing = clientDAO.trouverParId(id).orElse(null);
            if (existing == null) {
                loadClients();
                return;
            }

            Client c = showClientForm("Modifier un client", existing);
            if (c != null) {
                clientDAO.modifier(c);
                loadClients();
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(
                this, "Cet email est déjà utilisé par un autre client.",
                "Erreur", JOptionPane.ERROR_MESSAGE
            );
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // SUPPRIMER UN CLIENT
    private void deleteClient() {

        int selectedRow = clientsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Veuillez sélectionner un client."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment supprimer ce client ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int row = clientsTable.convertRowIndexToModel(selectedRow);
            int id = (Integer) tableModel.getValueAt(row, 0);

            try {
                clientDAO.supprimer(id);
                loadClients();
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Suppression impossible : ce client a déjà des ventes enregistrées.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            } catch (SQLException ex) {
                showError(ex);
            }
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
        button.setPreferredSize(new Dimension(145, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new ClientsPage().setVisible(true)
        );
    }
}
