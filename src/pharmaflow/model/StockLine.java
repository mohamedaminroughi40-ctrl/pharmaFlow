package pharmaflow.model;

/** Un medicament dans un stock : quantite dans ce stock, quantite totale et seuil minimal. */
public record StockLine(int idMed, String nom, int quantiteStock, int quantiteTotale, int seuil) {
    /** RG-17 : stock faible quand la quantite totale est inferieure au seuil minimal. */
    public boolean isFaible() { return quantiteTotale < seuil; }
}
