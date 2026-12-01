
package com.centrecommerce.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.centrecommerce.dao.CategorieDAO;
import com.centrecommerce.dao.ProduitDAO;
import com.centrecommerce.model.Categorie;
import com.centrecommerce.model.Produit;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class ProductsPage extends JFrame {

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(30, 41, 59);

    private JTable productsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private final ProduitDAO produitDAO = new ProduitDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();

    public ProductsPage() {
        setTitle("Gestion Commerciale | Produits");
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

        JLabel title = new JLabel("Gestion des produits");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Consultez et gérez les produits de votre stock"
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
        searchField.setToolTipText("Rechercher un produit...");

        JButton addButton = new JButton("+ Ajouter un produit");
        styleActionButton(addButton, BLUE);

        topActions.add(searchField, BorderLayout.WEST);
        topActions.add(addButton, BorderLayout.EAST);

        // TABLEAU
        String[] columns = {
            "ID", "Nom du produit", "Catégorie",
            "Prix (MAD)", "Quantité", "Stock"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        loadProducts();

        productsTable = new JTable(tableModel);
        productsTable.setRowHeight(45);
        productsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        productsTable.setSelectionBackground(new Color(219, 234, 254));
        productsTable.setSelectionForeground(TEXT);
        productsTable.setGridColor(new Color(235, 238, 243));
        productsTable.setShowVerticalLines(false);

        productsTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );
        productsTable.getTableHeader().setBackground(
            new Color(241, 245, 249)
        );
        productsTable.getTableHeader().setForeground(TEXT);
        productsTable.getTableHeader().setPreferredSize(
            new Dimension(0, 45)
        );

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(tableModel);

        productsTable.setRowSorter(sorter);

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

        JScrollPane scrollPane = new JScrollPane(productsTable);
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

        // AJOUTER UN PRODUIT
        addButton.addActionListener(e -> addProduct());

        // MODIFIER UN PRODUIT
        editButton.addActionListener(e -> editProduct());

        // SUPPRIMER UN PRODUIT
        deleteButton.addActionListener(e -> deleteProduct());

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

        if (text.equals("Produits")) {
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

    // CHARGER LES PRODUITS DEPUIS LA BASE
    private void loadProducts() {
        try {
            tableModel.setRowCount(0);
            for (Produit p : produitDAO.listerTous()) {
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getDesignation(),
                    p.getCategorie().getDesignation(),
                    p.getPrixUnitaire(),
                    p.getQuantiteStock(),
                    p.getQuantiteStock() > 0 ? "Disponible" : "Épuisé"
                });
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // FORMULAIRE AJOUT / MODIFICATION (retourne null si annulé ou invalide)
    private Produit showProductForm(String title, Produit existing)
        throws SQLException {

        List<Categorie> categories = categorieDAO.listerToutes();

        if (categories.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Aucune catégorie n'existe. Créez d'abord une catégorie.",
                "Catégorie requise",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        JTextField nameField = new JTextField(
            existing != null ? existing.getDesignation() : ""
        );

        JComboBox<Categorie> categoryCombo =
            new JComboBox<>(categories.toArray(new Categorie[0]));

        if (existing != null) {
            for (Categorie c : categories) {
                if (c.getId() == existing.getCategorie().getId()) {
                    categoryCombo.setSelectedItem(c);
                }
            }
        }

        JTextField priceField = new JTextField(
            existing != null ? String.valueOf(existing.getPrixUnitaire()) : ""
        );

        JTextField quantityField = new JTextField(
            existing != null ? String.valueOf(existing.getQuantiteStock()) : ""
        );

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        form.add(new JLabel("Nom du produit :"));
        form.add(nameField);

        form.add(new JLabel("Catégorie :"));
        form.add(categoryCombo);

        form.add(new JLabel("Prix (MAD) :"));
        form.add(priceField);

        form.add(new JLabel("Quantité :"));
        form.add(quantityField);

        int result = JOptionPane.showConfirmDialog(
            this, form, title, JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        try {
            String name = nameField.getText().trim();
            double price = Double.parseDouble(
                priceField.getText().trim().replace(',', '.')
            );
            int quantity = Integer.parseInt(quantityField.getText().trim());

            if (name.isEmpty() || price < 0 || quantity < 0) {
                throw new IllegalArgumentException();
            }

            Produit p = existing != null ? existing : new Produit();
            p.setDesignation(name);
            p.setCategorie((Categorie) categoryCombo.getSelectedItem());
            p.setPrixUnitaire(price);
            p.setQuantiteStock(quantity);
            return p;

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Veuillez saisir des informations valides.",
                "Erreur",
                JOptionPane.ERROR_MESSAGE
            );
            return null;
        }
    }

    // AJOUTER
    private void addProduct() {
        try {
            Produit p = showProductForm("Ajouter un produit", null);
            if (p != null) {
                produitDAO.ajouter(p);
                loadProducts();
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // MODIFIER
    private void editProduct() {

        int selectedRow = productsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Veuillez sélectionner un produit."
            );
            return;
        }

        int row = productsTable.convertRowIndexToModel(selectedRow);
        int id = (Integer) tableModel.getValueAt(row, 0);

        try {
            Produit existing = produitDAO.trouverParId(id).orElse(null);
            if (existing == null) {
                loadProducts();
                return;
            }

            Produit p = showProductForm("Modifier un produit", existing);
            if (p != null) {
                produitDAO.modifier(p);
                loadProducts();
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // SUPPRIMER
    private void deleteProduct() {

        int selectedRow = productsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Veuillez sélectionner un produit."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment supprimer ce produit ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int row = productsTable.convertRowIndexToModel(selectedRow);
            int id = (Integer) tableModel.getValueAt(row, 0);

            try {
                produitDAO.supprimer(id);
                loadProducts();
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Suppression impossible : ce produit figure déjà dans des ventes.",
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
            new ProductsPage().setVisible(true)
        );
    }
}

