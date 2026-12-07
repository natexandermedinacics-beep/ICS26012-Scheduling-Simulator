package scheduler.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import scheduler.GroupInfo;

/** Main menu: the four algorithms grouped as CPU Scheduling and Disk Scheduling, plus About and Exit. */
public class MenuPanel extends JPanel {

    public MenuPanel(final MainFrame frame) {
        super(new BorderLayout());
        Ui.ScrollablePanel page = new Ui.ScrollablePanel(new GridBagLayout());
        page.setBackground(Ui.BG);

        JPanel content = new JPanel(new GridBagLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1000, super.getPreferredSize().height);
            }
        };
        content.setOpaque(false);

        // Heading
        Ui.addRow(content, Ui.label(("ICS26012 " + Ui.DASH + " Operating Systems" + Ui.DOT + "Section " + GroupInfo.SECTION).toUpperCase(), Font.BOLD, 12, Ui.MUTED), 6);
        Ui.addRow(content, Ui.label("CPU & Disk Scheduling Simulator", Font.BOLD, 32, Ui.TEXT), 6);
        Ui.addRow(content, Ui.label("Choose an algorithm to enter a problem, run it, and see the Gantt chart or seek path with every metric.",
                Font.PLAIN, 15, Ui.MUTED), 28);

        // The two groups of algorithms
        JPanel groups = new JPanel(new GridLayout(1, 2, 20, 0));
        groups.setOpaque(false);
        groups.add(group("CPU Scheduling",
                "Gantt chart, waiting / turnaround / response time, CPU utilization, throughput",
                menuItem("SJF", Ui.BLUE_TINT, Ui.BLUE_DARK, "Shortest Job First", "Non-preemptive",
                        GroupInfo.ownerOf(GroupInfo.SJF), () -> frame.showScreen(MainFrame.SJF)),
                menuItem("PRI", Ui.BLUE_TINT, Ui.BLUE_DARK, "Priority Scheduling", "Preemptive",
                        GroupInfo.ownerOf(GroupInfo.PRIORITY), () -> frame.showScreen(MainFrame.PRIORITY))));
        groups.add(group("Disk Scheduling",
                "Seek sequence, head movement per step, total and average seek, head path graph",
                menuItem("LOOK", Ui.ORANGE_TINT, Ui.ORANGE_DARK, "LOOK", "Turns around at the last request",
                        GroupInfo.ownerOf(GroupInfo.LOOK), () -> frame.showScreen(MainFrame.LOOK)),
                menuItem("C-LOOK", Ui.ORANGE_TINT, Ui.ORANGE_DARK, "C-LOOK", "One direction, then jumps back",
                        GroupInfo.ownerOf(GroupInfo.CLOOK), () -> frame.showScreen(MainFrame.CLOOK))));
        Ui.addRow(content, groups, 28);

        // Bottom row: About and Exit
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(Ui.label("Runs offline" + Ui.DOT + "Java " + System.getProperty("java.version") + Ui.DOT + "Swing",
                Font.PLAIN, 13, Ui.MUTED), BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttons.setOpaque(false);
        JButton about = Ui.button("About");
        about.addActionListener(e -> frame.showScreen(MainFrame.ABOUT));
        JButton exit = Ui.button("Exit");
        exit.addActionListener(e -> frame.exit());
        buttons.add(about);
        buttons.add(exit);
        bottom.add(buttons, BorderLayout.EAST);
        Ui.addRow(content, bottom, 0);

        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.weightx = 1;
        c.weighty = 1;
        c.insets = new Insets(44, 24, 32, 24);
        page.add(content, c);
        add(Ui.scroll(page), BorderLayout.CENTER);
    }

    /** A white card holding one group of algorithms. */
    private JPanel group(String title, String description, JButton first, JButton second) {
        JPanel card = Ui.card();
        card.setBorder(Ui.box(Ui.BORDER, 20, 20));
        Ui.addRow(card, Ui.label(title, Font.BOLD, 18, Ui.TEXT), 2);
        Ui.addRow(card, Ui.wrapped(description, 13, Ui.MUTED), 14);
        Ui.addRow(card, first, 12);
        Ui.addRow(card, second, 0);
        return card;
    }

    /** A large menu button: coloured badge, title, a short description, the owner and an arrow. */
    private JButton menuItem(String badge, Color badgeBack, Color badgeText, String title, String detail,
                             String owner, final Runnable action) {
        final JButton button = new JButton();
        button.setLayout(new BorderLayout(14, 0));
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(Color.WHITE);
        button.setBorder(Ui.box(Ui.BORDER, 12, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.getAccessibleContext().setAccessibleName(title);

        JLabel tag = Ui.label(badge, Font.BOLD, badge.length() > 4 ? 11 : 13, badgeText);
        tag.setOpaque(true);
        tag.setBackground(badgeBack);
        tag.setHorizontalAlignment(SwingConstants.CENTER);
        tag.setPreferredSize(new Dimension(54, 44));

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 1));
        text.setOpaque(false);
        text.add(Ui.label(title, Font.BOLD, 16, Ui.TEXT));
        text.add(Ui.label(detail, Font.PLAIN, 13, Ui.MUTED));
        text.add(Ui.label("Owner: " + owner, Font.PLAIN, 12, Ui.MUTED));

        button.add(tag, BorderLayout.WEST);
        button.add(text, BorderLayout.CENTER);
        button.add(Ui.label("\u203A", Font.BOLD, 24, Ui.MUTED), BorderLayout.EAST);
        button.addActionListener(e -> action.run());

        // Hover effect like the mockup: blue border and light blue background.
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(0xF4F7FC));
                button.setBorder(Ui.box(Ui.BLUE, 12, 14));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
                button.setBorder(Ui.box(Ui.BORDER, 12, 14));
            }
        });
        return button;
    }
}
