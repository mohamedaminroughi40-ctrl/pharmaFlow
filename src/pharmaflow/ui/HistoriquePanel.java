package pharmaflow.ui;

import pharmaflow.dao.VenteDAO;
import pharmaflow.model.LigneVente;
import pharmaflow.model.Vente;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Historique des ventes en lecture seule, avec le detail de chaque vente (F25). */
final class HistoriquePanel extends JPanel implements Refreshable {

    private final VenteDAO ventes = new VenteDAO();
    private final DefaultTableModel salesModel = readOnly("N°", "Date", "Client", "Pharmacien", "Montant (DH)");
    private final DefaultTableModel linesModel = readOnly("Médicament", "Prix (DH)", "Quantité", "Total (DH)");
    private final JTable salesTable = new JTable(salesModel);
    private final JTable linesTable = new JTable(linesModel);
    private Vente current;

    HistoriquePanel() {
        super(new BorderLayout(0, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        Ui.styleTable(salesTable);
        Ui.styleTable(linesTable);
        salesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        salesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetail();
        });

        JPanel detail = new JPanel(new BorderLayout(0, 8));
        detail.setOpaque(false);
        detail.setBorder(BorderFactory.createTitledBorder("Détail de la vente sélectionnée"));
        detail.add(new JScrollPane(linesTable), BorderLayout.CENTER);
        var invoice = Ui.button("Afficher la facture", true);
        invoice.addActionListener(e -> {
            if (current == null) Ui.info(this, "Sélectionnez d'abord une vente.");
            else Invoice.show(this, current);
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(invoice);
        detail.add(buttons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(salesTable), detail);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private static DefaultTableModel readOnly(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    @Override
    public void refresh() {
        Ui.attempt(this, () -> {
            salesModel.setRowCount(0);
            for (Vente v : ventes.list()) {
                salesModel.addRow(new Object[]{v.id(), v.date().format(Invoice.DATE), v.client(),
                        v.pharmacien(), v.montant()});
            }
            linesModel.setRowCount(0);
            current = null;
        });
    }

    private void showDetail() {
        int row = salesTable.getSelectedRow();
        if (row < 0) return;
        int id = (Integer) salesModel.getValueAt(row, 0);
        Ui.attempt(this, () -> {
            current = ventes.get(id);
            linesModel.setRowCount(0);
            for (LigneVente l : current.lignes()) {
                linesModel.addRow(new Object[]{l.nomMed(), l.prix(), l.quantite(), l.total()});
            }
        });
    }
}
