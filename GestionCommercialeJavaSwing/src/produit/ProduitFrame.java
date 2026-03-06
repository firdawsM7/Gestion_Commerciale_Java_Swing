package produit;

import auth.User;
import db.DBConnection;
import utils.ModernScrollBarUI;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.sql.*;

public class ProduitFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    // Couleurs minimalistes
    private static final Color BG_PRIMARY = new Color(250, 250, 252);
    private static final Color BG_SECONDARY = new Color(255, 255, 255);
    private static final Color BG_HEADER = new Color(45, 55, 72);
    private static final Color ACCENT = new Color(49, 130, 206);
    private static final Color SUCCESS = new Color(72, 187, 120);
    private static final Color WARNING = new Color(237, 137, 54);
    private static final Color DANGER = new Color(245, 101, 101);
    private static final Color TEXT_PRIMARY = new Color(26, 32, 44);
    private static final Color TEXT_SECONDARY = new Color(113, 128, 150);
    private static final Color BORDER_COLOR = new Color(226, 232, 240);
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> cmbCategorie;
    private User currentUser;
    private JButton btnEdit, btnDelete;

    public ProduitFrame() {
        currentUser = User.getCurrentUser();
        setTitle("Gestion des Produits");
        setSize(950, 600);
        setLocationRelativeTo(null);
        initComponents();
        loadProduits();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_PRIMARY);

        // En-tête
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);

        // Barre d'outils
        JPanel toolbar = createToolbar();
        add(toolbar, BorderLayout.NORTH);

        // Table
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Actions
        JPanel actionsPanel = createActionsPanel();
        add(actionsPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_HEADER);
        header.setBorder(new EmptyBorder(15, 25, 15, 25));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);

        JLabel lblIcon = new JLabel("📦");
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        lblIcon.setForeground(Color.WHITE);
        leftPanel.add(lblIcon);

        JLabel lblTitle = new JLabel("Gestion des Produits");
        lblTitle.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        leftPanel.add(lblTitle);

        header.add(leftPanel, BorderLayout.WEST);

        JButton btnClose = createIconButton("×", Color.WHITE, 32);
        btnClose.setBackground(new Color(255, 255, 255, 20));
        btnClose.addActionListener(e -> dispose());
        header.add(btnClose, BorderLayout.EAST);

        return header;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        toolbar.setBackground(BG_SECONDARY);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(12, 20, 12, 20)));

        // Recherche
        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 12, 8, 12)));
        txtSearch.putClientProperty("JTextField.placeholderText", "Rechercher un produit...");
        toolbar.add(txtSearch);

        // Espaceur
        toolbar.add(Box.createHorizontalStrut(10));

        // Catégorie
        cmbCategorie = new JComboBox<>(new String[]{"Toutes", "Informatique", "Accessoires", "Mobilier"});
        cmbCategorie.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbCategorie.setBackground(Color.WHITE);
        cmbCategorie.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        cmbCategorie.setPreferredSize(new Dimension(150, 36));
        toolbar.add(cmbCategorie);

        // Espaceur
        toolbar.add(Box.createHorizontalStrut(20));

        // Boutons
        JButton btnSearch = createOutlinedButton("Rechercher", ACCENT);
        btnSearch.addActionListener(e -> loadProduits());
        toolbar.add(btnSearch);

        toolbar.add(Box.createHorizontalStrut(10));

        JButton btnAdd = createFilledButton("Ajouter", SUCCESS);
        btnAdd.addActionListener(e -> ajouterProduit());
        toolbar.add(btnAdd);

        toolbar.add(Box.createHorizontalStrut(10));

        JButton btnRefresh = createIconButton("↻", TEXT_SECONDARY, 32);
        btnRefresh.setToolTipText("Actualiser");
        btnRefresh.setBackground(new Color(113, 128, 150, 20));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbCategorie.setSelectedIndex(0);
            loadProduits();
        });
        toolbar.add(btnRefresh);

        return toolbar;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] columns = {"ID", "Nom", "Catégorie", "Prix", "Stock", "Statut", "Fournisseur"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(49, 130, 206, 15));
        table.setSelectionForeground(TEXT_PRIMARY);
        
        // En-tête du tableau
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        header.setBackground(new Color(247, 250, 252));
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        header.setPreferredSize(new Dimension(header.getWidth(), 45));

        // Renderer pour la colonne Statut
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value.toString();
                if (status.contains("🔴")) {
                    c.setForeground(DANGER);
                } else if (status.contains("🟠")) {
                    c.setForeground(WARNING);
                } else {
                    c.setForeground(SUCCESS);
                }
                setFont(new Font("Segoe UI Semibold", Font.BOLD, 11));
                setHorizontalAlignment(CENTER);
                return c;
            }
        });

        // Renderer pour les cellules
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 250, 252));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setForeground(TEXT_PRIMARY);
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(15, 0, 15, 0)));

        btnEdit = createOutlinedButton("Modifier", WARNING);
        btnEdit.addActionListener(e -> modifierProduit());
        
        btnDelete = createOutlinedButton("Supprimer", DANGER);
        btnDelete.addActionListener(e -> supprimerProduit());

        if (currentUser.isEmployee()) {
            btnEdit.setEnabled(false);
            btnEdit.setToolTipText("Réservé aux administrateurs");
            btnDelete.setEnabled(false);
            btnDelete.setToolTipText("Réservé aux administrateurs");
        }

        panel.add(btnEdit);
        panel.add(btnDelete);

        return panel;
    }

    private void loadProduits() {
        tableModel.setRowCount(0);
        SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                StringBuilder query = new StringBuilder(
                        "SELECT p.id_produit, p.nom, p.categorie, p.prix_unitaire, p.stock, " +
                        "f.nom as fournisseur " +
                        "FROM Produit p " +
                        "LEFT JOIN Fournisseur f ON p.id_fournisseur = f.id_fournisseur " +
                        "WHERE 1=1");

                String search = txtSearch.getText().trim();
                if (!search.isEmpty()) {
                    query.append(" AND LOWER(p.nom) LIKE LOWER(?)");
                }
                String categorie = (String) cmbCategorie.getSelectedItem();
                if (!"Toutes".equals(categorie)) {
                    query.append(" AND p.categorie = ?");
                }
                query.append(" ORDER BY p.nom");

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(query.toString())) {

                    int paramIndex = 1;
                    if (!search.isEmpty()) {
                        ps.setString(paramIndex++, "%" + search + "%");
                    }
                    if (!"Toutes".equals(categorie)) {
                        ps.setString(paramIndex, categorie);
                    }

                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        int id = rs.getInt("id_produit");
                        String nom = rs.getString("nom");
                        String cat = rs.getString("categorie");
                        double prix = rs.getDouble("prix_unitaire");
                        int stock = rs.getInt("stock");
                        String fournisseur = rs.getString("fournisseur");
                        String statut = getStockStatus(stock);
                        publish(new Object[]{id, nom, cat, String.format("%.2f €", prix), stock, statut, fournisseur});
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

    private String getStockStatus(int stock) {
        if (stock == 0) {
            return "🔴 Rupture";
        } else if (stock < 10) {
            return "🟠 Faible";
        } else if (stock < 30) {
            return "🟡 Normal";
        } else {
            return "🟢 Bon";
        }
    }

    private void ajouterProduit() {
        JDialog dialog = new JDialog(this, "Ajouter un produit", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_PRIMARY);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 15));
        formPanel.setBackground(BG_SECONDARY);

        JTextField txtNom = new JTextField();
        JComboBox<String> cmbCat = new JComboBox<>(new String[]{"Informatique", "Accessoires", "Mobilier"});
        JTextField txtPrix = new JTextField();
        JTextField txtStock = new JTextField();
        JComboBox<Integer> cmbFournisseur = new JComboBox<>();

        // Styliser les champs
        for (Component comp : new Component[]{txtNom, txtPrix, txtStock, cmbCat, cmbFournisseur}) {
            if (comp instanceof JTextField) {
                ((JTextField) comp).setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        new EmptyBorder(8, 12, 8, 12)));
            } else if (comp instanceof JComboBox) {
                ((JComboBox<?>) comp).setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
            }
        }

        // Charger les fournisseurs
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id_fournisseur, nom FROM Fournisseur ORDER BY nom")) {
            while (rs.next()) {
                cmbFournisseur.addItem(rs.getInt("id_fournisseur"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        formPanel.add(createFormLabel("Nom:"));
        formPanel.add(txtNom);
        formPanel.add(createFormLabel("Catégorie:"));
        formPanel.add(cmbCat);
        formPanel.add(createFormLabel("Prix (€):"));
        formPanel.add(txtPrix);
        formPanel.add(createFormLabel("Stock:"));
        formPanel.add(txtStock);
        formPanel.add(createFormLabel("Fournisseur ID:"));
        formPanel.add(cmbFournisseur);

        panel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JButton btnCancel = createOutlinedButton("Annuler", TEXT_SECONDARY);
        btnCancel.addActionListener(e -> dialog.dispose());
        buttonPanel.add(btnCancel);

        JButton btnSave = createFilledButton("Enregistrer", SUCCESS);
        btnSave.addActionListener(e -> {
            try {
                String nom = txtNom.getText().trim();
                if (nom.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Le nom est requis");
                    return;
                }
                
                String categorie = (String) cmbCat.getSelectedItem();
                double prix = Double.parseDouble(txtPrix.getText());
                int stock = Integer.parseInt(txtStock.getText());
                int fournisseur = (Integer) cmbFournisseur.getSelectedItem();

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "INSERT INTO Produit (id_produit, nom, categorie, prix_unitaire, stock, id_fournisseur) " +
                             "VALUES (seq_produit.NEXTVAL, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, nom);
                    ps.setString(2, categorie);
                    ps.setDouble(3, prix);
                    ps.setInt(4, stock);
                    ps.setInt(5, fournisseur);
                    ps.executeUpdate();
                    dialog.dispose();
                    loadProduits();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Prix et stock doivent être des nombres valides");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage());
            }
        });
        buttonPanel.add(btnSave);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void modifierProduit() {
        if (currentUser.isEmployee()) {
            JOptionPane.showMessageDialog(this, 
                "Modification non autorisée\nSeuls les administrateurs peuvent modifier les produits",
                "Permission refusée", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit");
            return;
        }
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);

        JDialog dialog = new JDialog(this, "Modifier le produit", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_PRIMARY);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        formPanel.setBackground(BG_SECONDARY);

        JTextField txtNom = new JTextField();
        JComboBox<String> cmbCat = new JComboBox<>(new String[]{"Informatique", "Accessoires", "Mobilier"});
        JTextField txtPrix = new JTextField();
        JTextField txtStock = new JTextField();

        // Styliser les champs
        for (Component comp : new Component[]{txtNom, txtPrix, txtStock, cmbCat}) {
            if (comp instanceof JTextField) {
                ((JTextField) comp).setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        new EmptyBorder(8, 12, 8, 12)));
            } else if (comp instanceof JComboBox) {
                ((JComboBox<?>) comp).setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
            }
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT nom, categorie, prix_unitaire, stock FROM Produit WHERE id_produit = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtNom.setText(rs.getString("nom"));
                cmbCat.setSelectedItem(rs.getString("categorie"));
                txtPrix.setText(String.valueOf(rs.getDouble("prix_unitaire")));
                txtStock.setText(String.valueOf(rs.getInt("stock")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        formPanel.add(createFormLabel("Nom:"));
        formPanel.add(txtNom);
        formPanel.add(createFormLabel("Catégorie:"));
        formPanel.add(cmbCat);
        formPanel.add(createFormLabel("Prix (€):"));
        formPanel.add(txtPrix);
        formPanel.add(createFormLabel("Stock:"));
        formPanel.add(txtStock);

        panel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JButton btnCancel = createOutlinedButton("Annuler", TEXT_SECONDARY);
        btnCancel.addActionListener(e -> dialog.dispose());
        buttonPanel.add(btnCancel);

        JButton btnSave = createFilledButton("Enregistrer", SUCCESS);
        btnSave.addActionListener(e -> {
            try {
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "UPDATE Produit SET nom=?, categorie=?, prix_unitaire=?, stock=? WHERE id_produit=?")) {
                    ps.setString(1, txtNom.getText());
                    ps.setString(2, (String) cmbCat.getSelectedItem());
                    ps.setDouble(3, Double.parseDouble(txtPrix.getText()));
                    ps.setInt(4, Integer.parseInt(txtStock.getText()));
                    ps.setInt(5, id);
                    ps.executeUpdate();
                    dialog.dispose();
                    loadProduits();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage());
            }
        });
        buttonPanel.add(btnSave);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void supprimerProduit() {
        if (currentUser.isEmployee()) {
            JOptionPane.showMessageDialog(this, 
                "Suppression non autorisée\nSeuls les administrateurs peuvent supprimer les produits",
                "Permission refusée", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit");
            return;
        }
        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        String nom = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Supprimer le produit '" + nom + "' ?",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM Produit WHERE id_produit = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadProduits();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JButton createFilledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 38));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(
                    Math.min(color.getRed() + 15, 255),
                    Math.min(color.getGreen() + 15, 255),
                    Math.min(color.getBlue() + 15, 255)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });
        
        return btn;
    }

    private JButton createOutlinedButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        btn.setBackground(Color.WHITE);
        btn.setForeground(color);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                new EmptyBorder(8, 20, 8, 20)));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 10));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(Color.WHITE);
            }
        });
        
        return btn;
    }

    private JButton createIconButton(String icon, Color color, int size) {
        JButton btn = new JButton(icon);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
        btn.setForeground(color);
        btn.setBorder(BorderFactory.createLineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40), 1));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(size, size));
        
        return btn;
    }
}