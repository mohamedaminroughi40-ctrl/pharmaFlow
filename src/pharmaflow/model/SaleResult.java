package pharmaflow.model;

import java.util.List;

/** Resultat d'une vente enregistree : numero + alertes de stock faible eventuelles. */
public record SaleResult(int idVente, List<String> alertes) { }
