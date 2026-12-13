package pharmaflow.ui;

import pharmaflow.dao.PharmacienDAO;
import pharmaflow.model.Pharmacien;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

/** Ecran de connexion (F1 / RG-01). */
public class LoginFrame extends JFrame {

    private final JTextField loginField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginButton = new JButton("Se connecter");
    private final JLabel messageLabel = new JLabel(" ");
    private final PharmacienDAO dao = new PharmacienDAO();

    public LoginFrame() {
        super("PharmaFlow - Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(buildContent());
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(loginButton);   // la touche Entree valide le formulaire
    }

    private JPanel buildContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("PharmaFlow");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.ACCENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Connectez-vous pour continuer");
        subtitle.setFont(Theme.LABEL);
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleField(loginField);
        styleField(passwordField);

        loginButton.setFont(Theme.FIELD);
        loginButton.setBackground(Theme.ACCENT);
        loginButton.setForeground(java.awt.Color.WHITE);
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        loginButton.addActionListener(e -> attemptLogin());

        messageLabel.setFont(Theme.LABEL);
        messageLabel.setForeground(Theme.ERROR);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(24));
        panel.add(label("Nom d'utilisateur"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(loginField);
        panel.add(Box.createVerticalStrut(14));
        panel.add(label("Mot de passe"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(messageLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(loginButton);
        return panel;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.LABEL);
        l.setForeground(Theme.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField field) {
        field.setFont(Theme.FIELD);
        field.setPreferredSize(new Dimension(280, 36));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private void attemptLogin() {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            showError("Veuillez saisir le nom d'utilisateur et le mot de passe.");
            return;
        }

        setBusy(true);
        // La requete BD s'execute hors du thread graphique pour ne pas geler la fenetre.
        new SwingWorker<Pharmacien, Void>() {
            @Override
            protected Pharmacien doInBackground() throws SQLException {
                return dao.authenticate(login, password);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    Pharmacien user = get();
                    if (user == null) {
                        // Meme message que le login ou le mot de passe soit faux.
                        showError("Nom d'utilisateur ou mot de passe incorrect.");
                        passwordField.setText("");
                        passwordField.requestFocusInWindow();
                    } else {
                        dispose();
                        new MainFrame(user).setVisible(true);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    showError("Connexion a la base de donnees impossible.");
                    ex.getCause().printStackTrace();
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        loginButton.setEnabled(!busy);
        loginButton.setText(busy ? "Connexion..." : "Se connecter");
        if (busy) messageLabel.setText(" ");
    }

    private void showError(String text) {
        messageLabel.setText(text);
    }
}
