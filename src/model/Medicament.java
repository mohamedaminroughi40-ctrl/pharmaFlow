package pharmaflow.model;

import java.math.BigDecimal;

/** Medicament avec sa quantite totale en stock et sa categorie. */
public record Medicament(int id, String nom, String desc, BigDecimal prix,
                         int seuil, int quantite, String categorie) {
    /** RG-17 : stock faible si la quantite est inferieure au seuil minimal. */
    public boolean isStockFaible() { return quantite < seuil; }
}
