
package com.centrecommerce.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.centrecommerce.dao.ClientDAO;
import com.centrecommerce.dao.ProduitDAO;
import com.centrecommerce.model.Client;
import com.centrecommerce.model.LigneVente;
import com.centrecommerce.model.Produit;
import com.centrecommerce.model.Vente;
import com.centrecommerce.service.VenteService;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SalesPage extends JFrame {

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(30, 41, 59);

    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private final VenteService venteService = new VenteService();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ProduitDAO produitDAO = new ProduitDAO();

    public SalesPage() {
        setTitle("Gestion Commerciale | Ventes");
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

        JLabel title = new JLabel("Gestion des ventes");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Consultez et gérez les opérations de vente"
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
        searchField.setToolTipText("Rechercher une vente...");

        JButton addButton = new JButton("+ Nouvelle vente");
        styleActionButton(addButton, BLUE);

        topActions.add(searchField, BorderLayout.WEST);
        topActions.add(addButton, BorderLayout.EAST);

        // TABLEAU DES VENTES
        String[] columns = {
            "ID Vente", "Client", "Total (MAD)", "Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        loadSales();

        salesTable = new JTable(tableModel);
        salesTable.setRowHeight(45);
        salesTable.setFont(new Font("Arial", Font.PLAIN, 13));
        salesTable.setSelectionBackground(new Color(219, 234, 254));
        salesTable.setSelectionForeground(TEXT);
        salesTable.setGridColor(new Color(235, 238, 243));
        salesTable.setShowVerticalLines(false);

        salesTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );
        salesTable.getTableHeader().setBackground(
            new Color(241, 245, 249)
        );
        salesTable.getTableHeader().setForeground(TEXT);
        salesTable.getTableHeader().setPreferredSize(
            new Dimension(0, 45)
        );

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(tableModel);

        salesTable.setRowSorter(sorter);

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

        JScrollPane scrollPane = new JScrollPane(salesTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // BOUTONS DU BAS
        JPanel bottomActions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        bottomActions.setBackground(Color.WHITE);

        JButton detailsButton = new JButton("Consulter");
        styleActionButton(detailsButton, new Color(37, 99, 235));
        bottomActions.add(detailsButton);

        actionsPanel.add(topActions, BorderLayout.NORTH);
        actionsPanel.add(scrollPane, BorderLayout.CENTER);
        actionsPanel.add(bottomActions, BorderLayout.SOUTH);

        // ACTIONS
        addButton.addActionListener(e -> openSaleDialog());
        detailsButton.addActionListener(e -> showSaleDetails());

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

        if (text.equals("Ventes")) {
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

    // CHARGER L'HISTORIQUE DES VENTES DEPUIS LA BASE
    private void loadSales() {
        try {
            DateTimeFormatter fmt =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            tableModel.setRowCount(0);
            for (Vente v : venteService.listerHistoriqueVentes()) {
                tableModel.addRow(new Object[]{
                    v.getId(),
                    v.getClient().getNom(),
                    String.format("%.2f", v.getMontantTotal()),
                    v.getDateVente().format(fmt)
                });
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // NOUVELLE VENTE (panier : un ou plusieurs produits)
    private void openSaleDialog() {

        List<Client> clients;
        List<Produit> products;

        try {
            clients = clientDAO.listerTous();
            products = produitDAO.listerDisponibles();
        } catch (SQLException ex) {
            showError(ex);
            return;
        }

        if (clients.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Aucun client enregistré. Ajoutez d'abord un client."
            );
            return;
        }

        if (products.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Aucun produit disponible en stock."
            );
            return;
        }

        JDialog dialog = new JDialog(this, "Créer une nouvelle vente", true);
        dialog.setLayout(new BorderLayout(10, 10));
        ((JComponent) dialog.getContentPane())
            .setBorder(new EmptyBorder(15, 15, 15, 15));

        JComboBox<Client> clientCombo =
            new JComboBox<>(clients.toArray(new Client[0]));
        JComboBox<Produit> productCombo =
            new JComboBox<>(products.toArray(new Produit[0]));
        JSpinner quantitySpinner = new JSpinner(
            new SpinnerNumberModel(1, 1, 1000, 1)
        );

        JButton addLineButton = new JButton("Ajouter au panier");
        styleActionButton(addLineButton, BLUE);
        addLineButton.setPreferredSize(new Dimension(170, 36));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Client :"));
        form.add(clientCombo);
        form.add(new JLabel("Produit :"));
        form.add(productCombo);
        form.add(new JLabel("Quantité :"));

        JPanel quantityRow = new JPanel(new BorderLayout(10, 0));
        quantityRow.add(quantitySpinner, BorderLayout.CENTER);
        quantityRow.add(addLineButton, BorderLayout.EAST);
        form.add(quantityRow);

        // PANIER
        List<LigneVente> cart = new ArrayList<>();

        DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"Produit", "Quantité", "Prix unitaire", "Sous-total"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(32);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 13));

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setPreferredSize(new Dimension(520, 200));

        JLabel totalLabel = new JLabel("0.00 MAD");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(BLUE);

        Runnable refreshCart = () -> {
            cartModel.setRowCount(0);
            double total = 0;
            for (LigneVente l : cart) {
                total += l.getSousTotal();
                cartModel.addRow(new Object[]{
                    l.getProduit().getDesignation(),
                    l.getQuantite(),
                    String.format("%.2f", l.getPrixUnitaire()),
                    String.format("%.2f", l.getSousTotal())
                });
            }
            totalLabel.setText(String.format("%.2f MAD", total));
        };

        addLineButton.addActionListener(e -> {
            Produit p = (Produit) productCombo.getSelectedItem();
            int quantity = (Integer) quantitySpinner.getValue();

            LigneVente existing = null;
            for (LigneVente l : cart) {
                if (l.getProduit().getId() == p.getId()) {
                    existing = l;
                }
            }

            int alreadyInCart = existing == null ? 0 : existing.getQuantite();

            if (alreadyInCart + quantity > p.getQuantiteStock()) {
                JOptionPane.showMessageDialog(
                    dialog,
                    "Stock insuffisant pour « " + p.getDesignation()
                        + " » (disponible : " + p.getQuantiteStock() + ").",
                    "Stock insuffisant",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (existing != null) {
                existing.setQuantite(alreadyInCart + quantity);
            } else {
                cart.add(new LigneVente(p, quantity));
            }
            refreshCart.run();
        });

        JButton removeLineButton = new JButton("Retirer la ligne");
        styleActionButton(removeLineButton, new Color(220, 38, 38));
        removeLineButton.setPreferredSize(new Dimension(160, 36));
        removeLineButton.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(
                    dialog, "Sélectionnez une ligne du panier."
                );
                return;
            }
            cart.remove(row);
            refreshCart.run();
        });

        JButton validateButton = new JButton("Valider la vente");
        styleActionButton(validateButton, new Color(16, 145, 120));
        validateButton.setPreferredSize(new Dimension(170, 38));

        JButton cancelButton = new JButton("Annuler");
        styleActionButton(cancelButton, Color.GRAY);
        cancelButton.setPreferredSize(new Dimension(110, 38));
        cancelButton.addActionListener(e -> dialog.dispose());

        validateButton.addActionListener(e -> {
            try {
                Vente vente = venteService.validerVente(
                    (Client) clientCombo.getSelectedItem(), cart
                );
                dialog.dispose();
                loadSales();
                JOptionPane.showMessageDialog(
                    this,
                    "Vente n° " + vente.getId() + " enregistrée.\n"
                        + "Montant total : "
                        + String.format("%.2f MAD", vente.getMontantTotal())
                        + "\nLe stock a été mis à jour.",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (SQLException | RuntimeException ex) {
                JOptionPane.showMessageDialog(
                    dialog, ex.getMessage(),
                    "Vente refusée", JOptionPane.ERROR_MESSAGE
                );
            }
        });

        JPanel totalRow = new JPanel(new BorderLayout(10, 0));
        totalRow.add(removeLineButton, BorderLayout.WEST);

        JPanel totalBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        totalBox.add(new JLabel("Montant total :"));
        totalBox.add(totalLabel);
        totalRow.add(totalBox, BorderLayout.EAST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(cancelButton);
        buttons.add(validateButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.add(totalRow, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        dialog.add(form, BorderLayout.NORTH);
        dialog.add(cartScroll, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // CONSULTER UNE VENTE
    private void showSaleDetails() {

        int selectedRow = salesTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Veuillez sélectionner une vente."
            );
            return;
        }

        int row = salesTable.convertRowIndexToModel(selectedRow);
        int id = (Integer) tableModel.getValueAt(row, 0);

        try {
            List<LigneVente> lines = venteService.getLignesVente(id);

            StringBuilder sb = new StringBuilder();
            sb.append("Vente n° ").append(id)
              .append("\nClient : ").append(tableModel.getValueAt(row, 1))
              .append("\nDate : ").append(tableModel.getValueAt(row, 3))
              .append("\n\nProduits :\n");

            for (LigneVente l : lines) {
                sb.append(" • ").append(l.getProduit().getDesignation())
                  .append("  ×").append(l.getQuantite())
                  .append("  @ ").append(String.format("%.2f", l.getPrixUnitaire()))
                  .append("  =  ").append(String.format("%.2f", l.getSousTotal()))
                  .append(" MAD\n");
            }

            sb.append("\nTotal : ").append(tableModel.getValueAt(row, 2))
              .append(" MAD");

            JOptionPane.showMessageDialog(
                this, sb.toString(), "Détails de la vente",
                JOptionPane.INFORMATION_MESSAGE
            );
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
        button.setPreferredSize(new Dimension(145, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new SalesPage().setVisible(true)
        );
    }
}
