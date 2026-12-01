
package com.centrecommerce.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.centrecommerce.dao.CategorieDAO;
import com.centrecommerce.model.Categorie;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class CategoriesPage extends JFrame {

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(30, 41, 59);

    private JTable categoriesTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private final CategorieDAO categorieDAO = new CategorieDAO();

    public CategoriesPage() {
        setTitle("Gestion Commerciale | Catégories");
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

        JLabel title = new JLabel("Gestion des catégories");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Consultez et gérez les catégories de vos produits"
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
        searchField.setToolTipText("Rechercher une catégorie...");

        JButton addButton = new JButton("+ Ajouter une catégorie");
        styleActionButton(addButton, BLUE);

        topActions.add(searchField, BorderLayout.WEST);
        topActions.add(addButton, BorderLayout.EAST);

        // TABLEAU
        String[] columns = {
            "ID", "Nom de la catégorie", "Description"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        loadCategories();

        categoriesTable = new JTable(tableModel);
        categoriesTable.setRowHeight(45);
        categoriesTable.setFont(new Font("Arial", Font.PLAIN, 13));
        categoriesTable.setSelectionBackground(new Color(219, 234, 254));
        categoriesTable.setSelectionForeground(TEXT);
        categoriesTable.setGridColor(new Color(235, 238, 243));
        categoriesTable.setShowVerticalLines(false);

        categoriesTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );
        categoriesTable.getTableHeader().setBackground(
            new Color(241, 245, 249)
        );
        categoriesTable.getTableHeader().setForeground(TEXT);
        categoriesTable.getTableHeader().setPreferredSize(
            new Dimension(0, 45)
        );

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(tableModel);

        categoriesTable.setRowSorter(sorter);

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

        JScrollPane scrollPane = new JScrollPane(categoriesTable);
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
        addButton.addActionListener(e -> addCategory());
        editButton.addActionListener(e -> editCategory());
        deleteButton.addActionListener(e -> deleteCategory());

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

        if (text.equals("Catégories")) {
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
                    break;

                case "Clients":
                    new ClientsPage().setVisible(true);
                    dispose();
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

    // CHARGER LES CATÉGORIES DEPUIS LA BASE
    private void loadCategories() {
        try {
            tableModel.setRowCount(0);
            for (Categorie c : categorieDAO.listerToutes()) {
                tableModel.addRow(new Object[]{
                    c.getId(), c.getDesignation(), c.getDescription()
                });
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // AJOUTER UNE CATÉGORIE
    private void addCategory() {

        JTextField nameField = new JTextField();
        JTextField descriptionField = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));

        form.add(new JLabel("Nom de la catégorie :"));
        form.add(nameField);

        form.add(new JLabel("Description :"));
        form.add(descriptionField);

        int result = JOptionPane.showConfirmDialog(
            this, form, "Ajouter une catégorie",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Le nom de la catégorie est obligatoire."
                );
                return;
            }

            try {
                categorieDAO.ajouter(new Categorie(name, description));
                loadCategories();
            } catch (SQLException ex) {
                showError(ex);
            }
        }
    }

    // MODIFIER UNE CATÉGORIE
    private void editCategory() {

        int selectedRow = categoriesTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Veuillez sélectionner une catégorie."
            );
            return;
        }

        int row = categoriesTable.convertRowIndexToModel(selectedRow);
        int id = (Integer) tableModel.getValueAt(row, 0);

        Object oldDescription = tableModel.getValueAt(row, 2);

        JTextField nameField = new JTextField(
            tableModel.getValueAt(row, 1).toString()
        );

        JTextField descriptionField = new JTextField(
            oldDescription == null ? "" : oldDescription.toString()
        );

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));

        form.add(new JLabel("Nom de la catégorie :"));
        form.add(nameField);

        form.add(new JLabel("Description :"));
        form.add(descriptionField);

        int result = JOptionPane.showConfirmDialog(
            this, form, "Modifier une catégorie",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Le nom de la catégorie est obligatoire."
                );
                return;
            }

            try {
                categorieDAO.modifier(new Categorie(id, name, description));
                loadCategories();
            } catch (SQLException ex) {
                showError(ex);
            }
        }
    }

    // SUPPRIMER UNE CATÉGORIE
    private void deleteCategory() {

        int selectedRow = categoriesTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Veuillez sélectionner une catégorie."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment supprimer cette catégorie ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int row = categoriesTable.convertRowIndexToModel(selectedRow);
            int id = (Integer) tableModel.getValueAt(row, 0);

            try {
                categorieDAO.supprimer(id);
                loadCategories();
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Suppression impossible : des produits utilisent encore cette catégorie.",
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
        button.setPreferredSize(new Dimension(165, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new CategoriesPage().setVisible(true)
        );
    }
}
