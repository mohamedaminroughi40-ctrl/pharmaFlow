package pharmaflow.model;

/** Entite Pharmacien du MCD. */
public class Pharmacien {
    private final int id;
    private final String nom;
    private final String prenom;
    private final String login;

    public Pharmacien(int id, String nom, String prenom, String login) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getLogin() { return login; }

    public String getNomComplet() { return prenom + " " + nom; }
}
