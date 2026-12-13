package pharmaflow;

import pharmaflow.ui.DbCredentialsDialog;
import pharmaflow.ui.LoginFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 1. identifiants MySQL  2. connexion du pharmacien
            if (DbCredentialsDialog.ask()) {
                new LoginFrame().setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}
