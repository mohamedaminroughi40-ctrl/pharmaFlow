package pharmaflow.ui;

import pharmaflow.dao.DashboardDAO;
import pharmaflow.dao.MedicamentDAO;
import pharmaflow.model.Medicament;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/** Tableau de bord : compteurs, chiffre d'affaires et medicaments en stock faible. */
final class DashboardPanel extends JPanel implements Refreshable {

    private final DashboardDAO dashboard = new DashboardDAO();
    private final MedicamentDAO medicaments = new MedicamentDAO();

    private final JLabel meds = value();
    private final JLabel clients = value();
    private final JLabel suppliers = value();
    private final JLabel sales = value();
    private final JLabel revenue = value();
    private final DefaultTableModel lowModel = new DefaultTableModel(
            new String[]{"ID", "Médicament", "Quantité", "Seuil min."}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    DashboardPanel() {
        super(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 0));
        cards.setOpaque(false);
        cards.add(card("Médicaments", meds));
        cards.add(card("Clients", clients));
        cards.add(card("Fournisseurs", suppliers));
        cards.add(card("Ventes", sales));
        cards.add(card("Chiffre d'affaires (DH)", revenue));

        JTable table = new JTable(lowModel);
        Ui.styleTable(table);
        JPanel low = new JPanel(new BorderLayout(0, 6));
        low.setOpaque(false);
        low.setBorder(BorderFactory.createTitledBorder("Médicaments en stock faible"));
        low.add(new JScrollPane(table), BorderLayout.CENTER);

        var refresh = Ui.button("Actualiser", false);
        refresh.addActionListener(e -> refresh());
        JPanel south = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        south.setOpaque(false);
        south.add(refresh);

        add(cards, BorderLayout.NORTH);
        add(low, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    private static JLabel value() {
        JLabel l = new JLabel("-", SwingConstants.CENTER);
        l.setFont(Theme.TITLE);
        l.setForeground(Theme.ACCENT);
        return l;
    }

    private static JPanel card(String caption, JLabel value) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Theme.BACKGROUND);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 10, 14, 10)));
        JLabel c = new JLabel(caption, SwingConstants.CENTER);
        c.setFont(Theme.LABEL);
        c.setForeground(Theme.MUTED);
        p.add(value, BorderLayout.CENTER);
        p.add(c, BorderLayout.SOUTH);
        return p;
    }

    @Override
    public void refresh() {
        Ui.attempt(this, () -> {
            DashboardDAO.Stats s = dashboard.load();
            meds.setText(String.valueOf(s.medicaments()));
            clients.setText(String.valueOf(s.clients()));
            suppliers.setText(String.valueOf(s.fournisseurs()));
            sales.setText(String.valueOf(s.ventes()));
            revenue.setText(Ui.money(s.chiffreAffaires()));
            lowModel.setRowCount(0);
            for (Medicament m : medicaments.lowStock()) {
                lowModel.addRow(new Object[]{m.id(), m.nom(), m.quantite(), m.seuil()});
            }
        });
    }
}
