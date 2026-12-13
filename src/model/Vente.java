package pharmaflow.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record Vente(int id, LocalDateTime date, BigDecimal montant,
                    String pharmacien, String client, List<LigneVente> lignes) { }
