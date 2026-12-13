package pharmaflow.ui;

import pharmaflow.dao.CategorieDAO;
import pharmaflow.dao.MedicamentDAO;
import pharmaflow.model.Medicament;

import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestion des medicaments (F3 a F6, RG-04 a RG-07).
 * La quantite affichee est le total en stock ; elle se modifie dans l'onglet Stock.
 * Les medicaments en stock faible sont en rouge.
 */
final class MedicamentPanel extends CrudPanel {

    private static final int CATEGORY_FIELD = 4;

    private final MedicamentDAO dao = new MedicamentDAO();
    private final CategorieDAO categories = new CategorieDAO();

    MedicamentPanel() {
        super(new String[]{"ID", "Nom", "Description", "Prix (DH)", "Seuil min.", "Catégories", "Quantité en stock"},
                Field.text("Nom"), Field.text("Description"), Field.text("Prix unitaire (DH)"),
                Field.text("Seuil minimal"), Field.multi("Catégories (Ctrl + clic pour en choisir plusieurs)"));
        var newCategory = Ui.button("Nouvelle catégorie", false);
        newCategory.addActionListener(e -> addCategory());
        extraButtons.add(newCategory);
    }

    @Override
    public void refresh() {
        Ui.attempt(this, () -> setOptions(CATEGORY_FIELD, categories.list()));
        super.refresh();
    }

    @Override
    protected List<Object[]> fetch(String search) throws Exception {
        List<Object[]> rows = new ArrayList<>();
        for (Medicament m : dao.search(search)) {
            rows.add(new Object[]{m.id(), m.nom(), m.desc(), m.prix(), m.seuil(), m.categorie(), m.quantite()});
        }
        return rows;
    }

    @Override
    protected boolean highlight(Object[] row) {
        return row[6] instanceof Integer quantite && row[4] instanceof Integer seuil && quantite < seuil;
    }

    @Override
    protected String validate(String[] v) {
        if (v[0].isEmpty()) return "Le nom du médicament est obligatoire.";
        if (v[0].length() > 150) return "Le nom du médicament est trop long (150 caractères maximum).";
        if (v[1].isEmpty()) return "La description du médicament est obligatoire.";
        var prix = Ui.parseDecimal(v[2]);
        if (prix == null || prix.signum() <= 0) return "Le prix unitaire doit être un nombre strictement positif.";
        Integer seuil = Ui.parseInt(v[3]);
        if (seuil == null || seuil < 0) return "Le seuil minimal doit être un entier supérieur ou égal à zéro.";
        if (v[4].isEmpty()) return "Choisissez au moins une catégorie (créez-en une si la liste est vide).";
        return null;
    }

    private Medicament toMedicament(String[] v) {
        return new Medicament(0, v[0], v[1], Ui.parseDecimal(v[2]), Ui.parseInt(v[3]), 0, v[4]);
    }

    private List<String> toCategories(String[] v) {
        return List.of(v[4].split(SEP));
    }

    @Override
    protected void insert(String[] v) throws Exception {
        dao.insert(toMedicament(v), toCategories(v));
    }

    @Override
    protected void update(int id, String[] v) throws Exception {
        dao.update(id, toMedicament(v), toCategories(v));
    }

    @Override
    protected void delete(int id) throws Exception {
        dao.delete(id);
    }

    private void addCategory() {
        String name = JOptionPane.showInputDialog(this, "Nom de la nouvelle catégorie :");
        if (name == null || name.isBlank()) return;
        if (name.contains(",")) {
            Ui.error(this, "Le nom d'une catégorie ne peut pas contenir de virgule.");
            return;
        }
        if (Ui.attempt(this, () -> categories.add(name.trim()))) refresh();
    }
}
