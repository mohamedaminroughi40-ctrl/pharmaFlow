package pharmaflow.ui;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Component;

/** Onglet principal contenant deux sous-onglets ; recharge le sous-onglet affiche. */
final class SubTabsPanel extends JPanel implements Refreshable {

    private final JTabbedPane tabs = new JTabbedPane();

    SubTabsPanel(String title1, JComponent panel1, String title2, JComponent panel2) {
        super(new BorderLayout());
        tabs.addTab(title1, panel1);
        tabs.addTab(title2, panel2);
        tabs.addChangeListener(e -> refresh());
        add(tabs, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Component c = tabs.getSelectedComponent();
        if (c instanceof Refreshable r) r.refresh();
    }
}
