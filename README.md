# Gestion des ventes d'un centre de commerce

Application desktop Java (Swing + JDBC/MySQL) pour gérer les produits, les catégories, les clients et les ventes, avec mise à jour automatique du stock et bilan mensuel.

Projet ING3 – Programmation orientée objet (Java) & GUI – Mini-projet section 2.

## 1. Prérequis

| Outil | Version | Vérification |
|---|---|---|
| JDK | 21 ou plus (le `pom.xml` cible Java 21) | `java -version` |
| Maven | 3.8 ou plus | `mvn -version` |
| MySQL Server | 8.x (5.7 non recommandé : les contraintes `CHECK` y sont ignorées) | `mysql --version` |

Une connexion Internet est nécessaire au premier build pour que Maven télécharge les dépendances (MySQL Connector/J et FlatLaf).

## 2. Créer la base de données

Démarrer MySQL, puis exécuter le script `schema.sql` à la racine du projet :

```bash
mysql -u root -p < schema.sql
```

Alternative : ouvrir `schema.sql` dans MySQL Workbench et l'exécuter en entier (éclair ⚡).

Le script crée la base `gestion_ventes`, les 6 tables (`utilisateur`, `categorie`, `produit`, `client`, `vente`, `ligne_vente`) et des données de démonstration :

- un utilisateur `admin` ;
- deux catégories (Informatique, Électroménager) ;
- un client (Karim Benali).

Aucun produit n'est créé : il faudra en ajouter un depuis l'application avant de faire une vente.

## 3. Configurer la connexion MySQL

Par défaut, l'application se connecte à :

| Paramètre | Valeur par défaut |
|---|---|
| URL | `jdbc:mysql://localhost:3306/gestion_ventes?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| Utilisateur | `root` |
| Mot de passe | `root` |

Si votre MySQL utilise un autre mot de passe, définissez les variables d'environnement **avant** de lancer l'application (pas besoin de recompiler) :

**macOS / Linux**

```bash
export DB_USER=root
export DB_PASSWORD=votre_mot_de_passe
# optionnel : export DB_URL="jdbc:mysql://localhost:3306/gestion_ventes?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
```

**Windows (PowerShell)**

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "votre_mot_de_passe"
```

Test rapide de la connexion (optionnel) : exécuter la méthode `main` de `config/DatabaseConnection.java` ; elle affiche `Connexion MySQL réussie : gestion_ventes`.

## 4. Lancer l'application

Depuis la racine du projet (le dossier qui contient `pom.xml`) :

```bash
mvn clean compile exec:java
```

Depuis un IDE (IntelliJ, Eclipse, VS Code) : importer le projet comme projet Maven, laisser l'IDE télécharger les dépendances, puis exécuter la classe `com.centrecommerce.Main`.

Si la base est inaccessible, une fenêtre « Erreur de connexion » s'affiche avec le message de MySQL.

## 5. Compte de démonstration

| Login | Mot de passe |
|---|---|
| `admin` | `admin123` |

Les mots de passe sont stockés hachés (SHA-256) dans la table `utilisateur`.

## 6. Scénario de démonstration conseillé

1. Se connecter avec `admin` / `admin123`.
2. **Catégories** : vérifier les catégories existantes (ou en ajouter une).
3. **Produits** : ajouter 2 ou 3 produits avec un stock (par exemple 10 unités chacun).
4. **Clients** : vérifier ou ajouter un client.
5. **Ventes** : créer une vente avec plusieurs produits et valider ; constater que le stock diminue dans l'écran Produits.
6. Tenter une vente avec une quantité supérieure au stock : elle est refusée et rien n'est enregistré.
7. **Bilan mensuel** : choisir le mois en cours pour afficher le nombre de ventes, le chiffre d'affaires et les produits les plus vendus.

## 7. Structure du projet

```
src/main/java/com/centrecommerce/
├── Main.java            Point d'entrée (thème FlatLaf, test de connexion, fenêtre de login)
├── config/              DatabaseConnection (singleton JDBC)
├── model/               Produit, Categorie, Client, Vente, LigneVente, Utilisateur, BilanMensuel
├── dao/                 Accès MySQL (requêtes préparées)
├── service/             VenteService (règles métier de la vente)
├── ui/                  Écrans Swing (login, tableau de bord, produits, catégories, clients, ventes, bilan)
└── util/                PasswordUtil (hachage SHA-256)
schema.sql               Création de la base et données de démonstration
pom.xml                  Configuration Maven (Java 21, MySQL Connector/J, FlatLaf)
```

## 8. Dépannage

| Problème | Cause probable et solution |
|---|---|
| `Communications link failure` ou « Impossible de se connecter à MySQL » | MySQL n'est pas démarré, ou le port n'est pas 3306 : vérifier le service et `DB_URL`. |
| `Access denied for user 'root'` | Mauvais mot de passe : définir `DB_USER` et `DB_PASSWORD`. |
| `Unknown database 'gestion_ventes'` | `schema.sql` n'a pas été exécuté (étape 2). |
| `release version 21 not supported` ou erreur de compilation | JDK trop ancien : installer un JDK 21 et vérifier `JAVA_HOME`. |
| Dépendances introuvables | Pas d'accès Internet au premier build, ou dépôt Maven bloqué : relancer `mvn clean compile` une fois connecté. |
| « Aucun produit disponible en stock » dans l'écran Ventes | Aucun produit n'a un stock supérieur à 0 : en ajouter un dans l'écran Produits. |
| Impossible de supprimer un produit ou une catégorie | Normal : l'élément est déjà utilisé (vente ou produit associé), la base le protège (`ON DELETE RESTRICT`). |