package pharmaflow.ui;

import pharmaflow.db.DbErrors;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Locale;
import java.util.function.Function;

/** Petits utilitaires d'interface partages par tous les ecrans. */
final class Ui {

    @FunctionalInterface
    interface Action {
        void run() throws Exception;
    }

    private Ui() { }

    // ---------- composants ----------

    static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(Theme.LABEL);
        b.setFocusPainted(false);
        b.setMargin(new Insets(6, 14, 6, 14));
        if (primary) {
            b.setBackground(Theme.ACCENT);
            b.setForeground(Color.WHITE);
            b.setOpaque(true);
            b.setBorderPainted(false);
        }
        return b;
    }

    static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(Theme.FIELD);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(Theme.FIELD);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.LABEL);
        l.setForeground(Theme.TEXT);
        return l;
    }

    static void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(Theme.LABEL);
        t.getTableHeader().setFont(Theme.LABEL.deriveFont(Font.BOLD));
        t.setSelectionBackground(new Color(0xC8E6C9));
        t.setSelectionForeground(Theme.TEXT);
        t.setGridColor(new Color(0xE0E0E0));
        t.setFillsViewportHeight(true);
    }

    @SuppressWarnings("unchecked")
    static <T> void render(JComboBox<T> box, Function<T, String> text) {
        box.setFont(Theme.FIELD);
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value == null ? "" : text.apply((T) value));
                return this;
            }
        });
    }

    // ---------- messages ----------

    /** Execute une action ; en cas d'erreur, affiche un message clair et renvoie false. */
    static boolean attempt(Component parent, Action action) {
        try {
            action.run();
            return true;
        } catch (Exception e) {
            error(parent, message(e));
            if (!(e instanceof IllegalStateException || e instanceof IllegalArgumentException)) {
                e.printStackTrace();
            }
            return false;
        }
    }

    static String message(Exception e) {
        if (e instanceof IllegalStateException || e instanceof IllegalArgumentException) {
            return e.getMessage();
        }
        if (e instanceof SQLException sql) {
            return DbErrors.message(sql);
        }
        return "Erreur inattendue : " + e;
    }

    static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "PharmaFlow", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ---------- nombres ----------

    static String money(BigDecimal v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    /** Accepte la virgule ou le point ; renvoie null si le texte n'est pas un nombre. */
    static BigDecimal parseDecimal(String s) {
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static Integer parseInt(String s) {
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
