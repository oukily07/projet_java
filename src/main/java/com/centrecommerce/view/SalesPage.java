
package gestioncommerciale.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class SalesPage extends JFrame {

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(30, 41, 59);

    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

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
            "ID Vente", "Client", "Produit",
            "Quantité", "Total (MAD)", "Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // DONNÉES TEMPORAIRES
        tableModel.addRow(new Object[]{
            "V001", "Ahmed Benali", "Ordinateur portable",
            "1", "6500.00", "30/11/2026"
        });

        tableModel.addRow(new Object[]{
            "V002", "Sara Amrani", "Souris sans fil",
            "2", "300.00", "29/11/2026"
        });

        tableModel.addRow(new Object[]{
            "V003", "Youssef Alaoui", "Clavier mécanique",
            "1", "450.00", "28/11/2026"
        });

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
        JButton deleteButton = new JButton("Supprimer");

        styleActionButton(detailsButton, new Color(37, 99, 235));
        styleActionButton(deleteButton, new Color(220, 38, 38));

        bottomActions.add(detailsButton);
        bottomActions.add(deleteButton);

        actionsPanel.add(topActions, BorderLayout.NORTH);
        actionsPanel.add(scrollPane, BorderLayout.CENTER);
        actionsPanel.add(bottomActions, BorderLayout.SOUTH);

        // ACTIONS
        addButton.addActionListener(e -> openSaleDialog());
        detailsButton.addActionListener(e -> showSaleDetails());
        deleteButton.addActionListener(e -> deleteSale());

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

                case "Bilan mensuel":
                    new MonthlyReportPage().setVisible(true);
                    dispose();
                    break;
            }
        });
    }

    // NOUVELLE VENTE
    private void openSaleDialog() {

        String[] clients = {
            "Ahmed Benali",
            "Sara Amrani",
            "Youssef Alaoui"
        };

        String[] products = {
            "Ordinateur portable - 6500 MAD",
            "Souris sans fil - 150 MAD",
            "Clavier mécanique - 450 MAD"
        };

        double[] prices = {6500, 150, 450};

        JComboBox<String> clientCombo = new JComboBox<>(clients);
        JComboBox<String> productCombo = new JComboBox<>(products);

        JSpinner quantitySpinner = new JSpinner(
            new SpinnerNumberModel(1, 1, 1000, 1)
        );

        JLabel totalLabel = new JLabel("6500.00 MAD");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(BLUE);

        Runnable updateTotal = () -> {
            int index = productCombo.getSelectedIndex();
            int quantity = (Integer) quantitySpinner.getValue();

            double total = prices[index] * quantity;

            totalLabel.setText(String.format("%.2f MAD", total));
        };

        productCombo.addActionListener(e -> updateTotal.run());
        quantitySpinner.addChangeListener(e -> updateTotal.run());

        JPanel form = new JPanel(new GridLayout(4, 2, 12, 15));

        form.add(new JLabel("Client :"));
        form.add(clientCombo);

        form.add(new JLabel("Produit :"));
        form.add(productCombo);

        form.add(new JLabel("Quantité :"));
        form.add(quantitySpinner);

        form.add(new JLabel("Montant total :"));
        form.add(totalLabel);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Créer une nouvelle vente",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            int clientIndex = clientCombo.getSelectedIndex();
            int productIndex = productCombo.getSelectedIndex();

            String client = clients[clientIndex];
            String product = products[productIndex].split(" - ")[0];

            int quantity = (Integer) quantitySpinner.getValue();
            double total = prices[productIndex] * quantity;

            String id = "V" + String.format(
                "%03d", tableModel.getRowCount() + 1
            );

            String date = java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
            );

            tableModel.addRow(new Object[]{
                id,
                client,
                product,
                quantity,
                String.format("%.2f", total),
                date
            });

            JOptionPane.showMessageDialog(
                this,
                "La vente a été ajoutée à la liste.",
                "Succès",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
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

        JOptionPane.showMessageDialog(
            this,
            "ID : " + tableModel.getValueAt(row, 0)
            + "\nClient : " + tableModel.getValueAt(row, 1)
            + "\nProduit : " + tableModel.getValueAt(row, 2)
            + "\nQuantité : " + tableModel.getValueAt(row, 3)
            + "\nTotal : " + tableModel.getValueAt(row, 4) + " MAD"
            + "\nDate : " + tableModel.getValueAt(row, 5),
            "Détails de la vente",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // SUPPRIMER UNE VENTE
    private void deleteSale() {

        int selectedRow = salesTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Veuillez sélectionner une vente."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment supprimer cette vente ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int row = salesTable.convertRowIndexToModel(selectedRow);
            tableModel.removeRow(row);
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
