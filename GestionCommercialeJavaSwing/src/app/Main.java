package app;

import auth.LoginFrame;
import db.DBConnection;
import javax.swing.*;

public class Main {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Impossible de charger le Look & Feel: " + e.getMessage());
        }

        System.out.println("🔌 Test de connexion à la base de données...");
        if (DBConnection.testConnection()) {
            System.out.println("✅ Connexion réussie!");
            SwingUtilities.invokeLater(() -> {
                System.out.println("🚀 Démarrage de l'application...");
                new LoginFrame();
            });
        } else {
            System.err.println("❌ ERREUR: Impossible de se connecter à la base de données!");
            JOptionPane.showMessageDialog(
                    null,
                    "Impossible de se connecter à la base de données.\n" +
                    "Vérifiez que Oracle est lancé et que les paramètres sont corrects.",
                    "Erreur de connexion",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}