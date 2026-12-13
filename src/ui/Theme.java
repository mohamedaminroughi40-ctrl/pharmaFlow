package pharmaflow.ui;

import java.awt.Color;
import java.awt.Font;

/** Couleurs et polices partagees : un fond clair et une seule couleur d'accent. */
final class Theme {
    static final Color BACKGROUND = Color.WHITE;
    static final Color ACCENT     = new Color(0x2E7D32);   // vert pharmacie
    static final Color TEXT       = new Color(0x333333);
    static final Color MUTED      = new Color(0x777777);
    static final Color ERROR      = new Color(0xC62828);
    static final Color BORDER     = new Color(0xCCCCCC);

    static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    static final Font LABEL = new Font("SansSerif", Font.PLAIN, 13);
    static final Font FIELD = new Font("SansSerif", Font.PLAIN, 15);

    private Theme() { }
}
