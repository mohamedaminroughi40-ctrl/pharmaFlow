package pharmaflow.ui;

import pharmaflow.model.Pharmacien;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

/** Fenetre principale : un onglet par module, avec deconnexion (F2). */
public class MainFrame extends JFrame {

    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(Pharmacien user) {
        super("PharmaFlow");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.ACCENT);
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel brand = new JLabel("PharmaFlow");
        brand.setFont(Theme.TITLE.deriveFont(20f));
        brand.setForeground(Color.WHITE);

        JLabel who = new JLabel(user.getNomComplet());
        who.setFont(Theme.LABEL);
        who.setForeground(Color.WHITE);
        JButton logout = new JButton("Se déconnecter");
        logout.setFocusPainted(false);
        logout.addActionListener(e -> logout());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(who);
        right.add(logout);

        header.add(brand, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        tabs.setFont(Theme.FIELD);
        tabs.addTab("Tableau de bord", new DashboardPanel());
        tabs.addTab("Médicaments", new MedicamentPanel());
        tabs.addTab("Fournisseurs", new FournisseurPanel());
        tabs.addTab("Clients", new ClientPanel());
        tabs.addTab("Ventes", new SubTabsPanel("Nouvelle vente", new NouvelleVentePanel(user), "Historique", new HistoriquePanel()));
        tabs.addTab("Stock", new SubTabsPanel("Contenu des stocks", new StockContenuPanel(), "Approvisionnement", new ApprovisionnementPanel()));
        tabs.addChangeListener(e -> refreshSelected());

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setPreferredSize(new Dimension(1100, 680));
        pack();
        setLocationRelativeTo(null);
        refreshSelected();
    }

    /** Recharge l'onglet affiche pour qu'il montre toujours des donnees a jour. */
    private void refreshSelected() {
        Component c = tabs.getSelectedComponent();
        if (c instanceof Refreshable r) r.refresh();
    }

    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}
