package dashboard;



import auth.LoginFrame;
import auth.User;
import client.ClientFrame;
import commande.CommandeFrame;
import commande.GestionCommandesFrame;
import db.DBConnection;
import produit.ProduitFrame;
import report.PDFGenerator;
import utils.ColorUtils;
import utils.ModernScrollBarUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DashboardFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private StatCard cardClients;
    private StatCard cardProduits;
    private StatCard cardCommandes;
    private StatCard cardRevenu;
    private JPanel alertsContainer;
    private User currentUser;

    public DashboardFrame() {
        currentUser = User.getCurrentUser();
        setTitle("📊 Dashboard - Système de Gestion");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(ColorUtils.BG_LIGHT);
        initComponents();
        loadStats();
        checkAlerts();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        JPanel header = createModernHeader();
        add(header, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(ColorUtils.BG_LIGHT);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel statsPanel = createStatsPanel();
        mainPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 25, 0));
        bottomPanel.setOpaque(false);

        JPanel alertsPanel = createModernAlertsPanel();
        JPanel actionsPanel = createModernActionsPanel();

        bottomPanel.add(alertsPanel);
        bottomPanel.add(actionsPanel);

        mainPanel.add(bottomPanel, BorderLayout.CENTER);

        JPanel rapportsPanel = createRapportsPanel();
        mainPanel.add(rapportsPanel, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createModernHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ColorUtils.BG_DARK);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ColorUtils.SECONDARY),
                new EmptyBorder(15, 30, 15, 30)));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);

        JLabel lblIcon = new JLabel("📊");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        lblIcon.setForeground(ColorUtils.SECONDARY);
        leftPanel.add(lblIcon);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("TABLEAU DE BORD");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(Color.WHITE);
        titlePanel.add(lblTitle);

        JLabel lblSubtitle = new JLabel("Système de gestion complet");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(ColorUtils.TEXT_LIGHT);
        titlePanel.add(lblSubtitle);

        leftPanel.add(titlePanel);
        header.add(leftPanel, BorderLayout.WEST);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setOpaque(false);

        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);

        JLabel lblUserName = new JLabel(currentUser.getFullName());
        lblUserName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUserName.setForeground(Color.WHITE);
        lblUserName.setAlignmentX(Component.RIGHT_ALIGNMENT);
        userInfoPanel.add(lblUserName);

        JLabel lblUserRole = new JLabel(currentUser.getRole());
        lblUserRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblUserRole.setForeground(ColorUtils.SECONDARY);
        lblUserRole.setAlignmentX(Component.RIGHT_ALIGNMENT);
        userInfoPanel.add(lblUserRole);

        userPanel.add(userInfoPanel);

        JButton btnRefresh = createIconButton("🔄", ColorUtils.ACCENT, 40);
        btnRefresh.setToolTipText("Actualiser");
        btnRefresh.addActionListener(e -> {
            loadStats();
            checkAlerts();
        });
        userPanel.add(btnRefresh);

        JButton btnLogout = createIconButton("🚪", ColorUtils.DANGER, 40);
        btnLogout.setToolTipText("Déconnexion");
        btnLogout.addActionListener(e -> logout());
        userPanel.add(btnLogout);

        header.add(userPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 20, 0));
        panel.setOpaque(false);

        cardClients = new StatCard("👥", "Clients Actifs", "0", ColorUtils.PRIMARY);
        cardProduits = new StatCard("📦", "Produits", "0", ColorUtils.SUCCESS);
        cardCommandes = new StatCard("🛒", "Commandes (mois)", "0", ColorUtils.WARNING);
        cardRevenu = new StatCard("💰", "Revenu (mois)", "0 €", ColorUtils.INFO);

        panel.add(cardClients);
        panel.add(cardProduits);
        panel.add(cardCommandes);
        panel.add(cardRevenu);

        return panel;
    }

    private JPanel createModernAlertsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(ColorUtils.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER_LIGHT, 1, true),
                new EmptyBorder(25, 25, 25, 25)));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleWrapper.setOpaque(false);
        
        JLabel lblIcon = new JLabel("⚠️");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        titleWrapper.add(lblIcon);

        JLabel lblTitle = new JLabel("Alertes Stock");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(ColorUtils.TEXT_PRIMARY);
        titleWrapper.add(lblTitle);
        
        headerPanel.add(titleWrapper, BorderLayout.WEST);

        JLabel lblCount = new JLabel("0");
        lblCount.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblCount.setForeground(ColorUtils.WARNING);
        lblCount.setBorder(new EmptyBorder(0, 0, 0, 5));
        headerPanel.add(lblCount, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Container pour les cartes d'alerte
        alertsContainer = new JPanel();
        alertsContainer.setLayout(new BoxLayout(alertsContainer, BoxLayout.Y_AXIS));
        alertsContainer.setBackground(ColorUtils.BG_CARD);
        
        JScrollPane scroll = new JScrollPane(alertsContainer);
        scroll.setPreferredSize(new Dimension(0, 200));
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        panel.add(scroll, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setOpaque(false);
        
        JButton btnVoirProduits = createStyledButton("📦 Voir les Produits", ColorUtils.WARNING, 150, 40);
        btnVoirProduits.addActionListener(e -> new ProduitFrame());
        footerPanel.add(btnVoirProduits);
        
        panel.add(footerPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAlertCard(String productName, int stock, String status) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(stock == 0 ? new Color(255, 235, 238) : new Color(255, 248, 225));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        stock == 0 ? ColorUtils.DANGER : ColorUtils.WARNING, 1, true),
                new EmptyBorder(15, 15, 15, 15)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        // Icône de statut
        JLabel statusIcon = new JLabel(stock == 0 ? "🔴" : "🟠");
        statusIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        card.add(statusIcon, BorderLayout.WEST);

        // Informations du produit
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel lblProductName = new JLabel(productName);
        lblProductName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblProductName.setForeground(ColorUtils.TEXT_PRIMARY);
        lblProductName.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lblProductName);
        
        JLabel lblStockInfo = new JLabel("Stock actuel: " + stock + " unités");
        lblStockInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStockInfo.setForeground(ColorUtils.TEXT_SECONDARY);
        lblStockInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lblStockInfo);
        
        card.add(infoPanel, BorderLayout.CENTER);

        // Bouton d'action
        JButton btnAction = new JButton(stock == 0 ? "Réapprovisionner" : "Vérifier");
        btnAction.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAction.setForeground(Color.WHITE);
        btnAction.setBackground(stock == 0 ? ColorUtils.DANGER : ColorUtils.WARNING);
        btnAction.setFocusPainted(false);
        btnAction.setBorderPainted(false);
        btnAction.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAction.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnAction.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, 
                    "Redirection vers la gestion des produits...", 
                    productName, 
                    JOptionPane.INFORMATION_MESSAGE);
            new ProduitFrame();
        });
        
        card.add(btnAction, BorderLayout.EAST);

        return card;
    }

    private JPanel createModernActionsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(ColorUtils.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER_LIGHT, 1, true),
                new EmptyBorder(25, 25, 25, 25)));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIcon = new JLabel("⚡");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        headerPanel.add(lblIcon, BorderLayout.WEST);

        JLabel lblTitle = new JLabel("Actions Rapides");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(ColorUtils.TEXT_PRIMARY);
        headerPanel.add(lblTitle, BorderLayout.CENTER);

        panel.add(headerPanel);
        panel.add(Box.createVerticalStrut(20));

        JButton btnProduits = createActionButton("📦 GÉRER LES PRODUITS", ColorUtils.SUCCESS,
                "Ajouter, modifier, supprimer des produits");
        btnProduits.addActionListener(e -> new ProduitFrame());
        panel.add(btnProduits);
        panel.add(Box.createVerticalStrut(12));

        JButton btnClients = createActionButton("👥 GÉRER LES CLIENTS", ColorUtils.PRIMARY,
                "Voir et gérer vos clients");
        btnClients.addActionListener(e -> new ClientFrame());
        panel.add(btnClients);
        panel.add(Box.createVerticalStrut(12));

        JButton btnCommande = createActionButton("🛒 NOUVELLE COMMANDE", ColorUtils.WARNING,
                "Créer une nouvelle commande");
        btnCommande.addActionListener(e -> new CommandeFrame());
        panel.add(btnCommande);
        panel.add(Box.createVerticalStrut(12));

        JButton btnGestionCmd = createActionButton("📋 GÉRER COMMANDES", ColorUtils.INFO,
                "Voir et gérer toutes les commandes");
        btnGestionCmd.addActionListener(e -> new GestionCommandesFrame());
        panel.add(btnGestionCmd);
        panel.add(Box.createVerticalStrut(12));

        JButton btnRapports = createActionButton("📊 RAPPORTS", ColorUtils.SECONDARY,
                "Générer des rapports et imprimer");
        btnRapports.addActionListener(e -> showRapportsDialog());
        panel.add(btnRapports);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createRapportsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JPanel rapportStock = createRapportCard("📊 RAPPORT STOCK",
                "Générer un rapport complet des stocks", ColorUtils.SUCCESS);
        rapportStock.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                genererRapportStock();
            }
        });
        panel.add(rapportStock);

        JPanel rapportVentes = createRapportCard("💰 RAPPORT VENTES",
                "Rapport des ventes du mois", ColorUtils.INFO);
        rapportVentes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                genererRapportVentes();
            }
        });
        panel.add(rapportVentes);

        JPanel rapportClients = createRapportCard("👥 RAPPORT CLIENTS",
                "Statistiques clients", ColorUtils.PRIMARY);
        rapportClients.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                genererRapportClients();
            }
        });
        panel.add(rapportClients);

        return panel;
    }

    private JPanel createRapportCard(String title, String description, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(ColorUtils.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2, true),
                new EmptyBorder(20, 20, 20, 20)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(color);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblTitle);

        card.add(Box.createVerticalStrut(12));

        JLabel lblDesc = new JLabel("<html><center>" + description + "</center></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDesc.setForeground(ColorUtils.TEXT_SECONDARY);
        lblDesc.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblDesc);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(ColorUtils.BG_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(ColorUtils.BG_CARD);
            }
        });

        return card;
    }

    private JButton createActionButton(String text, Color color, String tooltip) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
            }
        };
        
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(0, 25, 0, 25));
        btn.setToolTipText(tooltip);
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setForeground(new Color(255, 255, 255, 200));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setForeground(Color.WHITE);
            }
        });
        
        return btn;
    }

    private JButton createStyledButton(String text, Color color, int width, int height) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
            }
        };
        
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setPreferredSize(new Dimension(width, height));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return btn;
    }

    private JButton createIconButton(String icon, Color color, int size) {
        JButton btn = new JButton(icon) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 50, 50);
                super.paintComponent(g);
            }
        };
        
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setPreferredSize(new Dimension(size, size));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return btn;
    }

    private void loadStats() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int clients, produits, commandes;
            double revenu;

            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = DBConnection.getConnection()) {
                    clients = count(conn, "Client WHERE actif='O'");
                    produits = count(conn, "Produit");
                    LocalDate now = LocalDate.now();
                    commandes = countCommandesMois(conn, now.getMonthValue(), now.getYear());
                    revenu = getRevenuMois(conn, now.getMonthValue(), now.getYear());
                }
                return null;
            }

            @Override
            protected void done() {
                cardClients.setValue(String.valueOf(clients));
                cardProduits.setValue(String.valueOf(produits));
                cardCommandes.setValue(String.valueOf(commandes));
                cardRevenu.setValue(String.format("%.2f €", revenu));
            }
        };
        worker.execute();
    }

    private void checkAlerts() {
        SwingWorker<List<AlertItem>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<AlertItem> doInBackground() throws Exception {
                List<AlertItem> alerts = new ArrayList<>();
                try (Connection conn = DBConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(
                             "SELECT nom, stock FROM Produit WHERE stock < 10 ORDER BY stock")) {

                    while (rs.next()) {
                        String nom = rs.getString("nom");
                        int stock = rs.getInt("stock");
                        alerts.add(new AlertItem(nom, stock));
                    }
                }
                return alerts;
            }

            @Override
            protected void done() {
                try {
                    List<AlertItem> alerts = get();
                    alertsContainer.removeAll();
                    
                    if (alerts.isEmpty()) {
                        JPanel noAlertsPanel = new JPanel(new BorderLayout());
                        noAlertsPanel.setBackground(ColorUtils.BG_CARD);
                        noAlertsPanel.setBorder(new EmptyBorder(30, 20, 30, 20));
                        
                        JLabel noAlertsLabel = new JLabel("✅ Tous les stocks sont suffisants");
                        noAlertsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        noAlertsLabel.setForeground(ColorUtils.SUCCESS);
                        noAlertsLabel.setHorizontalAlignment(SwingConstants.CENTER);
                        noAlertsPanel.add(noAlertsLabel, BorderLayout.CENTER);
                        
                        alertsContainer.add(noAlertsPanel);
                    } else {
                        for (AlertItem alert : alerts) {
                            JPanel alertCard = createAlertCard(alert.productName, alert.stock, 
                                    alert.stock == 0 ? "Rupture" : "Stock faible");
                            alertsContainer.add(alertCard);
                            alertsContainer.add(Box.createVerticalStrut(10));
                        }
                    }
                    
                    alertsContainer.revalidate();
                    alertsContainer.repaint();
                    
                } catch (Exception e) {
                    JLabel errorLabel = new JLabel("Erreur lors du chargement des alertes");
                    errorLabel.setForeground(ColorUtils.DANGER);
                    alertsContainer.add(errorLabel);
                }
            }
        };
        worker.execute();
    }

    private void showRapportsDialog() {
        JDialog dialog = new JDialog(this, "📊 Gestion des Rapports", true);
        dialog.setSize(380, 320);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ColorUtils.BG_LIGHT);

        JPanel panel = new JPanel(new GridLayout(4, 1, 15, 15));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        panel.setBackground(ColorUtils.BG_LIGHT);

        JButton btnStock = createStyledButton("📦 Rapport Stock", ColorUtils.SUCCESS, 150, 45);
        btnStock.addActionListener(e -> {
            genererRapportStock();
            dialog.dispose();
        });
        panel.add(btnStock);

        JButton btnVentes = createStyledButton("💰 Rapport Ventes", ColorUtils.INFO, 150, 45);
        btnVentes.addActionListener(e -> {
            genererRapportVentes();
            dialog.dispose();
        });
        panel.add(btnVentes);

        JButton btnPrintCmd = createStyledButton("🖨️ Imprimer Commandes", ColorUtils.PRIMARY, 150, 45);
        btnPrintCmd.addActionListener(e -> {
            new GestionCommandesFrame();
            dialog.dispose();
        });
        panel.add(btnPrintCmd);

        JButton btnClients = createStyledButton("👥 Liste Clients", ColorUtils.WARNING, 150, 45);
        btnClients.addActionListener(e -> {
            genererRapportClients();
            dialog.dispose();
        });
        panel.add(btnClients);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void genererRapportStock() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                String filename = "rapport_stock_" + System.currentTimeMillis() + ".html";
                PDFGenerator.genererRapportStock(filename);
                return null;
            }

            @Override
            protected void done() {
                JOptionPane.showMessageDialog(DashboardFrame.this,
                        "✅ Rapport de stock généré avec succès!", "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        };
        worker.execute();
    }

    private void genererRapportVentes() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                String filename = "rapport_ventes_" + System.currentTimeMillis() + ".html";
                PDFGenerator.genererRapportVentes(filename);
                return null;
            }

            @Override
            protected void done() {
                JOptionPane.showMessageDialog(DashboardFrame.this,
                        "✅ Rapport des ventes généré avec succès!", "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        };
        worker.execute();
    }

    private void genererRapportClients() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                String filename = "rapport_clients_" + System.currentTimeMillis() + ".html";
                PDFGenerator.genererRapportClients(filename);
                return null;
            }

            @Override
            protected void done() {
                JOptionPane.showMessageDialog(DashboardFrame.this,
                        "✅ Rapport clients généré avec succès!", "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        };
        worker.execute();
    }

    private int count(Connection conn, String table) throws SQLException {
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table);
        rs.next();
        return rs.getInt(1);
    }

    private int countCommandesMois(Connection conn, int mois, int annee) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM Commande " +
                "WHERE EXTRACT(MONTH FROM date_commande) = ? AND EXTRACT(YEAR FROM date_commande) = ?");
        ps.setInt(1, mois);
        ps.setInt(2, annee);
        ResultSet rs = ps.executeQuery();
        rs.next();
        return rs.getInt(1);
    }

    private double getRevenuMois(Connection conn, int mois, int annee) throws SQLException {
        CallableStatement cs = conn.prepareCall("{? = call RevenuTotal(?, ?)}");
        cs.registerOutParameter(1, Types.NUMERIC);
        cs.setInt(2, mois);
        cs.setInt(3, annee);
        cs.execute();
        return cs.getDouble(1);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment vous déconnecter ?",
                "Déconnexion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            User.logout();
            dispose();
            new LoginFrame();
        }
    }

    // Classe interne pour représenter une alerte
    private static class AlertItem {
        String productName;
        int stock;
        
        AlertItem(String productName, int stock) {
            this.productName = productName;
            this.stock = stock;
        }
    }
}