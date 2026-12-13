package pharmaflow.ui;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ecran generique "liste + recherche + formulaire + Ajouter / Modifier / Supprimer".
 * Les ecrans Medicaments, Fournisseurs et Clients n'ont qu'a decrire leurs colonnes,
 * leurs champs et leurs requetes.
 * La premiere colonne du tableau est toujours l'identifiant ; la colonne i+1 correspond au champ i.
 */
abstract class CrudPanel extends JPanel implements Refreshable {

    /** Separateur des valeurs d'un champ a choix multiples dans le tableau values[]. */
    protected static final String SEP = "\n";

    /** Un champ du formulaire : texte libre, ou liste a choix multiples (Ctrl + clic). */
    record Field(String label, boolean multi) {
        static Field text(String label) { return new Field(label, false); }
        static Field multi(String label) { return new Field(label, true); }
    }

    protected final DefaultTableModel model;
    protected final JTable table = new JTable();
    protected final JPanel extraButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

    private final JTextField searchField = Ui.field();
    private final List<JComponent> inputs = new ArrayList<>();
    private Integer selectedId;

    protected CrudPanel(String[] columns, Field... fields) {
        super(new BorderLayout(0, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table.setModel(model);
        Ui.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelect();
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                c.setForeground(!selected && highlight(rowValues(row)) ? Theme.ERROR : Theme.TEXT);
                return c;
            }
        });

