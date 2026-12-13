# PharmaFlow - Application de gestion d'une pharmacie (Java Swing + JDBC + MySQL)

Application alignee sur le rapport PharmaFlow : dictionnaire de donnees, MLD, regles de gestion RG-01 a RG-22
et fonctionnalites F1 a F26.

## Fonctionnalites
- **Connexion / deconnexion** (login + mot de passe hache et sale) - RG-01, RG-02
- **Tableau de bord** : compteurs, chiffre d'affaires, medicaments en stock faible
- **Medicaments** (F3-F6) : ajouter, modifier, supprimer, rechercher (nom ou id) ; nom, description, prix > 0,
  seuil >= 0 et **une ou plusieurs categories** (Ctrl + clic) ; la quantite totale en stock est affichee,
  les medicaments en stock faible sont en rouge
- **Fournisseurs** (F7-F10) : tous les champs obligatoires, email unique ; un fournisseur deja utilise
  (approvisionnement ou demande en cours) ne peut pas etre supprime (RG-10)
- **Clients** (F11-F14) : nom, prenom et telephone obligatoires, email et adresse facultatifs ;
  un client ayant des achats ne peut pas etre supprime (RG-13)
- **Ventes** (F20-F26) : client obligatoire, medicaments et quantites, total automatique, verification du stock,
  stock diminue apres la vente, alerte sous le seuil, facture ; **Historique** en lecture seule
- **Stock** :
  - *Contenu des stocks* (F15, F16, F19) : liste des stocks, quantite de chaque medicament, etat (Normal / Faible / Rupture),
    ajustement d'une quantite (>= 0)
  - *Approvisionnement* (F17, F18) : **demande** de nouvelles quantites a un fournisseur, suivi des demandes en attente,
    **reception** (le stock augmente automatiquement) ou approvisionnement direct

## Structure
- `sql/pharmaflow.sql` : creation de la base (12 tables du MLD + `demander`), compte de test, stock principal, categories
- `src/pharmaflow/ui` : ecrans Swing  -  `dao` : acces JDBC (PreparedStatement)  -  `db` : connexion, transactions, erreurs
- `src/pharmaflow/model` : classes du modele  -  `util` : hachage des mots de passe
- `lib/` : y placer `mysql-connector-j-X.Y.Z.jar`

## Mise en route
1. Executer `sql/pharmaflow.sql` dans MySQL.
   Si une ancienne version de la base existe, la supprimer d'abord : `DROP DATABASE pharmaflow;`
2. Regler `USER` / `PASSWORD` dans `src/pharmaflow/db/DatabaseConnection.java`.
3. Mettre le jar du driver MySQL dans `lib/` et l'ajouter au classpath.
4. Lancer `pharmaflow.Main`.

En ligne de commande (Linux/macOS ; sous Windows remplacer `:` par `;`) :

    mkdir -p out
    javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
    java -cp "out:lib/*" pharmaflow.Main

Java 17 ou plus est requis.

## Compte de test
Utilisateur : `admin`   Mot de passe : `admin123`

## Choix de conception
- Les quantites ne se saisissent pas a la creation d'un medicament (RG-04) : elles se gerent dans l'onglet Stock
  (ajustement, reception d'une livraison). Un nouveau medicament commence a 0.
- Une vente retire les quantites des stocks dans l'ordre (stock 1, puis stock 2, ...) ; la disponibilite est
  verifiee sur le total de tous les stocks.
- `remplir` garde le cumul des quantites fournies par chaque fournisseur a chaque stock ;
  `garantir` est rempli automatiquement a la premiere livraison d'un medicament par un fournisseur.
- Le MCD ne stocke pas le prix dans `acheter` : le detail d'une ancienne vente utilise le prix actuel du medicament,
  alors que le montant total est enregistre au moment de la vente.
- Il n'y a pas d'ecran de creation de stock (non prevu dans F1-F26) : le script cree le "Stock principal".
  Un autre stock peut etre ajoute par une simple ligne `INSERT INTO stock ...` et apparait aussitot dans l'application.

## Ajouter un pharmacien
Generer le hash avec `PasswordUtil.hash("monMotDePasse")` et l'inserer dans `password_pharm`
(nom, prenom, login, telephone et email sont obligatoires).
