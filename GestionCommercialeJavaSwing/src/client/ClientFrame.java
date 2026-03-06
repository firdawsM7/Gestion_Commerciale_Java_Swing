package client;

import auth.User;
import db.DBConnection;
import utils.ColorUtils;
import utils.ModernScrollBarUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ClientFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> cmbStatut;
    private User currentUser;
    private JButton btnEdit, btnDelete;

    public ClientFrame() {
        currentUser = User.getCurrentUser();
        setTitle("👥 Gestion des Clients - Luxe");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        initComponents();
        loadClients();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(ColorUtils.BG_LIGHT);

        // En-tête moderne
        JPanel header = createModernHeader("👥 GESTION DES CLIENTS");
        add(header, BorderLayout.NORTH);

        // Barre d'outils
        JPanel toolbar = createToolbar();
        add(toolbar, BorderLayout.NORTH);

        // Table
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Actions (avec restriction pour employés)
        JPanel actionsPanel = createActionsPanel();
        add(actionsPanel, BorderLayout.SOUTH);
    }

    private JPanel createModernHeader(String title) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ColorUtils.BG_DARK);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ColorUtils.SECONDARY),
                new EmptyBorder(15, 25, 15, 25)));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);

        JLabel lblIcon = new JLabel("👥");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        lblIcon.setForeground(ColorUtils.SECONDARY);
        leftPanel.add(lblIcon);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        leftPanel.add(lblTitle);

        header.add(leftPanel, BorderLayout.WEST);

        JButton btnClose = createIconButton("✖", ColorUtils.DANGER, 40);
        btnClose.addActionListener(e -> dispose());
        header.add(btnClose, BorderLayout.EAST);

        return header;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        toolbar.setBackground(ColorUtils.BG_CARD);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ColorUtils.BORDER),
                new EmptyBorder(12, 20, 12, 20)));

        // Recherche
        JLabel lblSearch = new JLabel("🔍");
        lblSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        toolbar.add(lblSearch);

        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER, 1, true),
                new EmptyBorder(8, 15, 8, 15)));
        toolbar.add(txtSearch);

        // Statut
        JLabel lblStatut = new JLabel("Statut:");
        lblStatut.setFont(new Font("Segoe UI", Font.BOLD, 12));
        toolbar.add(lblStatut);

        cmbStatut = new JComboBox<>(new String[]{"Tous", "Actifs", "Inactifs"});
        cmbStatut.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbStatut.setPreferredSize(new Dimension(120, 35));
        toolbar.add(cmbStatut);

        // Boutons
        JButton btnSearch = createStyledButton("Rechercher", ColorUtils.PRIMARY, 120, 35);
        btnSearch.addActionListener(e -> loadClients());
        toolbar.add(btnSearch);

        JButton btnAdd = createStyledButton("➕ Ajouter", ColorUtils.SUCCESS, 110, 35);
        btnAdd.addActionListener(e -> ajouterClient());
        toolbar.add(btnAdd);

        JButton btnRefresh = createIconButton("🔄", ColorUtils.INFO, 35);
        btnRefresh.setToolTipText("Actualiser");
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbStatut.setSelectedIndex(0);
            loadClients();
        });
        toolbar.add(btnRefresh);

        return toolbar;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ColorUtils.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER_LIGHT, 1),
                new EmptyBorder(15, 15, 15, 15)));

        String[] columns = {"ID", "Nom", "Prénom", "Email", "Téléphone", "Adresse", "Inscription", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(ColorUtils.BG_LIGHT);
        table.getTableHeader().setForeground(ColorUtils.TEXT_PRIMARY);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(21, 101, 192, 30));

        // Renderer pour la colonne Statut
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value.toString();
                if (status.contains("🟢")) {
                    c.setForeground(ColorUtils.SUCCESS);
                } else {
                    c.setForeground(ColorUtils.TEXT_SECONDARY);
                }
                setFont(new Font("Segoe UI", Font.BOLD, 11));
                setHorizontalAlignment(CENTER);
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panel.setBackground(ColorUtils.BG_CARD);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ColorUtils.BORDER));

        btnEdit = createStyledButton("✏️ Modifier", ColorUtils.WARNING, 120, 40);
        btnEdit.addActionListener(e -> modifierClient());
        
        JButton btnHistorique = createStyledButton("📋 Historique", ColorUtils.INFO, 130, 40);
        btnHistorique.addActionListener(e -> afficherHistorique());
        
        btnDelete = createStyledButton("🗑️ Désactiver", ColorUtils.DANGER, 140, 40);
        btnDelete.addActionListener(e -> desactiverClient());

        // Si l'utilisateur est un employé, désactiver les boutons de modification/suppression
        if (currentUser.isEmployee()) {
            btnEdit.setEnabled(false);
            btnEdit.setToolTipText("Réservé aux administrateurs");
            btnDelete.setEnabled(false);
            btnDelete.setToolTipText("Réservé aux administrateurs");
        }

        panel.add(btnEdit);
        panel.add(btnHistorique);
        panel.add(btnDelete);

        return panel;
    }

    private void loadClients() {
        tableModel.setRowCount(0);
        SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                StringBuilder query = new StringBuilder(
                        "SELECT id_client, nom, prenom, email, telephone, adresse, " +
                        "TO_CHAR(date_inscription, 'DD/MM/YYYY') as date_ins, actif " +
                        "FROM Client WHERE 1=1");

                String search = txtSearch.getText().trim();
                if (!search.isEmpty()) {
                    query.append(" AND (LOWER(nom) LIKE LOWER(?) OR LOWER(prenom) LIKE LOWER(?))");
                }
                String statut = (String) cmbStatut.getSelectedItem();
                if ("Actifs".equals(statut)) {
                    query.append(" AND actif = 'O'");
                } else if ("Inactifs".equals(statut)) {
                    query.append(" AND actif = 'N'");
                }
                query.append(" ORDER BY nom, prenom");

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(query.toString())) {

                    if (!search.isEmpty()) {
                        String searchPattern = "%" + search + "%";
                        ps.setString(1, searchPattern);
                        ps.setString(2, searchPattern);
                    }
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        int id = rs.getInt("id_client");
                        String nom = rs.getString("nom");
                        String prenom = rs.getString("prenom");
                        String email = rs.getString("email");
                        String tel = rs.getString("telephone");
                        String adresse = rs.getString("adresse");
                        String dateIns = rs.getString("date_ins");
                        String actif = rs.getString("actif");
                        String statutStr = "O".equals(actif) ? "🟢 Actif" : "⚪ Inactif";
                        publish(new Object[]{id, nom, prenom, email, tel, adresse, dateIns, statutStr});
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

    private void ajouterClient() {
        JDialog dialog = new JDialog(this, "➕ Ajouter un client", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ColorUtils.BG_LIGHT);

        JPanel panel = new JPanel(new GridLayout(7, 2, 15, 15));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        panel.setBackground(ColorUtils.BG_CARD);

        JTextField txtNom = new JTextField();
        JTextField txtPrenom = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtTel = new JTextField();
        JTextField txtAdresse = new JTextField();

        panel.add(createFormLabel("Nom:"));
        panel.add(txtNom);
        panel.add(createFormLabel("Prénom:"));
        panel.add(txtPrenom);
        panel.add(createFormLabel("Email:"));
        panel.add(txtEmail);
        panel.add(createFormLabel("Téléphone:"));
        panel.add(txtTel);
        panel.add(createFormLabel("Adresse:"));
        panel.add(txtAdresse);

        panel.add(new JLabel()); // Espace vide

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton btnCancel = createStyledButton("Annuler", ColorUtils.TEXT_SECONDARY, 100, 35);
        btnCancel.addActionListener(e -> dialog.dispose());
        buttonPanel.add(btnCancel);

        JButton btnSave = createStyledButton("💾 Enregistrer", ColorUtils.SUCCESS, 120, 35);
        btnSave.addActionListener(e -> {
            try {
                String nom = txtNom.getText().trim();
                String prenom = txtPrenom.getText().trim();
                if (nom.isEmpty() || prenom.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Nom et prénom sont requis");
                    return;
                }

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "INSERT INTO Client (id_client, nom, prenom, email, telephone, adresse) " +
                             "VALUES (seq_client.NEXTVAL, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, nom);
                    ps.setString(2, prenom);
                    ps.setString(3, txtEmail.getText().trim());
                    ps.setString(4, txtTel.getText().trim());
                    ps.setString(5, txtAdresse.getText().trim());
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "✅ Client ajouté avec succès!");
                    dialog.dispose();
                    loadClients();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "❌ Erreur: " + ex.getMessage());
            }
        });
        buttonPanel.add(btnSave);

        panel.add(buttonPanel);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void modifierClient() {
        // Vérifier si l'utilisateur est un employé
        if (currentUser.isEmployee()) {
            JOptionPane.showMessageDialog(this, 
                "⛔ Modification non autorisée\nSeuls les administrateurs peuvent modifier les clients",
                "Permission refusée", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un client");
            return;
        }
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);

        JDialog dialog = new JDialog(this, "✏️ Modifier le client", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ColorUtils.BG_LIGHT);

        JPanel panel = new JPanel(new GridLayout(7, 2, 15, 15));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        panel.setBackground(ColorUtils.BG_CARD);

        JTextField txtNom = new JTextField();
        JTextField txtPrenom = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtTel = new JTextField();
        JTextField txtAdresse = new JTextField();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT nom, prenom, email, telephone, adresse FROM Client WHERE id_client = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtNom.setText(rs.getString("nom"));
                txtPrenom.setText(rs.getString("prenom"));
                txtEmail.setText(rs.getString("email"));
                txtTel.setText(rs.getString("telephone"));
                txtAdresse.setText(rs.getString("adresse"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        panel.add(createFormLabel("Nom:"));
        panel.add(txtNom);
        panel.add(createFormLabel("Prénom:"));
        panel.add(txtPrenom);
        panel.add(createFormLabel("Email:"));
        panel.add(txtEmail);
        panel.add(createFormLabel("Téléphone:"));
        panel.add(txtTel);
        panel.add(createFormLabel("Adresse:"));
        panel.add(txtAdresse);

        panel.add(new JLabel()); // Espace vide

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton btnCancel = createStyledButton("Annuler", ColorUtils.TEXT_SECONDARY, 100, 35);
        btnCancel.addActionListener(e -> dialog.dispose());
        buttonPanel.add(btnCancel);

        JButton btnSave = createStyledButton("💾 Enregistrer", ColorUtils.SUCCESS, 120, 35);
        btnSave.addActionListener(e -> {
            try {
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "UPDATE Client SET nom=?, prenom=?, email=?, telephone=?, adresse=? WHERE id_client=?")) {
                    ps.setString(1, txtNom.getText());
                    ps.setString(2, txtPrenom.getText());
                    ps.setString(3, txtEmail.getText());
                    ps.setString(4, txtTel.getText());
                    ps.setString(5, txtAdresse.getText());
                    ps.setInt(6, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "✅ Client modifié!");
                    dialog.dispose();
                    loadClients();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "❌ Erreur: " + ex.getMessage());
            }
        });
        buttonPanel.add(btnSave);

        panel.add(buttonPanel);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void afficherHistorique() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un client");
            return;
        }
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        String nom = tableModel.getValueAt(selectedRow, 1) + " " + tableModel.getValueAt(selectedRow, 2);

        JDialog dialog = new JDialog(this, "📋 Historique - " + nom, true);
        dialog.setSize(650, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ColorUtils.BG_LIGHT);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(ColorUtils.BG_CARD);

        String[] columns = {"N° Commande", "Date", "Statut", "Montant"};
        DefaultTableModel histModel = new DefaultTableModel(columns, 0);
        JTable histTable = new JTable(histModel);
        histTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        histTable.setRowHeight(30);
        histTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id_commande, TO_CHAR(date_commande, 'DD/MM/YYYY HH24:MI') as date_cmd, " +
                     "statut, montant_total FROM Commande WHERE id_client = ? ORDER BY date_commande DESC")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                histModel.addRow(new Object[]{
                        rs.getInt("id_commande"),
                        rs.getString("date_cmd"),
                        rs.getString("statut"),
                        String.format("%.2f €", rs.getDouble("montant_total"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(histTable);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        panel.add(scrollPane, BorderLayout.CENTER);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void desactiverClient() {
        // Vérifier si l'utilisateur est un employé
        if (currentUser.isEmployee()) {
            JOptionPane.showMessageDialog(this, 
                "⛔ Désactivation non autorisée\nSeuls les administrateurs peuvent désactiver les clients",
                "Permission refusée", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un client");
            return;
        }
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        String nom = tableModel.getValueAt(selectedRow, 1) + " " + tableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Désactiver le client '" + nom + "' ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE Client SET actif='N' WHERE id_client = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Client désactivé!");
                loadClients();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "❌ Erreur: " + e.getMessage());
            }
        }
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(ColorUtils.TEXT_PRIMARY);
        return label;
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
        
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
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
}