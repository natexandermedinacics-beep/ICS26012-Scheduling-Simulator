package scheduler;

import javax.swing.SwingUtilities;
import scheduler.ui.MainFrame;
import scheduler.ui.Ui;

/**
 * CPU & Disk Scheduling Simulator - program entry point.
 * ICS26012 Operating Systems
 * Integrated by: Medina, Nate Xander L. (Leader)
 */
public class Main {
    public static void main(String[] args) {
        Ui.installDefaults();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }
}
