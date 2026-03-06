package commande;

import db.DBConnection;
import utils.ColorUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class CommandeFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> cmbClient;
    private Map<Integer, String> clientsMap = new HashMap<>();
    private JTable tableProduits;
    private DefaultTableModel produitModel;
    private JTable tablePanier;
    private DefaultTableModel panierModel;
    private JLabel lblTotal;
    private double montantTotal = 0.0;
    private Map<String, Integer> produitsIdMap = new HashMap<>();
    private Map<String, Integer> stockMap = new HashMap<>();

    public CommandeFrame() {
        setTitle("🛒 Nouvelle Commande");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        initComponents();
        loadClients();
        loadProduits();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(ColorUtils.BG_LIGHT);

        JPanel header = createModernHeader();
        add(header, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(ColorUtils.BG_LIGHT);
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel clientPanel = createClientPanel();
        mainPanel.add(clientPanel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(480);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);

        JPanel produitsPanel = createProduitsPanel();
        JPanel panierPanel = createPanierPanel();

        splitPane.setLeftComponent(produitsPanel);
        splitPane.setRightComponent(panierPanel);

        mainPanel.add(splitPane, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createModernHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ColorUtils.PRIMARY),
                new EmptyBorder(10, 20, 10, 20)));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        JLabel lblIcon = new JLabel("🛒");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        leftPanel.add(lblIcon);

        JLabel lblTitle = new JLabel("Nouvelle Commande");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(ColorUtils.TEXT_PRIMARY);
        leftPanel.add(lblTitle);

        header.add(leftPanel, BorderLayout.WEST);

        JButton btnClose = createStyledButton("✖", ColorUtils.DANGER, 30);
        btnClose.addActionListener(e -> dispose());
        header.add(btnClose, BorderLayout.EAST);

        return header;
    }

    private JPanel createClientPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER, 1, true),
                new EmptyBorder(10, 15, 10, 15)));

        JLabel lblClient = new JLabel("👤 Client:");
        lblClient.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblClient);

        cmbClient = new JComboBox<>();
        cmbClient.setPreferredSize(new Dimension(250, 30));
        cmbClient.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(cmbClient);

        return panel;
    }

    private JPanel createProduitsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.PRIMARY, 1, true),
                new EmptyBorder(10, 10, 10, 10)));

        JLabel lblTitle = new JLabel("📦 Produits");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(ColorUtils.PRIMARY);
        panel.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "Nom", "Prix", "Stock", "+"};
        produitModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableProduits = new JTable(produitModel);
        tableProduits.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tableProduits.setRowHeight(28);
        tableProduits.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tableProduits.getTableHeader().setBackground(ColorUtils.BG_LIGHT);
        tableProduits.setShowGrid(false);

        tableProduits.getColumn("+").setCellRenderer(new ActionButtonRenderer("+", ColorUtils.SUCCESS));

        tableProduits.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableProduits.rowAtPoint(evt.getPoint());
                int col = tableProduits.columnAtPoint(evt.getPoint());
                if (col == 4 && row >= 0) {
                    ajouterAuPanier(row);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tableProduits);
        scroll.setBorder(BorderFactory.createLineBorder(ColorUtils.BORDER, 1));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPanierPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.SUCCESS, 1, true),
                new EmptyBorder(10, 10, 10, 10)));

        JLabel lblTitle = new JLabel("🛒 Panier");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(ColorUtils.SUCCESS);
        panel.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Produit", "Prix", "Qté", "Total", "➕", "➖", "🗑️"};
        panierModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablePanier = new JTable(panierModel);
        tablePanier.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tablePanier.setRowHeight(28);
        tablePanier.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tablePanier.getTableHeader().setBackground(ColorUtils.BG_LIGHT);
        tablePanier.setShowGrid(false);

        tablePanier.getColumn("➕").setCellRenderer(new ActionButtonRenderer("➕", ColorUtils.PRIMARY));
        tablePanier.getColumn("➖").setCellRenderer(new ActionButtonRenderer("➖", ColorUtils.WARNING));
        tablePanier.getColumn("🗑️").setCellRenderer(new ActionButtonRenderer("🗑️", ColorUtils.DANGER));

        tablePanier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tablePanier.rowAtPoint(evt.getPoint());
                int col = tablePanier.columnAtPoint(evt.getPoint());
                if (row >= 0) {
                    if (col == 4) augmenterQuantite(row);
                    else if (col == 5) diminuerQuantite(row);
                    else if (col == 6) retirerDuPanier(row);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tablePanier);
        scroll.setBorder(BorderFactory.createLineBorder(ColorUtils.BORDER, 1));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.setOpaque(false);

        JLabel lblTotalLabel = new JLabel("TOTAL:");
        lblTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalPanel.add(lblTotalLabel);

        lblTotal = new JLabel("0.00 €");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(ColorUtils.SUCCESS);
        totalPanel.add(lblTotal);

        footer.add(totalPanel, BorderLayout.WEST);

        JPanel btnsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnsPanel.setOpaque(false);

        JButton btnClear = createStyledButton("🗑️", ColorUtils.WARNING, 28);
        btnClear.setToolTipText("Vider le panier");
        btnClear.addActionListener(e -> {
            if (panierModel.getRowCount() > 0) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Vider le panier ?", "Confirmation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    panierModel.setRowCount(0);
                    montantTotal = 0;
                    updateTotal();
                }
            }
        });
        btnsPanel.add(btnClear);

        JButton btnValider = createStyledButton("✅", ColorUtils.SUCCESS, 28);
        btnValider.setToolTipText("Valider la commande");
        btnValider.addActionListener(e -> validerCommande());
        btnsPanel.add(btnValider);

        footer.add(btnsPanel, BorderLayout.EAST);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private void loadClients() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT id_client, nom, prenom FROM Client WHERE actif='O' ORDER BY nom")) {
            while (rs.next()) {
                int id = rs.getInt("id_client");
                String display = rs.getString("nom") + " " + rs.getString("prenom");
                clientsMap.put(id, display);
                cmbClient.addItem(display);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur chargement clients: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadProduits() {
        produitModel.setRowCount(0);
        produitsIdMap.clear();
        stockMap.clear();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT id_produit, nom, prix_unitaire, stock FROM Produit WHERE stock > 0 ORDER BY nom")) {
            while (rs.next()) {
                int id = rs.getInt("id_produit");
                String nom = rs.getString("nom");
                double prix = rs.getDouble("prix_unitaire");
                int stock = rs.getInt("stock");
                produitModel.addRow(new Object[]{id, nom, String.format("%.2f €", prix), stock, "+"});
                produitsIdMap.put(nom, id);
                stockMap.put(nom, stock);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur chargement produits: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ajouterAuPanier(int row) {
        try {
            String nom = (String) produitModel.getValueAt(row, 1);
            String prixStr = (String) produitModel.getValueAt(row, 2);
            double prix = Double.parseDouble(prixStr.replace(" €", "").replace(",", "."));
            int stockDispo = (Integer) produitModel.getValueAt(row, 3);
            if (stockDispo <= 0) {
                JOptionPane.showMessageDialog(this, "Stock insuffisant!", "Attention", JOptionPane.WARNING_MESSAGE);
                return;
            }
            for (int i = 0; i < panierModel.getRowCount(); i++) {
                String nomPanier = (String) panierModel.getValueAt(i, 0);
                if (nomPanier.equals(nom)) {
                    augmenterQuantite(i);
                    return;
                }
            }
            panierModel.addRow(new Object[]{nom, String.format("%.2f €", prix), 1, String.format("%.2f €", prix), "➕", "➖", "🗑️"});
            updateTotal();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void augmenterQuantite(int row) {
        String nomProduit = (String) panierModel.getValueAt(row, 0);
        String prixStr = (String) panierModel.getValueAt(row, 1);
        double prix = Double.parseDouble(prixStr.replace(" €", "").replace(",", "."));
        int qte = (Integer) panierModel.getValueAt(row, 2);
        int stockDispo = stockMap.getOrDefault(nomProduit, 0);
        if (qte < stockDispo) {
            qte++;
            panierModel.setValueAt(qte, row, 2);
            double total = prix * qte;
            panierModel.setValueAt(String.format("%.2f €", total), row, 3);
            updateTotal();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Stock maximum atteint! Disponible: " + stockDispo,
                    "Attention", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void diminuerQuantite(int row) {
        int qte = (Integer) panierModel.getValueAt(row, 2);
        if (qte > 1) {
            String prixStr = (String) panierModel.getValueAt(row, 1);
            double prix = Double.parseDouble(prixStr.replace(" €", "").replace(",", "."));
            qte--;
            panierModel.setValueAt(qte, row, 2);
            double total = prix * qte;
            panierModel.setValueAt(String.format("%.2f €", total), row, 3);
            updateTotal();
        } else {
            retirerDuPanier(row);
        }
    }

    private void retirerDuPanier(int row) {
        panierModel.removeRow(row);
        updateTotal();
    }

    private void updateTotal() {
        montantTotal = 0;
        for (int i = 0; i < panierModel.getRowCount(); i++) {
            String totalStr = (String) panierModel.getValueAt(i, 3);
            double total = Double.parseDouble(totalStr.replace(" €", "").replace(",", "."));
            montantTotal += total;
        }
        lblTotal.setText(String.format("%.2f €", montantTotal));
    }

    private void validerCommande() {
        if (cmbClient.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un client",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (panierModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Le panier est vide",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Valider la commande de %.2f € ?", montantTotal),
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            String errorMsg = null;
            int idCommandeCree = -1;

            @Override
            protected Boolean doInBackground() {
                Connection conn = null;
                try {
                    conn = DBConnection.getConnection();
                    conn.setAutoCommit(false);

                    String clientDisplay = (String) cmbClient.getSelectedItem();
                    int idClient = -1;
                    for (Map.Entry<Integer, String> entry : clientsMap.entrySet()) {
                        if (entry.getValue().equals(clientDisplay)) {
                            idClient = entry.getKey();
                            break;
                        }
                    }
                    if (idClient == -1) throw new SQLException("Client non trouvé");

                    String sqlCommande = "INSERT INTO Commande (id_commande, id_client, date_commande, statut, montant_total) " +
                                        "VALUES (seq_commande.NEXTVAL, ?, SYSDATE, 'EN_COURS', ?)";
                    PreparedStatement psCommande = conn.prepareStatement(sqlCommande, new String[]{"id_commande"});
                    psCommande.setInt(1, idClient);
                    psCommande.setDouble(2, montantTotal);
                    psCommande.executeUpdate();

                    ResultSet rsId = psCommande.getGeneratedKeys();
                    rsId.next();
                    idCommandeCree = rsId.getInt(1);

                    PreparedStatement psDetail = conn.prepareStatement(
                            "INSERT INTO Commande_Detail (id_detail, id_commande, id_produit, quantite, prix_unitaire) " +
                            "VALUES (seq_detail.NEXTVAL, ?, ?, ?, ?)");

                    for (int i = 0; i < panierModel.getRowCount(); i++) {
                        String nomProduit = (String) panierModel.getValueAt(i, 0);
                        String prixStr = (String) panierModel.getValueAt(i, 1);
                        double prix = Double.parseDouble(prixStr.replace(" €", "").replace(",", "."));
                        int qte = (Integer) panierModel.getValueAt(i, 2);

                        Integer idProduit = produitsIdMap.get(nomProduit);
                        if (idProduit == null) throw new SQLException("Produit non trouvé: " + nomProduit);

                        psDetail.setInt(1, idCommandeCree);
                        psDetail.setInt(2, idProduit);
                        psDetail.setInt(3, qte);
                        psDetail.setDouble(4, prix);
                        psDetail.executeUpdate();

                        String updateStock = "UPDATE Produit SET stock = stock - ? WHERE id_produit = ?";
                        try (PreparedStatement psStock = conn.prepareStatement(updateStock)) {
                            psStock.setInt(1, qte);
                            psStock.setInt(2, idProduit);
                            psStock.executeUpdate();
                        }
                    }
                    conn.commit();
                    return true;

                } catch (SQLException e) {
                    errorMsg = e.getMessage();
                    e.printStackTrace();
                    if (conn != null) {
                        try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
                    }
                    return false;
                } finally {
                    if (conn != null) {
                        try {
                            conn.setAutoCommit(true);
                            conn.close();
                        } catch (SQLException e) { e.printStackTrace(); }
                    }
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        int choice = JOptionPane.showOptionDialog(
                                CommandeFrame.this,
                                "✅ Commande N°" + idCommandeCree + " créée avec succès!\n\nQue souhaitez-vous faire ?",
                                "Succès",
                                JOptionPane.YES_NO_CANCEL_OPTION,
                                JOptionPane.INFORMATION_MESSAGE,
                                null,
                                new Object[]{"Imprimer Facture", "Nouvelle Commande", "Fermer"},
                                "Fermer");
                        if (choice == 0) {
                            report.PDFGenerator.genererFacture(idCommandeCree,
                                    "facture_" + idCommandeCree + ".html");
                            JOptionPane.showMessageDialog(CommandeFrame.this,
                                    "Facture générée: facture_" + idCommandeCree + ".html",
                                    "Info", JOptionPane.INFORMATION_MESSAGE);
                        } else if (choice == 1) {
                            panierModel.setRowCount(0);
                            montantTotal = 0;
                            updateTotal();
                            loadProduits();
                        } else {
                            dispose();
                        }
                    } else {
                        JOptionPane.showMessageDialog(CommandeFrame.this,
                                "❌ Erreur: " + errorMsg, "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private JButton createStyledButton(String text, Color color, int size) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setPreferredSize(new Dimension(size, size));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    class ActionButtonRenderer extends JButton implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        private String text;
        private Color color;

        public ActionButtonRenderer(String text, Color color) {
            this.text = text;
            this.color = color;
            setOpaque(true);
            setFocusPainted(false);
            setBorderPainted(false);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(text);
            setBackground(color);
            setForeground(Color.WHITE);
            return this;
        }
    }
}