        add(buildSearchBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottom(fields), BorderLayout.SOUTH);
    }

    // ---------- a fournir par chaque ecran ----------

    /** Lignes du tableau pour le texte recherche (vide = tout). */
    protected abstract List<Object[]> fetch(String search) throws Exception;

    /** Message d'erreur si les valeurs sont invalides, sinon null. */
    protected abstract String validate(String[] values);

    protected abstract void insert(String[] values) throws Exception;

    protected abstract void update(int id, String[] values) throws Exception;

    protected abstract void delete(int id) throws Exception;

    /** Vrai si la ligne doit s'afficher en rouge (ex. stock faible). */
    protected boolean highlight(Object[] row) { return false; }

    // ---------- interface ----------

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        var search = Ui.button("Rechercher", true);
        var all = Ui.button("Tout afficher", false);
        search.addActionListener(e -> reload());
        all.addActionListener(e -> { searchField.setText(""); reload(); });
        searchField.addActionListener(e -> reload());
        buttons.add(search);
        buttons.add(all);
        bar.add(Ui.label("Rechercher (nom ou identifiant) :"), BorderLayout.WEST);
        bar.add(searchField, BorderLayout.CENTER);
        bar.add(buttons, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildBottom(Field[] fields) {
        JPanel form = new JPanel(new GridLayout(0, 3, 12, 8));
        form.setOpaque(false);
        for (Field f : fields) {
            JComponent input;
            JComponent shown;
            if (f.multi()) {
                JList<String> list = new JList<>(new DefaultListModel<String>());
                list.setFont(Theme.FIELD);
                list.setVisibleRowCount(3);
                list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
                JScrollPane scroll = new JScrollPane(list);
                scroll.setPreferredSize(new Dimension(100, 72));
                input = list;
                shown = scroll;
            } else {
                input = Ui.field();
                shown = input;
            }
            inputs.add(input);
            JPanel cell = new JPanel(new BorderLayout(0, 3));
            cell.setOpaque(false);
            cell.add(Ui.label(f.label()), BorderLayout.NORTH);
            if (f.multi()) {
                cell.add(shown, BorderLayout.CENTER);
            } else {
                // le champ garde sa hauteur normale meme si une case voisine est plus haute
                JPanel top = new JPanel(new BorderLayout());
                top.setOpaque(false);
                top.add(shown, BorderLayout.NORTH);
                cell.add(top, BorderLayout.CENTER);
            }
            form.add(cell);
        }

        var add = Ui.button("Ajouter", true);
        var edit = Ui.button("Modifier", false);
        var remove = Ui.button("Supprimer", false);
        var clear = Ui.button("Vider le formulaire", false);
        add.addActionListener(e -> onAdd());
        edit.addActionListener(e -> onEdit());
        remove.addActionListener(e -> onDelete());
        clear.addActionListener(e -> { table.clearSelection(); clearForm(); });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        extraButtons.setOpaque(false);
        buttons.add(add);
        buttons.add(edit);
        buttons.add(remove);
        buttons.add(clear);
        buttons.add(extraButtons);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createTitledBorder("Formulaire"));
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        return bottom;
    }

    // ---------- comportement ----------

    @Override
    public void refresh() {
        reload();
    }

    protected void reload() {
        Ui.attempt(this, () -> {
            List<Object[]> rows = fetch(searchField.getText().trim());
            model.setRowCount(0);
            for (Object[] row : rows) model.addRow(row);
        });
    }

    /** Remplit les choix d'un champ a choix multiples. */
    @SuppressWarnings("unchecked")
    protected void setOptions(int fieldIndex, List<String> options) {
        JList<String> list = (JList<String>) inputs.get(fieldIndex);
        List<String> previous = list.getSelectedValuesList();
        DefaultListModel<String> items = new DefaultListModel<>();
        items.addAll(options);
        list.setModel(items);
        select(list, new HashSet<>(previous));
    }

    private static void select(JList<String> list, Set<String> wanted) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < list.getModel().getSize(); i++) {
            if (wanted.contains(list.getModel().getElementAt(i))) indices.add(i);
        }
        list.setSelectedIndices(indices.stream().mapToInt(Integer::intValue).toArray());
    }

    private String[] values() {
        String[] v = new String[inputs.size()];
        for (int i = 0; i < v.length; i++) {
            JComponent c = inputs.get(i);
            if (c instanceof JTextField t) {
                v[i] = t.getText().trim();
            } else {
                v[i] = String.join(SEP, ((JList<?>) c).getSelectedValuesList().stream()
                        .map(Object::toString).toList());
            }
        }
        return v;
    }

    private void clearForm() {
        selectedId = null;
        for (JComponent c : inputs) {
            if (c instanceof JTextField t) t.setText("");
            else ((JList<?>) c).clearSelection();
        }
    }

    @SuppressWarnings("unchecked")
    private void onSelect() {
        int row = table.getSelectedRow();
        if (row < 0) {
            selectedId = null;
            return;
        }
        selectedId = (Integer) model.getValueAt(row, 0);
        for (int i = 0; i < inputs.size(); i++) {
            Object value = model.getValueAt(row, i + 1);
            String text = value == null ? "" : value.toString();
            JComponent c = inputs.get(i);
            if (c instanceof JTextField t) {
                t.setText(text);
            } else {
                Set<String> wanted = new HashSet<>();
                for (String part : text.split(", ")) if (!part.isBlank()) wanted.add(part.trim());
                select((JList<String>) c, wanted);
            }
        }
    }

    private Object[] rowValues(int row) {
        Object[] values = new Object[model.getColumnCount()];
        for (int i = 0; i < values.length; i++) values[i] = model.getValueAt(row, i);
        return values;
    }

    private void onAdd() {
        String[] v = values();
        String error = validate(v);
        if (error != null) {
            Ui.error(this, error);
            return;
        }
        if (Ui.attempt(this, () -> insert(v))) {
            clearForm();
            reload();
        }
    }

    private void onEdit() {
        if (selectedId == null) {
            Ui.info(this, "Sélectionnez d'abord une ligne dans le tableau.");
            return;
        }
        String[] v = values();
        String error = validate(v);
        if (error != null) {
            Ui.error(this, error);
            return;
        }
        int id = selectedId;
        if (Ui.attempt(this, () -> update(id, v))) {
            clearForm();
            reload();
        }
    }

    private void onDelete() {
        if (selectedId == null) {
            Ui.info(this, "Sélectionnez d'abord une ligne dans le tableau.");
            return;
        }
        if (!Ui.confirm(this, "Supprimer définitivement cet élément ?")) return;
        int id = selectedId;
        if (Ui.attempt(this, () -> delete(id))) {
            clearForm();
            reload();
        }
    }
}
