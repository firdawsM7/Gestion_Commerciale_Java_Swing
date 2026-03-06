# 🏪 Système de Gestion Commerciale

> Application desktop Java Swing connectée à Oracle DB pour la gestion complète d'une activité commerciale — clients, produits, commandes et facturation automatique.

---

## 📋 Table des Matières

- [Aperçu](#aperçu)
- [Fonctionnalités](#fonctionnalités)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Prérequis](#prérequis)
- [Installation & Lancement](#installation--lancement)
- [Structure du Projet](#structure-du-projet)
- [Base de Données](#base-de-données)
- [Captures d'écran](#captures-décran)
- [Auteur](#auteur)

---

## 📌 Aperçu

Application desktop développée en **Java Swing** avec une base de données **Oracle** (PL/SQL), permettant à une entreprise de gérer l'ensemble de son activité commerciale : catalogue produits, portefeuille clients, traitement des commandes et génération automatique de factures HTML.

Le système intègre un **contrôle d'accès par rôles (RBAC)** avec deux profils distincts : Administrateur et Employé.

---

## ✨ Fonctionnalités

### 🔐 Authentification & Sécurité
- Connexion sécurisée avec gestion de session utilisateur
- Contrôle d'accès basé sur les rôles : **ADMIN** / **EMPLOYE**
- Déconnexion et invalidation de session

### 📊 Dashboard
- Vue d'ensemble en temps réel : nombre de clients, produits, commandes et chiffre d'affaires
- Système d'alertes automatiques (ex : stock faible)
- Statistiques dynamiques chargées depuis Oracle DB

### 👥 Gestion des Clients
- Ajout, modification et suppression de clients
- Recherche et filtrage par statut
- Affichage tabulaire avec pagination

### 📦 Gestion des Produits
- Catalogue produits avec gestion du stock
- Alertes visuelles sur les niveaux de stock (WARNING / DANGER)
- Interface couleur codée (vert / orange / rouge) selon disponibilité

### 🛒 Gestion des Commandes
- Création de commandes avec sélection client + panier produits
- Calcul automatique du montant total
- Historique complet des commandes avec statuts

### 🧾 Facturation Automatique
- Génération automatique de factures au format **HTML**
- Rapports clients et rapports de stock exportables
- Mise en page professionnelle prête à imprimer

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────┐
│              Interface Swing            │
│  LoginFrame → DashboardFrame            │
│       ├── ClientFrame                   │
│       ├── ProduitFrame                  │
│       ├── CommandeFrame                 │
│       └── GestionCommandesFrame         │
├─────────────────────────────────────────┤
│           Couche Données                │
│         DBConnection (JDBC)             │
├─────────────────────────────────────────┤
│          Oracle DB (PL/SQL)             │
│  Tables: Client, Produit, Commande,     │
│          LigneCommande, Utilisateur     │
└─────────────────────────────────────────┘
```

Conception **3 couches** : Présentation (Swing) → Logique métier → Données (Oracle JDBC).

---

## 🛠️ Technologies

| Couche | Technologie |
|---|---|
| Langage | Java 17+ |
| Interface graphique | Java Swing |
| Base de données | Oracle DB (ORCLPDB) |
| Driver JDBC | oracle.jdbc.driver.OracleDriver |
| Requêtes | SQL / PL/SQL |
| Rapports | HTML auto-généré |
| Build | Eclipse IDE (Java Module System) |

---

## ✅ Prérequis

- **JDK 17** ou supérieur
- **Oracle Database** (instance `ORCLPDB` sur `localhost:1521`)
- **Driver JDBC Oracle** (`ojdbc8.jar` ou supérieur) dans le classpath
- Eclipse IDE (recommandé) ou tout IDE Java compatible avec Java Modules

---

## 🚀 Installation & Lancement

### 1. Cloner le projet

```bash
git clone https://github.com/votre-username/GestionCommercialeJavaSwing.git
cd GestionCommercialeJavaSwing
```

### 2. Configurer la base de données

Créer un utilisateur Oracle et exécuter le script de création des tables :

```sql
-- Connexion en tant que SYSDBA
CREATE USER projet IDENTIFIED BY 1234;
GRANT CONNECT, RESOURCE TO projet;

-- Puis exécuter le script SQL fourni (voir section Base de Données)
```

> ⚠️ Les paramètres de connexion sont définis dans `src/db/DBConnection.java` :
> ```java
> URL  = "jdbc:oracle:thin:@localhost:1521/ORCLPDB"
> USER = "projet"
> PWD  = "1234"
> ```

### 3. Ajouter le driver JDBC

Placer `ojdbc8.jar` dans le classpath du projet Eclipse :
`Project Properties → Java Build Path → Libraries → Add External JAR`

### 4. Lancer l'application

Exécuter la classe principale :

```
src/app/Main.java
```

L'application teste automatiquement la connexion Oracle au démarrage. Si la connexion échoue, un message d'erreur s'affiche et l'application s'arrête.

---

## 📁 Structure du Projet

```
GestionCommercialeJavaSwing/
├── src/
│   ├── app/
│   │   └── Main.java                  # Point d'entrée
│   ├── auth/
│   │   ├── LoginFrame.java            # Interface de connexion
│   │   └── User.java                  # Modèle utilisateur + session
│   ├── dashboard/
│   │   ├── DashboardFrame.java        # Tableau de bord principal
│   │   └── StatCard.java              # Composant carte statistique
│   ├── client/
│   │   └── ClientFrame.java           # CRUD clients
│   ├── produit/
│   │   └── ProduitFrame.java          # CRUD produits + gestion stock
│   ├── commande/
│   │   ├── CommandeFrame.java         # Création de commandes
│   │   └── GestionCommandesFrame.java # Historique & suivi commandes
│   ├── report/
│   │   └── PDFGenerator.java          # Génération factures HTML
│   ├── db/
│   │   └── DBConnection.java          # Connexion JDBC Oracle
│   ├── utils/
│   │   ├── ColorUtils.java            # Palette de couleurs globale
│   │   └── ModernScrollBarUI.java     # Scrollbar personnalisée
│   └── module-info.java
├── bin/                               # Fichiers compilés (.class)
├── facture_1.html                     # Exemple de facture générée
├── rapport_clients_*.html             # Exemple de rapport clients
└── rapport_stock_*.html               # Exemple de rapport stock
```

---

## 🗄️ Base de Données

### Tables principales

```sql
-- Utilisateurs
CREATE TABLE Utilisateur (
    id_user     NUMBER PRIMARY KEY,
    username    VARCHAR2(50) UNIQUE NOT NULL,
    password    VARCHAR2(100) NOT NULL,
    role        VARCHAR2(20) CHECK (role IN ('ADMIN', 'EMPLOYE')),
    nom         VARCHAR2(100),
    prenom      VARCHAR2(100)
);

-- Clients
CREATE TABLE Client (
    id_client   NUMBER PRIMARY KEY,
    nom         VARCHAR2(100),
    prenom      VARCHAR2(100),
    adresse     VARCHAR2(200),
    email       VARCHAR2(100),
    statut      VARCHAR2(20)
);

-- Produits
CREATE TABLE Produit (
    id_produit  NUMBER PRIMARY KEY,
    nom         VARCHAR2(100),
    prix        NUMBER(10,2),
    stock       NUMBER
);

-- Commandes
CREATE TABLE Commande (
    id_commande     NUMBER PRIMARY KEY,
    id_client       NUMBER REFERENCES Client(id_client),
    date_commande   DATE DEFAULT SYSDATE,
    montant_total   NUMBER(10,2),
    statut          VARCHAR2(30)
);

-- Lignes de commande
CREATE TABLE LigneCommande (
    id_ligne        NUMBER PRIMARY KEY,
    id_commande     NUMBER REFERENCES Commande(id_commande),
    id_produit      NUMBER REFERENCES Produit(id_produit),
    quantite        NUMBER,
    prix_unitaire   NUMBER(10,2)
);
```

---


**Firdaws Masrour**  
Élève-Ingénieure — IA & Confiance Numérique, ENSAF Fès  
[LinkedIn](#) · [GitHub](#) · [Portfolio](#)
