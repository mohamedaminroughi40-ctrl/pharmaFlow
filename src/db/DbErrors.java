package pharmaflow.db;

import java.sql.SQLException;

/** Traduit les erreurs MySQL en messages comprehensibles. */
public final class DbErrors {

    private DbErrors() { }

    public static String message(SQLException e) {
        String state = e.getSQLState();
        if (state != null && state.startsWith("08")) {
            return "Connexion à la base de données impossible.";
        }
        switch (e.getErrorCode()) {
            case 1045:
                return "Nom d'utilisateur ou mot de passe MySQL incorrect.";
            case 1049:
                return "La base « pharmaflow » n'existe pas. Exécutez d'abord le script sql/pharmaflow.sql.";
            case 1451:
                return "Suppression impossible : cet élément est utilisé ailleurs "
                     + "(ventes, approvisionnements ou demandes en cours).";
            case 1452:
                return "Référence invalide. Vérifiez que le script SQL (stock principal et catégories) a bien été exécuté.";
            case 1062:
                return "Cette valeur existe déjà (par exemple : adresse email déjà utilisée).";
            case 1406:
                return "Un des textes saisis est trop long.";
            case 3819:
                return "Une valeur est refusée par la base de données (vérifiez les prix et les quantités).";
            default:
                return "Erreur de base de données : " + e.getMessage();
        }
    }
}
