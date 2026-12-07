package scheduler.ui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import javax.swing.JFrame;
import javax.swing.JPanel;
import scheduler.GroupInfo;
import scheduler.algorithms.CLookScheduler;
import scheduler.algorithms.LookScheduler;
import scheduler.algorithms.PriorityPreemptiveScheduler;
import scheduler.algorithms.SjfScheduler;

/**
 * The one window of the program. A CardLayout switches between the menu, About
 * and the four algorithm screens. This is where the four modules are plugged in.
 */
public class MainFrame extends JFrame {
    public static final String MENU = "menu";
    public static final String ABOUT = "about";
    public static final String SJF = "sjf";
    public static final String PRIORITY = "priority";
    public static final String LOOK = "look";
    public static final String CLOOK = "clook";

    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);

    public MainFrame() {
        super("CPU & Disk Scheduling Simulator");
        Runnable backToMenu = () -> showScreen(MENU);

        screens.add(new MenuPanel(this), MENU);
        screens.add(new AboutPanel(backToMenu), ABOUT);
        screens.add(new CpuPanel(new SjfScheduler(), "Non-preemptive",
                GroupInfo.ownerOf(GroupInfo.SJF), backToMenu), SJF);
        screens.add(new CpuPanel(new PriorityPreemptiveScheduler(), "Preemptive",
                GroupInfo.ownerOf(GroupInfo.PRIORITY), backToMenu), PRIORITY);
        screens.add(new DiskPanel(new LookScheduler(), false, null,
                GroupInfo.ownerOf(GroupInfo.LOOK), backToMenu), LOOK);
        screens.add(new DiskPanel(new CLookScheduler(), true, "Circular LOOK",
                GroupInfo.ownerOf(GroupInfo.CLOOK), backToMenu), CLOOK);
        setContentPane(screens);

        // 1280 x 880 like the mockups, smaller if the screen is smaller (the pages scroll).
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1280, screen.width - 40), Math.min(880, screen.height - 60));
        setMinimumSize(new Dimension(Math.min(1180, screen.width), 600)); // narrower would squeeze the tables
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void showScreen(String name) {
        cards.show(screens, name);
    }

    public void exit() {
        dispose();
        System.exit(0);
    }
}
