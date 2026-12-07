package scheduler.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import scheduler.GroupInfo;

/** About screen: section, course, term and the members with their roles and algorithms. */
public class AboutPanel extends JPanel {

    public AboutPanel(final Runnable backToMenu) {
        super(new BorderLayout());
        Ui.ScrollablePanel page = new Ui.ScrollablePanel(new GridBagLayout());
        page.setBackground(Ui.BG);

        JPanel content = new JPanel(new GridBagLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(800, super.getPreferredSize().height);
            }
        };
        content.setOpaque(false);

        JButton back = Ui.linkButton("\u2190 Main Menu");
        back.addActionListener(e -> backToMenu.run());
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        backRow.setOpaque(false);
        backRow.add(back);
        Ui.addRow(content, backRow, 12);

        JPanel card = Ui.card();
        card.setBorder(Ui.box(Ui.BORDER, 26, 28));
        Ui.addRow(card, Ui.label("About this program", Font.BOLD, 28, Ui.TEXT), 6);
        Ui.addRow(card, Ui.wrapped("CPU & Disk Scheduling Simulator simulates Shortest Job First, preemptive Priority, "
                + "LOOK and C-LOOK, and shows every result so it can be checked against a hand solution.", 15, Ui.MUTED), 22);

        // Group facts
        JPanel facts = new JPanel(new GridLayout(1, 3, 12, 12));
        facts.setOpaque(false);
        facts.add(fact("Section", GroupInfo.SECTION, 16));
        facts.add(fact("Course", GroupInfo.COURSE, 14));
        facts.add(fact("Term", GroupInfo.TERM, 14));
        Ui.addRow(card, facts, 22);

        // Members table
        Ui.addRow(card, Ui.label("Members", Font.BOLD, 16, Ui.TEXT), 10);
        DefaultTableModel model = new DefaultTableModel(new String[] {"Member", "Coordination Role", "Assigned Algorithm"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (String[] member : GroupInfo.MEMBERS) {
            model.addRow(member);
        }
        JTable table = new JTable(model);
        Ui.styleTable(table, false);
        table.setRowHeight(36);
        table.setDefaultRenderer(Object.class, new Ui.ResultRenderer(false));
        table.setRowSelectionAllowed(false);
        int[] widths = {250, 180, 250};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        Ui.addRow(card, Ui.tableBox(table), 22);

        // Footer: technical note + OK
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(Ui.label("<html>Java " + System.getProperty("java.version") + Ui.DOT + "Swing" + Ui.DOT
                + "no database or internet needed<br>Repository: " + Ui.esc(GroupInfo.REPOSITORY) + "</html>",
                Font.PLAIN, 13, Ui.MUTED), BorderLayout.CENTER);
        JButton ok = Ui.primaryButton("OK");
        ok.setBorder(new EmptyBorder(11, 28, 11, 28));
        ok.addActionListener(e -> backToMenu.run());
        footer.add(ok, BorderLayout.EAST);
        Ui.addRow(card, footer, 0);
        Ui.addRow(content, card, 0);

        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.weightx = 1;
        c.weighty = 1;
        c.insets = new Insets(24, 24, 32, 24);
        page.add(content, c);
        add(Ui.scroll(page), BorderLayout.CENTER);
    }

    /** Small grey box with a caption and a value. */
    private JPanel fact(String caption, String value, int size) {
        JPanel box = new JPanel(new GridLayout(2, 1, 0, 2));
        box.setBackground(Ui.SOFT);
        box.setBorder(new EmptyBorder(10, 14, 10, 14));
        box.add(Ui.label(caption, Font.PLAIN, 12, Ui.MUTED));
        box.add(Ui.label(value, Font.BOLD, size, Ui.TEXT));
        return box;
    }
}
