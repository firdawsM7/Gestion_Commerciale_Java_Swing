package auth;

import db.DBConnection;
import dashboard.DashboardFrame;
import utils.ColorUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblMessage;
    private JButton btnLogin;

    public LoginFrame() {
        setTitle("🔐 Connexion - Système de Gestion");
        setSize(420, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        // Panel principal avec fond dégradé
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color startColor = ColorUtils.getGradientStart();
                Color endColor = ColorUtils.getGradientEnd();
                GradientPaint gradient = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());

        // Carte de connexion
        JPanel loginCard = new JPanel();
        loginCard.setBackground(ColorUtils.BG_CARD);
        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.SECONDARY, 2, true),
                new EmptyBorder(40, 35, 40, 35)));
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setPreferredSize(new Dimension(380, 480));

        // Logo/icône
        JLabel lblIcon = new JLabel("🔐");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(lblIcon);
        loginCard.add(Box.createVerticalStrut(15));

        // Titre
        JLabel lblTitle = new JLabel("SYSTÈME DE GESTION");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(ColorUtils.PRIMARY);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(lblTitle);
        loginCard.add(Box.createVerticalStrut(5));

        JLabel lblSubtitle = new JLabel("Accès sécurisé");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(ColorUtils.TEXT_SECONDARY);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(lblSubtitle);
        loginCard.add(Box.createVerticalStrut(30));

        // Champ nom d'utilisateur
        JPanel usernamePanel = new JPanel();
        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.Y_AXIS));
        usernamePanel.setBackground(ColorUtils.BG_CARD);
        usernamePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernamePanel.setMaximumSize(new Dimension(320, 70));

        JLabel lblUsername = new JLabel("Nom d'utilisateur");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsername.setForeground(ColorUtils.TEXT_SECONDARY);
        lblUsername.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernamePanel.add(lblUsername);
        usernamePanel.add(Box.createVerticalStrut(5));

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setMaximumSize(new Dimension(320, 40));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER, 1, true),
                new EmptyBorder(12, 15, 12, 15)));
        txtUsername.setHorizontalAlignment(JTextField.CENTER);
        usernamePanel.add(txtUsername);
        loginCard.add(usernamePanel);
        loginCard.add(Box.createVerticalStrut(20));

        // Champ mot de passe
        JPanel passwordPanel = new JPanel();
        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.Y_AXIS));
        passwordPanel.setBackground(ColorUtils.BG_CARD);
        passwordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordPanel.setMaximumSize(new Dimension(320, 70));

        JLabel lblPassword = new JLabel("Mot de passe");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassword.setForeground(ColorUtils.TEXT_SECONDARY);
        lblPassword.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordPanel.add(lblPassword);
        passwordPanel.add(Box.createVerticalStrut(5));

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setMaximumSize(new Dimension(320, 40));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER, 1, true),
                new EmptyBorder(12, 15, 12, 15)));
        txtPassword.setHorizontalAlignment(JTextField.CENTER);
        passwordPanel.add(txtPassword);
        loginCard.add(passwordPanel);
        loginCard.add(Box.createVerticalStrut(25));

        // Message d'erreur
        lblMessage = new JLabel(" ");
        lblMessage.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMessage.setForeground(ColorUtils.DANGER);
        lblMessage.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(lblMessage);
        loginCard.add(Box.createVerticalStrut(15));

        // Bouton de connexion
        btnLogin = createStyledButton("SE CONNECTER", ColorUtils.PRIMARY, 320);
        btnLogin.addActionListener(e -> login());
        loginCard.add(btnLogin);
        loginCard.add(Box.createVerticalStrut(20));

        // Entrée pour valider
        txtPassword.addActionListener(e -> login());

        mainPanel.add(loginCard);
        add(mainPanel);
    }

    private JButton createStyledButton(String text, Color color, int width) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                super.paintComponent(g);
            }
        };
        
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setMaximumSize(new Dimension(width, 48));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(0, 0, 0, 0));
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        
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

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("CONNEXION...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return authenticateUser(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        User.setCurrentUser(user);
                        dispose();
                        new DashboardFrame();
                    } else {
                        showError("Identifiants incorrects");
                    }
                } catch (Exception ex) {
                    showError("Erreur: " + ex.getMessage());
                }
                btnLogin.setEnabled(true);
                btnLogin.setText("SE CONNECTER");
            }
        };
        worker.execute();
    }

    private User authenticateUser(String username, String password) {
        String query = "SELECT id_utilisateur, username, role, nom, prenom " +
                      "FROM Utilisateur " +
                      "WHERE username = ? AND password = ? AND actif = 'O'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id_utilisateur"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("nom"),
                        rs.getString("prenom"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void showError(String message) {
        lblMessage.setText(message);
    }
}