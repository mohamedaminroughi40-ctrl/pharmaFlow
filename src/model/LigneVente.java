package pharmaflow.model;

import java.math.BigDecimal;

/** Une ligne d'une vente (association "acheter"). */
public record LigneVente(int idMed, String nomMed, BigDecimal prix, int quantite) {
    public BigDecimal total() { return prix.multiply(BigDecimal.valueOf(quantite)); }
}
