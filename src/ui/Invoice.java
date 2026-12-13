package pharmaflow.ui;

import pharmaflow.model.LigneVente;
import pharmaflow.model.Vente;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Facture remise au client (F26) : affichee dans une fenetre. */
final class Invoice {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Invoice() { }

    static String text(Vente v) {
        String line = "-".repeat(51);
        StringBuilder sb = new StringBuilder();
        sb.append("PHARMAFLOW - FACTURE N° ").append(v.id()).append('\n');
        sb.append("Date       : ").append(v.date().format(DATE)).append('\n');
        sb.append("Client     : ").append(v.client()).append('\n');
        sb.append("Pharmacien : ").append(v.pharmacien()).append('\n');
        sb.append(line).append('\n');
        sb.append(String.format(Locale.ROOT, "%-24s %9s %5s %10s%n", "Médicament", "Prix", "Qté", "Total"));
        for (LigneVente l : v.lignes()) {
            sb.append(String.format(Locale.ROOT, "%-24.24s %9s %5d %10s%n",
                    l.nomMed(), Ui.money(l.prix()), l.quantite(), Ui.money(l.total())));
        }
        sb.append(line).append('\n');
        sb.append(String.format(Locale.ROOT, "%-40s %10s%n", "TOTAL (DH)", Ui.money(v.montant())));
        return sb.toString();
    }

    static void show(Component parent, Vente v) {
        JTextArea area = new JTextArea(text(v));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(560, 320));
        JOptionPane.showMessageDialog(parent, scroll, "Facture N° " + v.id(), JOptionPane.PLAIN_MESSAGE);
    }
}
