package utils;

import java.awt.Color;

public class ColorUtils {
    // Palette luxe moderne - Tons or et bleu profond
    public static final Color PRIMARY = new Color(21, 101, 192);       // Bleu profond luxe
    public static final Color SECONDARY = new Color(183, 148, 62);     // Or
    public static final Color ACCENT = new Color(144, 202, 249);       // Bleu clair
    public static final Color SUCCESS = new Color(56, 142, 60);        // Vert luxe
    public static final Color WARNING = new Color(245, 124, 0);        // Orange luxe
    public static final Color DANGER = new Color(211, 47, 47);         // Rouge luxe
    public static final Color INFO = new Color(2, 136, 209);           // Cyan luxe
    
    // Couleurs de fond
    public static final Color BG_DARK = new Color(18, 18, 30);         // Fond sombre luxe
    public static final Color BG_LIGHT = new Color(245, 247, 250);     // Fond clair
    public static final Color BG_CARD = new Color(255, 255, 255);      // Blanc pur
    public static final Color BG_HOVER = new Color(248, 249, 252);     // Survol
    
    // Bordures
    public static final Color BORDER = new Color(224, 224, 224);
    public static final Color BORDER_LIGHT = new Color(240, 240, 240);
    public static final Color BORDER_DARK = new Color(200, 200, 200);
    
    // Textes
    public static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    public static final Color TEXT_SECONDARY = new Color(97, 97, 97);
    public static final Color TEXT_LIGHT = new Color(158, 158, 158);
    public static final Color TEXT_WHITE = Color.WHITE;
    
    // Ombre
    public static final Color SHADOW = new Color(0, 0, 0, 0.1f);
    
    // Dégradés
    public static Color getGradientStart() {
        return new Color(21, 101, 192);
    }
    
    public static Color getGradientEnd() {
        return new Color(2, 136, 209);
    }
    
    // Méthodes utilitaires
    public static Color getStockColor(int stock, int seuil) {
        if (stock == 0) return DANGER;
        if (stock < seuil) return WARNING;
        return SUCCESS;
    }

    public static String getStockStatus(int stock, int seuil) {
        if (stock == 0) return "🔴 Rupture";
        if (stock < seuil) return "🟠 Faible";
        return "🟢 Disponible";
    }
    
    // Style des boutons
    public static javax.swing.border.Border getButtonBorder() {
        return javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER, 1),
            javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16)
        );
    }
    
    public static javax.swing.border.Border getModernBorder() {
        return javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
            javax.swing.BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );
    }
}