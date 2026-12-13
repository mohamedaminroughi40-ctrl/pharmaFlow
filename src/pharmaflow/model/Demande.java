package pharmaflow.model;

/** Demande de nouvelles quantites d'un medicament a un fournisseur (association "demander"). */
public record Demande(int idFourn, String fournisseur, int idMed, String medicament, int quantite) { }
