package pharmaflow.ui;

import pharmaflow.db.DatabaseConnection;
import pharmaflow.db.DbErrors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

/** Fenetre affichee au demarrage : demande l'utilisateur et le mot de passe MySQL. */
public final class DbCredentialsDialog extends JDialog {

    private final JTextField userField = Ui.field();
    private final JPasswordField passwordField = Ui.passwordField();
    private final JButton connectButton = Ui.button("Se connecter à MySQL", true);
    private final JLabel messageLabel = new JLabel(" ");

    private boolean connected = false;

    /** Affiche la fenetre (bloquante). @return true si la connexion MySQL a reussi. */
    public static boolean ask() {
        DbCredentialsDialog dialog = new DbCredentialsDialog();
        dialog.setVisible(true);
        return dialog.connected;
    }

    private DbCredentialsDialog() {
        super((java.awt.Frame) null, "PharmaFlow - Base de données", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(buildContent());
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(connectButton);   // Entree valide
    }

    private JPanel buildContent() {
        userField.setText("root");
        connectButton.addActionListener(e -> attemptConnection());
        connectButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        connectButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        messageLabel.setFont(Theme.LABEL);
        messageLabel.setForeground(Theme.ERROR);

        JLabel title = new JLabel("Base de données");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.ACCENT);

        JLabel subtitle = new JLabel("Identifiants de votre serveur MySQL");
        subtitle.setFont(Theme.LABEL);
        subtitle.setForeground(Theme.MUTED);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        add(panel, title, 4);
        add(panel, subtitle, 24);
        add(panel, Ui.label("Utilisateur MySQL"), 4);
        add(panel, userField, 14);
        add(panel, Ui.label("Mot de passe MySQL"), 4);
        add(panel, passwordField, 10);
        add(panel, messageLabel, 10);
        add(panel, connectButton, 0);
        return panel;
    }

    /** Ajoute un composant aligne a gauche, suivi d'un espace vertical. */
    private static void add(JPanel panel, JComponent c, int gapAfter) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (c instanceof JTextField) {
            c.setPreferredSize(new Dimension(280, 36));
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        }
        panel.add(c);
        if (gapAfter > 0) panel.add(Box.createVerticalStrut(gapAfter));
    }

    private void attemptConnection() {
        String user = userField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (user.isEmpty()) {
            messageLabel.setText("Veuillez saisir le nom d'utilisateur.");
            return;
        }

        setBusy(true);
        // Le test s'execute hors du thread graphique pour ne pas geler la fenetre.
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws SQLException {
                DatabaseConnection.verify(user, password);
                return null;
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    get();
                    DatabaseConnection.setCredentials(user, password);
                    connected = true;
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    showFailure(ex.getCause());
                }
            }
        }.execute();
    }

    private void showFailure(Throwable cause) {
        messageLabel.setText(cause instanceof SQLException
                ? "<html>" + DbErrors.message((SQLException) cause) + "</html>"
                : "Erreur inattendue : " + cause.getMessage());
        passwordField.setText("");
        passwordField.requestFocusInWindow();
        pack();
    }

    private void setBusy(boolean busy) {
        connectButton.setEnabled(!busy);
        connectButton.setText(busy ? "Connexion..." : "Se connecter à MySQL");
        if (busy) messageLabel.setText(" ");
    }
}
