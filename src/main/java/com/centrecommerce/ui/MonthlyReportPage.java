package com.centrecommerce.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.centrecommerce.model.BilanMensuel;
import com.centrecommerce.service.VenteService;
import java.sql.SQLException;
import java.time.LocalDate;

public class MonthlyReportPage extends JFrame {

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(30, 41, 59);

    private JLabel revenueValue;
    private JLabel salesValue;
    private JLabel averageValue;
    private JLabel bestProductValue;

    private DefaultTableModel tableModel;
    private JComboBox<String> monthCombo;
    private final VenteService venteService = new VenteService();
    private JComboBox<Integer> yearCombo;

    public MonthlyReportPage() {

        setTitle("Gestion Commerciale | Bilan mensuel");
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
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Bilan mensuel");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Analysez les performances commerciales de votre activité"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        titles.add(title);
        titles.add(Box.createVerticalStrut(7));
        titles.add(subtitle);

        String[] months = {
            "Janvier", "Février", "Mars",
            "Avril", "Mai", "Juin",
            "Juillet", "Août", "Septembre",
            "Octobre", "Novembre", "Décembre"
        };

        monthCombo = new JComboBox<>(months);
        monthCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        monthCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        monthCombo.setPreferredSize(new Dimension(160, 38));

        int currentYear = LocalDate.now().getYear();
        Integer[] years = new Integer[5];
        for (int i = 0; i < years.length; i++) {
            years[i] = currentYear - i;
        }
        yearCombo = new JComboBox<>(years);
        yearCombo.setSelectedIndex(0);
        yearCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        yearCombo.setPreferredSize(new Dimension(90, 38));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filters.setOpaque(false);
        filters.add(monthCombo);
        filters.add(yearCombo);

        header.add(titles, BorderLayout.WEST);
        header.add(filters, BorderLayout.EAST);

        // CARTES STATISTIQUES
        JPanel statistics = new JPanel(new GridLayout(1, 4, 15, 15));
        statistics.setOpaque(false);

        revenueValue = new JLabel("0.00 MAD");
        salesValue = new JLabel("0");
        averageValue = new JLabel("0.00 MAD");
        bestProductValue = new JLabel("-");

        statistics.add(createCard(
            "Chiffre d'affaires", revenueValue, BLUE
        ));

        statistics.add(createCard(
            "Nombre de ventes", salesValue, new Color(16, 145, 120)
        ));

        statistics.add(createCard(
            "Panier moyen", averageValue, new Color(217, 119, 6)
        ));

        statistics.add(createCard(
            "Meilleur produit", bestProductValue, new Color(124, 58, 237)
        ));

        // TABLEAU RÉCAPITULATIF
        JPanel reportPanel = new JPanel(new BorderLayout(0, 15));
        reportPanel.setBackground(Color.WHITE);
        reportPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel tableTitle = new JLabel("Résumé des ventes par produit");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(TEXT);

        String[] columns = {
            "Produit", "Quantité vendue",
            "Prix unitaire (MAD)", "Total (MAD)"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Les données sont chargées par loadReport()

        JTable reportTable = new JTable(tableModel);
        reportTable.setRowHeight(45);
        reportTable.setFont(new Font("Arial", Font.PLAIN, 13));
        reportTable.setSelectionBackground(new Color(219, 234, 254));
        reportTable.setGridColor(new Color(235, 238, 243));
        reportTable.setShowVerticalLines(false);

        reportTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        reportTable.getTableHeader().setBackground(
            new Color(241, 245, 249)
        );

        reportTable.getTableHeader().setForeground(TEXT);
        reportTable.getTableHeader().setPreferredSize(
            new Dimension(0, 45)
        );

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        reportPanel.add(tableTitle, BorderLayout.NORTH);
        reportPanel.add(scrollPane, BorderLayout.CENTER);

        // ORGANISATION DU CONTENU
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);

        center.add(statistics, BorderLayout.NORTH);
        center.add(reportPanel, BorderLayout.CENTER);

        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // FILTRE DU MOIS
        monthCombo.addActionListener(e -> loadReport());
        yearCombo.addActionListener(e -> loadReport());

        loadReport();
    }

    // CHARGER LE BILAN DU MOIS SÉLECTIONNÉ DEPUIS LA BASE
    private void loadReport() {

        int month = monthCombo.getSelectedIndex() + 1;
        int year = (Integer) yearCombo.getSelectedItem();

        try {
            BilanMensuel bilan =
                venteService.getBilanMensuel(month, year);

            double average = bilan.nombreVentes() == 0
                ? 0 : bilan.chiffreAffaires() / bilan.nombreVentes();

            revenueValue.setText(
                String.format("%.2f MAD", bilan.chiffreAffaires())
            );
            salesValue.setText(String.valueOf(bilan.nombreVentes()));
            averageValue.setText(String.format("%.2f MAD", average));
            bestProductValue.setText(
                bilan.topProduits().isEmpty()
                    ? "-" : bilan.topProduits().get(0).designation()
            );

            tableModel.setRowCount(0);
            for (BilanMensuel.ProduitVendu pv : bilan.topProduits()) {
                double unitPrice = pv.quantiteVendue() == 0
                    ? 0 : pv.revenuGenere() / pv.quantiteVendue();

                tableModel.addRow(new Object[]{
                    pv.designation(),
                    pv.quantiteVendue(),
                    String.format("%.2f", unitPrice),
                    String.format("%.2f", pv.revenuGenere())
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Impossible de charger le bilan :\n" + ex.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CRÉATION DES CARTES
    private JPanel createCard(
        String title, JLabel value, Color accent
    ) {

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(230, 234, 240)
            ),
            new EmptyBorder(18, 15, 18, 15)
        ));

        JLabel cardTitle = new JLabel(title);
        cardTitle.setFont(new Font("Arial", Font.BOLD, 12));
        cardTitle.setForeground(Color.GRAY);

        value.setFont(new Font("Arial", Font.BOLD, 20));
        value.setForeground(accent);

        card.add(cardTitle);
        card.add(Box.createVerticalStrut(18));
        card.add(value);

        return card;
    }

    // NAVIGATION
    private void addMenuButton(JPanel sidebar, String text) {

        JButton button = new JButton(text);
        styleMenuButton(button);

        if (text.equals("Bilan mensuel")) {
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

                case "Utilisateurs":
                    new UsersPage().setVisible(true);
                    dispose();
                    break;

                case "Bilan mensuel":
                    break;
            }
        });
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

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new MonthlyReportPage().setVisible(true)
        );
    }
}