package pharmaflow.ui;

import pharmaflow.dao.FournisseurDAO;
import pharmaflow.model.Fournisseur;

import java.util.ArrayList;
import java.util.List;

/** Gestion des fournisseurs (F7 a F10, RG-08 a RG-10). Tous les champs sont obligatoires. */
final class FournisseurPanel extends CrudPanel {

    private final FournisseurDAO dao = new FournisseurDAO();

    FournisseurPanel() {
        super(new String[]{"ID", "Nom", "Email", "Téléphone", "Adresse"},
                Field.text("Nom"), Field.text("Email"), Field.text("Téléphone"), Field.text("Adresse"));
    }

    @Override
    protected List<Object[]> fetch(String search) throws Exception {
        List<Object[]> rows = new ArrayList<>();
        for (Fournisseur f : dao.search(search)) {
            rows.add(new Object[]{f.id(), f.nom(), f.email(), f.tele(), f.adresse()});
        }
        return rows;
    }

    @Override
    protected String validate(String[] v) {
        if (v[0].isEmpty() || v[1].isEmpty() || v[2].isEmpty() || v[3].isEmpty()) {
            return "Le nom, l'email, le téléphone et l'adresse du fournisseur sont obligatoires.";
        }
        if (!v[1].contains("@")) return "L'adresse email n'est pas valide.";
        if (v[2].length() > 20) return "Le numéro de téléphone est trop long (20 caractères maximum).";
        return null;
    }

    @Override
    protected void insert(String[] v) throws Exception {
        dao.insert(new Fournisseur(0, v[0], v[1], v[2], v[3]));
    }

    @Override
    protected void update(int id, String[] v) throws Exception {
        dao.update(id, new Fournisseur(id, v[0], v[1], v[2], v[3]));
    }

    @Override
    protected void delete(int id) throws Exception {
        dao.delete(id);
    }
}
