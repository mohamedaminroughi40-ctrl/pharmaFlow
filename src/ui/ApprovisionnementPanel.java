package pharmaflow.ui;

import pharmaflow.dao.FournisseurDAO;
import pharmaflow.dao.MedicamentDAO;
import pharmaflow.dao.StockDAO;
import pharmaflow.model.Demande;
import pharmaflow.model.Fournisseur;
import pharmaflow.model.Medicament;
import pharmaflow.model.Stock;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Reapprovisionnement : demande de nouveaux medicaments a un fournisseur (F17),
 * puis reception de la marchandise (F18) qui augmente le stock automatiquement (RG-16).
 */
final class ApprovisionnementPanel extends JPanel implements Refreshable {

    private final StockDAO stocks = new StockDAO();
    private final FournisseurDAO fournisseurs = new FournisseurDAO();
    private final MedicamentDAO medicaments = new MedicamentDAO();

    private final JComboBox<Fournisseur> supplierBox = new JComboBox<>();
    private final JComboBox<Medicament> medBox = new JComboBox<>();
    private final JComboBox<Stock> stockBox = new JComboBox<>();
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(10, 1, 1000000, 1));
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Fournisseur", "Médicament", "Quantité demandée"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final List<Demande> pending = new ArrayList<>();   // meme ordre que les lignes du tableau

    ApprovisionnementPanel() {
        super(new BorderLayout(0, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        Ui.render(supplierBox, Fournisseur::nom);
        Ui.render(medBox, m -> m.nom() + " (stock : " + m.quantite() + ")");
        Ui.render(stockBox, s -> s.label());
        qtySpinner.setFont(Theme.FIELD);
        Ui.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        var request = Ui.button("Envoyer la demande", true);
        var receive = Ui.button("Enregistrer un approvisionnement direct", false);
        request.addActionListener(e -> request());
        receive.addActionListener(e -> receiveDirect());

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        fields.setOpaque(false);
        fields.add(Ui.label("Fournisseur :"));
        fields.add(supplierBox);
        fields.add(Ui.label("Médicament :"));
        fields.add(medBox);
        fields.add(Ui.label("Quantité :"));
        fields.add(qtySpinner);
        fields.add(Ui.label("Stock :"));
        fields.add(stockBox);
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formButtons.setOpaque(false);
        formButtons.add(request);
        formButtons.add(receive);
        JPanel form = new JPanel(new GridLayout(2, 1));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Nouvelle demande / approvisionnement"));
        form.add(fields);
        form.add(formButtons);

        var markReceived = Ui.button("Marquer comme reçue (ajoute au stock)", true);
        var cancel = Ui.button("Annuler la demande", false);
        markReceived.addActionListener(e -> markReceived());
        cancel.addActionListener(e -> cancel());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(markReceived);
        buttons.add(cancel);

        JPanel list = new JPanel(new BorderLayout(0, 8));
        list.setOpaque(false);
        list.setBorder(BorderFactory.createTitledBorder("Demandes en attente de livraison"));
        list.add(new JScrollPane(table), BorderLayout.CENTER);
        list.add(buttons, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);
        add(list, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Ui.attempt(this, () -> {
            supplierBox.removeAllItems();
            for (Fournisseur f : fournisseurs.search("")) supplierBox.addItem(f);
            medBox.removeAllItems();
            for (Medicament m : medicaments.search("")) medBox.addItem(m);
            stockBox.removeAllItems();
            for (Stock s : stocks.list()) stockBox.addItem(s);
        });
        reloadRequests();
    }

    private void reloadRequests() {
        Ui.attempt(this, () -> {
            pending.clear();
            pending.addAll(stocks.demandes());
            model.setRowCount(0);
            for (Demande d : pending) model.addRow(new Object[]{d.fournisseur(), d.medicament(), d.quantite()});
        });
    }

    /** F17 : le stock ne change pas tant que le fournisseur n'a pas livre. */
    private void request() {
        Fournisseur f = (Fournisseur) supplierBox.getSelectedItem();
        Medicament m = (Medicament) medBox.getSelectedItem();
        if (f == null || m == null) {
            Ui.error(this, "Il faut au moins un fournisseur et un médicament enregistrés.");
            return;
        }
        int qty = (Integer) qtySpinner.getValue();
        if (Ui.attempt(this, () -> stocks.demander(f.id(), m.id(), qty))) {
            reloadRequests();
        }
    }

    /** F18 sans demande prealable : le stock augmente tout de suite. */
    private void receiveDirect() {
        Fournisseur f = (Fournisseur) supplierBox.getSelectedItem();
        Medicament m = (Medicament) medBox.getSelectedItem();
        Stock s = (Stock) stockBox.getSelectedItem();
        if (f == null || m == null || s == null) {
            Ui.error(this, "Il faut au moins un fournisseur, un médicament et un stock.");
            return;
        }
        int qty = (Integer) qtySpinner.getValue();
        if (Ui.attempt(this, () -> stocks.approvisionner(f.id(), m.id(), s.id(), qty))) {
            Ui.info(this, "Stock mis à jour : +" + qty + " pour « " + m.nom() + " ».");
            refresh();
        }
    }

    private void markReceived() {
        Demande d = selectedRequest();
        Stock s = (Stock) stockBox.getSelectedItem();
        if (d == null || s == null) return;
        if (Ui.attempt(this, () -> stocks.recevoir(d.idFourn(), d.idMed(), s.id()))) {
            Ui.info(this, "Livraison enregistrée : +" + d.quantite() + " pour « " + d.medicament()
                    + " » dans « " + s.label() + " ».");
            refresh();
        }
    }

    private void cancel() {
        Demande d = selectedRequest();
        if (d == null) return;
        if (!Ui.confirm(this, "Annuler cette demande ?")) return;
        if (Ui.attempt(this, () -> stocks.annuler(d.idFourn(), d.idMed()))) reloadRequests();
    }

    private Demande selectedRequest() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Sélectionnez d'abord une demande dans le tableau.");
            return null;
        }
        return pending.get(row);
    }
}
