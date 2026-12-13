package pharmaflow.ui;

import pharmaflow.dao.ClientDAO;
import pharmaflow.dao.MedicamentDAO;
import pharmaflow.dao.VenteDAO;
import pharmaflow.model.Client;
import pharmaflow.model.LigneVente;
import pharmaflow.model.Medicament;
import pharmaflow.model.Pharmacien;
import pharmaflow.model.SaleResult;
import pharmaflow.model.Vente;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Creation d'une vente : client obligatoire, medicaments, quantites, total automatique (F20 a F24, F26). */
final class NouvelleVentePanel extends JPanel implements Refreshable {

    private final Pharmacien user;
    private final ClientDAO clients = new ClientDAO();
    private final MedicamentDAO medicaments = new MedicamentDAO();
    private final VenteDAO ventes = new VenteDAO();

    private final JComboBox<Client> clientBox = new JComboBox<>();
    private final JComboBox<Medicament> medBox = new JComboBox<>();
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"Médicament", "Prix (DH)", "Quantité", "Total (DH)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel totalLabel = new JLabel();
    private final List<LigneVente> cart = new ArrayList<>();

    NouvelleVentePanel(Pharmacien user) {
        super(new BorderLayout(0, 10));
        this.user = user;
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        Ui.render(clientBox, c -> c.prenom() + " " + c.nom() + " - " + c.tele());
        Ui.render(medBox, m -> m.nom() + " - " + Ui.money(m.prix()) + " DH (stock : " + m.quantite() + ")");
        qtySpinner.setFont(Theme.FIELD);
        Ui.styleTable(cartTable);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel top = new JPanel(new java.awt.GridLayout(2, 1, 0, 8));
        top.setOpaque(false);
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row1.setOpaque(false);
        row1.add(Ui.label("Client :"));
        row1.add(clientBox);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);
        var add = Ui.button("Ajouter à la vente", true);
        add.addActionListener(e -> addLine());
        row2.add(Ui.label("Médicament :"));
        row2.add(medBox);
        row2.add(Ui.label("Quantité :"));
        row2.add(qtySpinner);
        row2.add(add);
        top.add(row1);
        top.add(row2);

        var remove = Ui.button("Retirer la ligne", false);
        var clear = Ui.button("Vider la vente", false);
        var validate = Ui.button("Valider la vente", true);
        remove.addActionListener(e -> removeLine());
        clear.addActionListener(e -> { cart.clear(); refreshCart(); });
        validate.addActionListener(e -> validateSale());
        totalLabel.setFont(Theme.TITLE.deriveFont(18f));
        totalLabel.setForeground(Theme.ACCENT);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(remove);
        left.add(clear);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        right.add(totalLabel);
        right.add(validate);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(left, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        refreshCart();
    }

    @Override
    public void refresh() {
        Ui.attempt(this, () -> {
            clientBox.removeAllItems();
            for (Client c : clients.search("")) clientBox.addItem(c);
            loadMedicaments();
        });
    }

    private void loadMedicaments() throws Exception {
        medBox.removeAllItems();
        for (Medicament m : medicaments.search("")) medBox.addItem(m);
    }

    private int quantityInCart(int idMed) {
        return cart.stream().filter(l -> l.idMed() == idMed).mapToInt(LigneVente::quantite).sum();
    }

    private void addLine() {
        Medicament m = (Medicament) medBox.getSelectedItem();
        if (m == null) {
            Ui.error(this, "Aucun médicament disponible.");
            return;
        }
        int qty = (Integer) qtySpinner.getValue();
        int already = quantityInCart(m.id());
        // RG-19 (premiere verification ; la base la refait au moment de valider)
        if (already + qty > m.quantite()) {
            Ui.error(this, "Stock insuffisant pour « " + m.nom() + " » : disponible " + m.quantite()
                    + ", déjà dans la vente " + already + ".");
            return;
        }
        cart.removeIf(l -> l.idMed() == m.id());
        cart.add(new LigneVente(m.id(), m.nom(), m.prix(), already + qty));
        refreshCart();
    }

    private void removeLine() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Sélectionnez une ligne à retirer.");
            return;
        }
        cart.remove(row);
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (LigneVente l : cart) {
            cartModel.addRow(new Object[]{l.nomMed(), l.prix(), l.quantite(), l.total()});
            total = total.add(l.total());
        }
        totalLabel.setText("Total : " + Ui.money(total) + " DH");
    }

    private void validateSale() {
        if (cart.isEmpty()) {
            Ui.error(this, "Ajoutez au moins un médicament à la vente.");
            return;
        }
        Client c = (Client) clientBox.getSelectedItem();
        if (c == null) {
            Ui.error(this, "Une vente doit être associée à un client. Créez d'abord le client dans l'onglet Clients.");
            return;
        }
        int idClient = c.id();
        Ui.attempt(this, () -> {
            SaleResult result = ventes.create(user.getId(), idClient, List.copyOf(cart));
            Vente vente = ventes.get(result.idVente());
            cart.clear();
            refreshCart();
            loadMedicaments();
            Invoice.show(this, vente);
            if (!result.alertes().isEmpty()) {
                Ui.info(this, "Stock faible :\n" + String.join("\n", result.alertes()));
            }
        });
    }
}
