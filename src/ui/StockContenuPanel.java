package pharmaflow.ui;

import pharmaflow.dao.StockDAO;
import pharmaflow.model.Stock;
import pharmaflow.model.StockLine;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Consultation des stocks et de leur contenu (F15, F19) et ajustement d'une quantite (F16). */
final class StockContenuPanel extends JPanel implements Refreshable {

    private final StockDAO dao = new StockDAO();

    private final JComboBox<Stock> stockBox = new JComboBox<>();
    private final JCheckBox lowOnly = new JCheckBox("Afficher uniquement le stock faible");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Médicament", "Quantité dans ce stock", "Quantité totale", "Seuil min.", "État"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 1000000, 1));
    private final List<StockLine> shown = new ArrayList<>();   // meme ordre que les lignes du tableau
    private boolean loading;

    StockContenuPanel() {
        super(new BorderLayout(0, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        Ui.render(stockBox, s -> s.label() + " - " + s.adresse());
        stockBox.addActionListener(e -> { if (!loading) reloadTable(); });
        lowOnly.setFont(Theme.LABEL);
        lowOnly.setOpaque(false);
        lowOnly.addActionListener(e -> reloadTable());

        Ui.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) qtySpinner.setValue(shown.get(row).quantiteStock());
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                boolean bad = !"Normal".equals(model.getValueAt(row, 5));
                c.setForeground(!selected && bad ? Theme.ERROR : Theme.TEXT);
                return c;
            }
        });

        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        north.setOpaque(false);
        north.add(Ui.label("Stock :"));
        north.add(stockBox);
        north.add(lowOnly);

        qtySpinner.setFont(Theme.FIELD);
        var adjust = Ui.button("Ajuster la quantité", true);
        adjust.addActionListener(e -> adjust());
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Ajuster la quantité du médicament sélectionné"));
        form.add(Ui.label("Nouvelle quantité dans ce stock :"));
        form.add(qtySpinner);
        form.add(adjust);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        Ui.attempt(this, () -> {
            loading = true;
            Stock previous = (Stock) stockBox.getSelectedItem();
            stockBox.removeAllItems();
            Stock toSelect = null;
            for (Stock s : dao.list()) {
                stockBox.addItem(s);
                if (previous != null && s.id() == previous.id()) toSelect = s;
            }
            if (toSelect != null) stockBox.setSelectedItem(toSelect);
            loading = false;
        });
        reloadTable();
    }

    private void reloadTable() {
        Stock stock = (Stock) stockBox.getSelectedItem();
        model.setRowCount(0);
        shown.clear();
        if (stock == null) return;
        Ui.attempt(this, () -> {
            for (StockLine l : dao.contents(stock.id())) {
                String state = l.quantiteTotale() == 0 ? "Rupture" : l.isFaible() ? "Faible" : "Normal";
                if (lowOnly.isSelected() && state.equals("Normal")) continue;
                shown.add(l);
                model.addRow(new Object[]{l.idMed(), l.nom(), l.quantiteStock(), l.quantiteTotale(), l.seuil(), state});
            }
        });
    }

    /** RG-15 : la nouvelle quantite reste >= 0 (garanti par le champ numerique et par la base). */
    private void adjust() {
        Stock stock = (Stock) stockBox.getSelectedItem();
        int row = table.getSelectedRow();
        if (stock == null || row < 0) {
            Ui.info(this, "Sélectionnez d'abord un médicament dans le tableau.");
            return;
        }
        StockLine line = shown.get(row);
        int qty = (Integer) qtySpinner.getValue();
        if (Ui.attempt(this, () -> dao.ajuster(stock.id(), line.idMed(), qty))) {
            Ui.info(this, "Quantité de « " + line.nom() + " » fixée à " + qty + ".");
            reloadTable();
        }
    }
}
