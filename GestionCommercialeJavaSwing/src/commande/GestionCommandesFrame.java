package commande;

import db.DBConnection;
import report.PDFGenerator;
import utils.ColorUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class GestionCommandesFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbStatut;
    private JTextField txtSearch;

    public GestionCommandesFrame() {
        setTitle("📋 Gestion des Commandes");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        initComponents();
        loadCommandes();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(ColorUtils.BG_LIGHT);

        JPanel header = createModernHeader();
        add(header, BorderLayout.NORTH);

        JPanel toolbar = createToolbar();
        add(toolbar, BorderLayout.NORTH);

        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        JPanel actionsPanel = createActionsPanel();
        add(actionsPanel, BorderLayout.SOUTH);
    }

    private JPanel createModernHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ColorUtils.INFO),
                new EmptyBorder(12, 20, 12, 20)));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        JLabel lblIcon = new JLabel("📋");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        leftPanel.add(lblIcon);

        JLabel lblTitle = new JLabel("Gestion des Commandes");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(ColorUtils.TEXT_PRIMARY);
        leftPanel.add(lblTitle);

        header.add(leftPanel, BorderLayout.WEST);

        JButton btnClose = createStyledButton("✖", ColorUtils.DANGER, 30);
        btnClose.addActionListener(e -> dispose());
        header.add(btnClose, BorderLayout.EAST);

        return header;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ColorUtils.BORDER),
                new EmptyBorder(10, 15, 10, 15)));

        JLabel lblSearch = new JLabel("🔍");
        lblSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        toolbar.add(lblSearch);

        txtSearch = new JTextField(18);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER, 1),
                new EmptyBorder(6, 10, 6, 10)));
        toolbar.add(txtSearch);

        JLabel lblStatut = new JLabel("Statut:");
        lblStatut.setFont(new Font("Segoe UI", Font.BOLD, 12));
        toolbar.add(lblStatut);

        cmbStatut = new JComboBox<>(new String[]{"Tous", "EN_COURS", "EN_PREPARATION", "LIVREE", "ANNULEE", "TERMINEE"});
        cmbStatut.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        toolbar.add(lblStatut);

        JButton btnSearch = createStyledButton("Rechercher", ColorUtils.PRIMARY, 100);
        btnSearch.addActionListener(e -> loadCommandes());
        toolbar.add(btnSearch);

        JButton btnRefresh = createStyledButton("🔄", ColorUtils.INFO, 30);
        btnRefresh.setToolTipText("Actualiser");
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbStatut.setSelectedIndex(0);
            loadCommandes();
        });
        toolbar.add(btnRefresh);

        return toolbar;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER, 1),
                new EmptyBorder(15, 15, 15, 15)));

        String[] columns = {"N° Cmd", "Client", "Date", "Montant", "Statut", "Articles"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(ColorUtils.BG_LIGHT);
        table.getTableHeader().setForeground(ColorUtils.TEXT_PRIMARY);
        table.setSelectionBackground(new Color(168, 85, 247, 30));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value.toString();
                if (status.equals("TERMINEE")) {
                    c.setForeground(ColorUtils.SUCCESS);
                } else if (status.equals("EN_COURS")) {
                    c.setForeground(ColorUtils.PRIMARY);
                } else if (status.equals("EN_PREPARATION")) {
                    c.setForeground(ColorUtils.WARNING);
                } else if (status.equals("ANNULEE")) {
                    c.setForeground(ColorUtils.DANGER);
                } else {
                    c.setForeground(ColorUtils.INFO);
                }
                setFont(new Font("Segoe UI", Font.BOLD, 11));
                setHorizontalAlignment(CENTER);
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(ColorUtils.BORDER, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ColorUtils.BORDER));

        JButton btnDetails = createStyledButton("📄 Détails", ColorUtils.INFO, 100);
        btnDetails.addActionListener(e -> afficherDetails());
        panel.add(btnDetails);

        JButton btnChangerStatut = createStyledButton("🔄 Changer Statut", ColorUtils.WARNING, 140);
        btnChangerStatut.addActionListener(e -> changerStatut());
        panel.add(btnChangerStatut);

        JButton btnImprimer = createStyledButton("🖨️ Imprimer", ColorUtils.PRIMARY, 100);
        btnImprimer.addActionListener(e -> imprimerFacture());
        panel.add(btnImprimer);

        JButton btnAnnuler = createStyledButton("❌ Annuler", ColorUtils.DANGER, 100);
        btnAnnuler.addActionListener(e -> annulerCommande());
        panel.add(btnAnnuler);

        return panel;
    }

    private void loadCommandes() {
        tableModel.setRowCount(0);
        SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                StringBuilder query = new StringBuilder(
                        "SELECT c.id_commande, cl.nom || ' ' || cl.prenom as client, " +
                        "TO_CHAR(c.date_commande, 'DD/MM/YYYY HH24:MI') as date_cmd, " +
                        "c.montant_total, c.statut, " +
                        "(SELECT COUNT(*) FROM Commande_Detail cd WHERE cd.id_commande = c.id_commande) as nb_articles " +
                        "FROM Commande c " +
                        "JOIN Client cl ON c.id_client = cl.id_client " +
                        "WHERE 1=1");

                String search = txtSearch.getText().trim();
                if (!search.isEmpty()) {
                    query.append(" AND (LOWER(cl.nom) LIKE LOWER(?) OR LOWER(cl.prenom) LIKE LOWER(?))");
                }
                String statut = (String) cmbStatut.getSelectedItem();
                if (!"Tous".equals(statut)) {
                    query.append(" AND c.statut = ?");
                }
                query.append(" ORDER BY c.date_commande DESC");

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(query.toString())) {

                    int paramIndex = 1;
                    if (!search.isEmpty()) {
                        String searchPattern = "%" + search + "%";
                        ps.setString(paramIndex++, searchPattern);
                        ps.setString(paramIndex++, searchPattern);
                    }
                    if (!"Tous".equals(statut)) {
                        ps.setString(paramIndex, statut);
                    }

                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        publish(new Object[]{
                                rs.getInt("id_commande"),
                                rs.getString("client"),
                                rs.getString("date_cmd"),
                                String.format("%.2f €", rs.getDouble("montant_total")),
                                rs.getString("statut"),
                                rs.getInt("nb_articles") + " articles"
                        });
                    }
                }
                return null;
            }

            @Override
            protected void process(java.util.List<Object[]> chunks) {
                for (Object[] row : chunks) {
                    tableModel.addRow(row);
                }
            }
        };
        worker.execute();
    }

    private void afficherDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une commande");
            return;
        }
        int idCommande = (Integer) tableModel.getValueAt(selectedRow, 0);

        JDialog dialog = new JDialog(this, "Détails Commande N°" + idCommande, true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel infoPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Informations"));

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT c.*, cl.nom, cl.prenom, cl.email, cl.telephone " +
                     "FROM Commande c JOIN Client cl ON c.id_client = cl.id_client " +
                     "WHERE c.id_commande = ?")) {
            ps.setInt(1, idCommande);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                infoPanel.add(new JLabel("Client:"));
                infoPanel.add(new JLabel(rs.getString("nom") + " " + rs.getString("prenom")));
                infoPanel.add(new JLabel("Email:"));
                infoPanel.add(new JLabel(rs.getString("email")));
                infoPanel.add(new JLabel("Téléphone:"));
                infoPanel.add(new JLabel(rs.getString("telephone")));
                infoPanel.add(new JLabel("Date:"));
                infoPanel.add(new JLabel(rs.getTimestamp("date_commande").toString()));
                infoPanel.add(new JLabel("Statut:"));
                infoPanel.add(new JLabel(rs.getString("statut")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        panel.add(infoPanel, BorderLayout.NORTH);

        String[] columns = {"Produit", "Prix Unit.", "Quantité", "Total"};
        DefaultTableModel detailModel = new DefaultTableModel(columns, 0);
        JTable detailTable = new JTable(detailModel);
        detailTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        detailTable.setRowHeight(25);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT p.nom, cd.prix_unitaire, cd.quantite " +
                     "FROM Commande_Detail cd " +
                     "JOIN Produit p ON cd.id_produit = p.id_produit " +
                     "WHERE cd.id_commande = ?")) {
            ps.setInt(1, idCommande);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double prix = rs.getDouble("prix_unitaire");
                int qte = rs.getInt("quantite");
                detailModel.addRow(new Object[]{
                        rs.getString("nom"),
                        String.format("%.2f €", prix),
                        qte,
                        String.format("%.2f €", prix * qte)
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        panel.add(new JScrollPane(detailTable), BorderLayout.CENTER);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void changerStatut() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une commande");
            return;
        }
        int idCommande = (Integer) tableModel.getValueAt(selectedRow, 0);
        String statutActuel = (String) tableModel.getValueAt(selectedRow, 4);

        String[] statuts = {"EN_COURS", "EN_PREPARATION", "LIVREE", "TERMINEE", "ANNULEE"};
        String nouveauStatut = (String) JOptionPane.showInputDialog(
                this,
                "Choisir le nouveau statut:",
                "Changer Statut",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuts,
                statutActuel);

        if (nouveauStatut != null && !nouveauStatut.equals(statutActuel)) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE Commande SET statut = ? WHERE id_commande = ?")) {
                ps.setString(1, nouveauStatut);
                ps.setInt(2, idCommande);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Statut modifié!");
                loadCommandes();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    private void imprimerFacture() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une commande");
            return;
        }
        int idCommande = (Integer) tableModel.getValueAt(selectedRow, 0);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                String filename = "facture_" + idCommande + ".html";
                PDFGenerator.genererFacture(idCommande, filename);
                return null;
            }

            @Override
            protected void done() {
                JOptionPane.showMessageDialog(
                        GestionCommandesFrame.this,
                        "✅ Facture générée: facture_" + idCommande + ".html",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        };
        worker.execute();
    }

    private void annulerCommande() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une commande");
            return;
        }
        int idCommande = (Integer) tableModel.getValueAt(selectedRow, 0);
        String statutActuel = (String) tableModel.getValueAt(selectedRow, 4);

        if (statutActuel.equals("ANNULEE")) {
            JOptionPane.showMessageDialog(this, "Cette commande est déjà annulée");
            return;
        }
        if (statutActuel.equals("TERMINEE")) {
            JOptionPane.showMessageDialog(this, "Impossible d'annuler une commande terminée");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Annuler la commande N°" + idCommande + " ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE Commande SET statut = 'ANNULEE' WHERE id_commande = ?")) {
                ps.setInt(1, idCommande);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Commande annulée!");
                loadCommandes();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    private JButton createStyledButton(String text, Color color, int size) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 10, 6, 10));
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
}