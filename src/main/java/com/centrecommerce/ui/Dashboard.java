
package com.centrecommerce.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.centrecommerce.dao.CategorieDAO;
import com.centrecommerce.dao.ClientDAO;
import com.centrecommerce.dao.ProduitDAO;
import com.centrecommerce.model.BilanMensuel;
import com.centrecommerce.model.Vente;
import com.centrecommerce.service.VenteService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Dashboard extends JFrame {

    private final Color NAVY = new Color(23, 37, 84);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(30, 41, 59);

    public Dashboard() {
        setTitle("Gestion Commerciale | Dashboard");
        setSize(1150, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 600));

        createInterface();
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(240, 0));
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
        logoutButton.setFont(new Font("Arial", Font.BOLD, 13));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(190, 55, 65));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setMaximumSize(new Dimension(200, 42));
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logoutButton.addActionListener(e -> {
            dispose();
            new loginPage().setVisible(true);
        });

        sidebar.add(logoutButton);

        // CONTENT
        JPanel content = new JPanel(new BorderLayout(0, 25));
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(30, 35, 30, 35));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel pageTitle = new JLabel("Tableau de bord");
        pageTitle.setFont(new Font("Arial", Font.BOLD, 28));
        pageTitle.setForeground(TEXT);

        JLabel welcome = new JLabel(
            "Bienvenue dans votre espace de gestion"
        );
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));
        welcome.setForeground(Color.GRAY);

        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(8));
        titles.add(welcome);

        JLabel user = new JLabel("Administrateur");
        user.setFont(new Font("Arial", Font.BOLD, 14));
        user.setForeground(NAVY);

        header.add(titles, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        // DONNÉES RÉELLES (base de données)
        int nbProduits = 0;
        int nbClients = 0;
        int nbCategories = 0;
        double caMois = 0;
        String activite = "Aucune activité enregistrée pour le moment.";

        try {
            nbProduits = new ProduitDAO().listerTous().size();
            nbClients = new ClientDAO().listerTous().size();
            nbCategories = new CategorieDAO().listerToutes().size();

            VenteService venteService = new VenteService();
            LocalDate today = LocalDate.now();
            BilanMensuel bilan = venteService.getBilanMensuel(
                today.getMonthValue(), today.getYear()
            );
            caMois = bilan.chiffreAffaires();

            List<Vente> ventes = venteService.listerHistoriqueVentes();
            if (!ventes.isEmpty()) {
                DateTimeFormatter fmt =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                StringBuilder sb = new StringBuilder("<html>");
                int max = Math.min(5, ventes.size());
                for (int i = 0; i < max; i++) {
                    Vente v = ventes.get(i);
                    sb.append("Vente n° ").append(v.getId())
                      .append(" — ").append(v.getClient().getNom())
                      .append(" — ").append(String.format("%.2f DH", v.getMontantTotal()))
                      .append(" — ").append(v.getDateVente().format(fmt))
                      .append("<br>");
                }
                sb.append("</html>");
                activite = sb.toString();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Impossible de charger les statistiques :\n" + ex.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
            );
        }

        // STATISTICS
        JPanel stats = new JPanel(new GridLayout(2, 2, 20, 20));
        stats.setOpaque(false);

        stats.add(createCard(
            "Total des produits", String.valueOf(nbProduits),
            "Produits enregistrés", BLUE
        ));

        stats.add(createCard(
            "Total des clients", String.valueOf(nbClients),
            "Clients enregistrés", new Color(16, 145, 120)
        ));

        stats.add(createCard(
            "Ventes du mois", String.format("%.2f DH", caMois),
            "Chiffre d'affaires", new Color(217, 119, 6)
        ));

        stats.add(createCard(
            "Catégories", String.valueOf(nbCategories),
            "Catégories enregistrées", new Color(124, 58, 237)
        ));

        // BOTTOM PANEL
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(230, 234, 240)
            ),
            new EmptyBorder(22, 22, 22, 22)
        ));

        JLabel activityTitle = new JLabel("Activité récente");
        activityTitle.setFont(new Font("Arial", Font.BOLD, 18));
        activityTitle.setForeground(TEXT);

        JLabel activityText = new JLabel(activite);
        activityText.setFont(new Font("Arial", Font.PLAIN, 14));
        activityText.setForeground(Color.GRAY);

        JPanel activityContent = new JPanel();
        activityContent.setOpaque(false);
        activityContent.setLayout(
            new BoxLayout(activityContent, BoxLayout.Y_AXIS)
        );

        activityContent.add(activityTitle);
        activityContent.add(Box.createVerticalStrut(15));
        activityContent.add(activityText);

        bottom.add(activityContent, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 22));
        center.setOpaque(false);
        center.add(stats, BorderLayout.CENTER);
        center.add(bottom, BorderLayout.SOUTH);

        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    // NAVIGATION ENTRE LES PAGES
    private void addMenuButton(JPanel sidebar, String text) {

        JButton button = new JButton(text);
        styleMenuButton(button);

        if (text.equals("Tableau de bord")) {
            button.setBackground(BLUE);
        }

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(10));

        button.addActionListener(e -> {

            switch (text) {

                case "Tableau de bord":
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
                    new MonthlyReportPage().setVisible(true);
                    dispose();
                    break;
            }
        });
    }

    // STYLE DES BOUTONS DU MENU
    private void styleMenuButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMaximumSize(new Dimension(200, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // CARTES STATISTIQUES
    private JPanel createCard(
        String title, String value,
        String description, Color accent
    ) {

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(230, 234, 240)
            ),
            new EmptyBorder(20, 22, 20, 22)
        ));

        JLabel cardTitle = new JLabel(title);
        cardTitle.setFont(new Font("Arial", Font.BOLD, 15));
        cardTitle.setForeground(Color.GRAY);

        JLabel cardValue = new JLabel(value);
        cardValue.setFont(new Font("Arial", Font.BOLD, 30));
        cardValue.setForeground(accent);

        JLabel cardDescription = new JLabel(description);
        cardDescription.setFont(new Font("Arial", Font.PLAIN, 12));
        cardDescription.setForeground(Color.GRAY);

        card.add(cardTitle);
        card.add(Box.createVerticalStrut(15));
        card.add(cardValue);
        card.add(Box.createVerticalStrut(8));
        card.add(cardDescription);

        return card;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new Dashboard().setVisible(true)
        );
    }
}
