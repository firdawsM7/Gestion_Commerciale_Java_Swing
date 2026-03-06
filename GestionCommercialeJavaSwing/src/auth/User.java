package auth;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private static User currentUser = null;
    
    private int id;
    private String username;
    private String role;
    private String nom;
    private String prenom;
    
    // Constructeur avec 5 paramètres
    public User(int id, String username, String role, String nom, String prenom) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.nom = nom;
        this.prenom = prenom;
    }
    
    // Getters
    public int getId() {
        return id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getRole() {
        return role;
    }
    
    public String getNom() {
        return nom;
    }
    
    public String getPrenom() {
        return prenom;
    }
    
    // Méthodes de gestion de l'utilisateur courant
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static void setCurrentUser(User user) {
        currentUser = user;
    }
    
    public static void logout() {
        currentUser = null;
    }
    
    // Méthodes utilitaires
    public String getFullName() {
        return prenom + " " + nom;
    }
    
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
    
    public boolean isEmployee() {
        return "EMPLOYE".equals(role);
    }
    
    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role='" + role + 
               "', nom='" + nom + "', prenom='" + prenom + "'}";
    }
}