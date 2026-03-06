package dashboard;

import utils.ColorUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StatCard extends JPanel {
    private static final long serialVersionUID = 1L;

    private JLabel lblValue;
    private JLabel lblTitle;
    private Color color;

    public StatCard(String icon, String title, String value, Color color) {
        this.color = color;
        setBackground(ColorUtils.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorUtils.BORDER_LIGHT, 1),
                new EmptyBorder(25, 25, 25, 25)));
        setLayout(new BorderLayout(15, 15));
        setPreferredSize(new Dimension(250, 140));

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        lblIcon.setForeground(color);
        add(lblIcon, BorderLayout.WEST);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(5, 0, 0, 0));

        lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblValue.setForeground(ColorUtils.TEXT_PRIMARY);
        content.add(lblValue);

        content.add(Box.createVerticalStrut(8));

        lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(ColorUtils.TEXT_SECONDARY);
        content.add(lblTitle);

        add(content, BorderLayout.CENTER);

        // Ajouter un effet d'ombre
        setOpaque(true);
    }

    public void setValue(String value) {
        lblValue.setText(value);
    }

    public void setTitle(String title) {
        lblTitle.setText(title);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Ombre portée
        g2d.setColor(new Color(0, 0, 0, 10));
        g2d.fillRoundRect(1, 1, getWidth()-2, getHeight()-2, 15, 15);
        
        // Fond
        g2d.setColor(getBackground());
        g2d.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
        
        // Bordure colorée en haut
        g2d.setColor(color);
        g2d.fillRoundRect(0, 0, getWidth()-1, 4, 15, 15);
    }
}