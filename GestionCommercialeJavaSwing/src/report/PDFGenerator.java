package report;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import db.DBConnection;

public class PDFGenerator {

    public static void genererFacture(int idCommande, String filename) {
        try (Connection conn = DBConnection.getConnection();
             FileWriter fw = new FileWriter(filename);
             PrintWriter out = new PrintWriter(fw)) {

            out.println("<!DOCTYPE html>");
            out.println("<html><head><meta charset='UTF-8'>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; }");
            out.println("h1 { color: #3b82f6; }");
            out.println("table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
            out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            out.println("th { background-color: #3b82f6; color: white; }");
            out.println(".total { font-size: 20px; font-weight: bold; text-align: right; }");
            out.println("</style></head><body>");

            PreparedStatement psCmd = conn.prepareStatement(
                    "SELECT c.id_commande, c.date_commande, c.montant_total, " +
                    "cl.nom, cl.prenom, cl.adresse, cl.email " +
                    "FROM Commande c " +
                    "JOIN Client cl ON c.id_client = cl.id_client " +
                    "WHERE c.id_commande = ?");
            psCmd.setInt(1, idCommande);
            ResultSet rsCmd = psCmd.executeQuery();

            if (rsCmd.next()) {
                out.println("<h1>🧾 FACTURE N° " + idCommande + "</h1>");
                out.println("<p><strong>Date:</strong> " + rsCmd.getDate("date_commande") + "</p>");
                out.println("<h2>Client</h2>");
                out.println("<p>" + rsCmd.getString("nom") + " " + rsCmd.getString("prenom") + "<br>");
                out.println(rsCmd.getString("adresse") + "<br>");
                out.println(rsCmd.getString("email") + "</p>");

                out.println("<h2>Détails de la commande</h2>");
                out.println("<table>");
                out.println("<tr><th>Produit</th><th>Prix Unitaire</th><th>Quantité</th><th>Total</th></tr>");

                PreparedStatement psDetail = conn.prepareStatement(
                        "SELECT p.nom, cd.prix_unitaire, cd.quantite " +
                        "FROM Commande_Detail cd " +
                        "JOIN Produit p ON cd.id_produit = p.id_produit " +
                        "WHERE cd.id_commande = ?");
                psDetail.setInt(1, idCommande);
                ResultSet rsDetail = psDetail.executeQuery();

                while (rsDetail.next()) {
                    String nom = rsDetail.getString("nom");
                    double prix = rsDetail.getDouble("prix_unitaire");
                    int qte = rsDetail.getInt("quantite");
                    double total = prix * qte;
                    out.printf("<tr><td>%s</td><td>%.2f €</td><td>%d</td><td>%.2f €</td></tr>%n", nom, prix, qte, total);
                }

                out.println("</table>");
                out.printf("<p class='total'>TOTAL: %.2f €</p>%n", rsCmd.getDouble("montant_total"));
            }

            out.println("</body></html>");
            System.out.println("✅ Facture générée: " + filename);

        } catch (Exception e) {
            System.err.println("❌ Erreur génération facture: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void genererRapportStock(String filename) {
        try (Connection conn = DBConnection.getConnection();
             FileWriter fw = new FileWriter(filename);
             PrintWriter out = new PrintWriter(fw)) {

            out.println("<!DOCTYPE html>");
            out.println("<html><head><meta charset='UTF-8'>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; }");
            out.println("h1 { color: #3b82f6; }");
            out.println("table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
            out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            out.println("th { background-color: #3b82f6; color: white; }");
            out.println(".faible { background-color: #fef3c7; }");
            out.println(".rupture { background-color: #fee2e2; }");
            out.println("</style></head><body>");

            out.println("<h1>📊 Rapport de Stock</h1>");
            out.println("<p><strong>Date:</strong> " + new java.util.Date() + "</p>");

            out.println("<table>");
            out.println("<tr><th>Produit</th><th>Catégorie</th><th>Stock</th><th>Statut</th></tr>");

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT nom, categorie, stock FROM Produit ORDER BY stock, nom");

            while (rs.next()) {
                String nom = rs.getString("nom");
                String cat = rs.getString("categorie");
                int stock = rs.getInt("stock");
                String cssClass = stock == 0 ? "rupture" : (stock < 10 ? "faible" : "");
                String statut = stock == 0 ? "🔴 RUPTURE" : (stock < 10 ? "🟠 FAIBLE" : "🟢 OK");
                out.printf("<tr class='%s'><td>%s</td><td>%s</td><td>%d</td><td>%s</td></tr>%n",
                        cssClass, nom, cat, stock, statut);
            }

            out.println("</table>");
            out.println("</body></html>");
            System.out.println("✅ Rapport stock généré: " + filename);

        } catch (Exception e) {
            System.err.println("❌ Erreur génération rapport stock: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void genererRapportVentes(String filename) {
        try (Connection conn = DBConnection.getConnection();
             FileWriter fw = new FileWriter(filename);
             PrintWriter out = new PrintWriter(fw)) {

            out.println("<!DOCTYPE html>");
            out.println("<html><head><meta charset='UTF-8'>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; }");
            out.println("h1 { color: #3b82f6; }");
            out.println("table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
            out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            out.println("th { background-color: #3b82f6; color: white; }");
            out.println(".total { font-size: 18px; font-weight: bold; text-align: right; color: #059669; }");
            out.println("</style></head><body>");

            out.println("<h1>💰 Rapport des Ventes</h1>");
            out.println("<p><strong>Date:</strong> " + new java.util.Date() + "</p>");

            out.println("<h2>Ventes Mensuelles</h2>");
            out.println("<table>");
            out.println("<tr><th>Mois</th><th>Nombre Commandes</th><th>Chiffre d'Affaires</th></tr>");

            String queryMois = "SELECT TO_CHAR(date_commande, 'MM/YYYY') as mois, " +
                              "COUNT(*) as nb_cmd, SUM(montant_total) as ca " +
                              "FROM Commande WHERE statut != 'ANNULEE' " +
                              "GROUP BY TO_CHAR(date_commande, 'MM/YYYY') " +
                              "ORDER BY TO_CHAR(date_commande, 'MM/YYYY') DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(queryMois);
            double totalCA = 0;
            while (rs.next()) {
                String mois = rs.getString("mois");
                int nbCmd = rs.getInt("nb_cmd");
                double ca = rs.getDouble("ca");
                totalCA += ca;
                out.printf("<tr><td>%s</td><td>%d</td><td>%.2f €</td></tr>%n", mois, nbCmd, ca);
            }
            out.printf("<tr class='total'><td colspan='2'>TOTAL</td><td>%.2f €</td></tr>%n", totalCA);
            out.println("</table>");

            out.println("<h2>Top 10 Produits</h2>");
            out.println("<table>");
            out.println("<tr><th>Produit</th><th>Quantité Vendue</th><th>Montant Total</th></tr>");

            String queryTop = "SELECT p.nom, SUM(cd.quantite) as qte, SUM(cd.prix_unitaire * cd.quantite) as montant " +
                             "FROM Commande_Detail cd " +
                             "JOIN Produit p ON cd.id_produit = p.id_produit " +
                             "JOIN Commande c ON cd.id_commande = c.id_commande " +
                             "WHERE c.statut != 'ANNULEE' " +
                             "GROUP BY p.nom " +
                             "ORDER BY qte DESC " +
                             "FETCH FIRST 10 ROWS ONLY";

            ResultSet rsTop = stmt.executeQuery(queryTop);
            while (rsTop.next()) {
                out.printf("<tr><td>%s</td><td>%d</td><td>%.2f €</td></tr>%n",
                        rsTop.getString("nom"), rsTop.getInt("qte"), rsTop.getDouble("montant"));
            }
            out.println("</table>");
            out.println("</body></html>");
            System.out.println("✅ Rapport ventes généré: " + filename);

        } catch (Exception e) {
            System.err.println("❌ Erreur génération rapport ventes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void genererRapportClients(String filename) {
        try (Connection conn = DBConnection.getConnection();
             FileWriter fw = new FileWriter(filename);
             PrintWriter out = new PrintWriter(fw)) {

            out.println("<!DOCTYPE html>");
            out.println("<html><head><meta charset='UTF-8'>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; }");
            out.println("h1 { color: #3b82f6; }");
            out.println("table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
            out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            out.println("th { background-color: #3b82f6; color: white; }");
            out.println(".actif { color: #059669; font-weight: bold; }");
            out.println(".inactif { color: #dc2626; font-weight: bold; }");
            out.println("</style></head><body>");

            out.println("<h1>👥 Rapport des Clients</h1>");
            out.println("<p><strong>Date:</strong> " + new java.util.Date() + "</p>");

            out.println("<table>");
            out.println("<tr><th>Client</th><th>Email</th><th>Téléphone</th><th>Date Inscription</th><th>Statut</th><th>Nb Commandes</th></tr>");

            String query = "SELECT c.nom, c.prenom, c.email, c.telephone, " +
                          "TO_CHAR(c.date_inscription, 'DD/MM/YYYY') as date_ins, " +
                          "c.actif, COUNT(cmd.id_commande) as nb_commandes " +
                          "FROM Client c " +
                          "LEFT JOIN Commande cmd ON c.id_client = cmd.id_client " +
                          "GROUP BY c.id_client, c.nom, c.prenom, c.email, c.telephone, c.date_inscription, c.actif " +
                          "ORDER BY c.nom, c.prenom";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            int totalClients = 0;
            int clientsActifs = 0;

            while (rs.next()) {
                String nom = rs.getString("nom") + " " + rs.getString("prenom");
                String email = rs.getString("email");
                String tel = rs.getString("telephone");
                String dateIns = rs.getString("date_ins");
                String actif = rs.getString("actif");
                int nbCmd = rs.getInt("nb_commandes");
                String statut = "O".equals(actif) ? "🟢 Actif" : "🔴 Inactif";
                String cssClass = "O".equals(actif) ? "actif" : "inactif";
                out.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td class='%s'>%s</td><td>%d</td></tr>%n",
                        nom, email, tel, dateIns, cssClass, statut, nbCmd);
                totalClients++;
                if ("O".equals(actif)) clientsActifs++;
            }
            out.println("</table>");
            out.printf("<p><strong>Total Clients:</strong> %d | <strong>Actifs:</strong> %d | <strong>Inactifs:</strong> %d</p>%n",
                    totalClients, clientsActifs, totalClients - clientsActifs);
            out.println("</body></html>");
            System.out.println("✅ Rapport clients généré: " + filename);

        } catch (Exception e) {
            System.err.println("❌ Erreur génération rapport clients: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        genererFacture(1, "facture_1.html");
        genererRapportStock("rapport_stock.html");
        genererRapportVentes("rapport_ventes.html");
        genererRapportClients("rapport_clients.html");
    }
}