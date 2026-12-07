package scheduler.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.util.List;
import javax.swing.JPanel;
import scheduler.core.CpuResult;
import scheduler.core.GanttBlock;
import scheduler.core.ProcessData;

/**
 * Draws the Gantt chart on a time scale: one bar per block, a tick for each time unit,
 * and the time printed at every start/end. Idle time is drawn hatched with a dashed border.
 */
public class GanttChartPanel extends JPanel {
    private static final int BAR_TOP = 4;
    private static final int BAR_HEIGHT = 52;

    private CpuResult result;

    public GanttChartPanel() {
        setOpaque(false);
    }

    public void setResult(CpuResult result) {
        this.result = result;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(300, BAR_TOP + BAR_HEIGHT + 34);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize(); // never squeeze the chart
    }

    /** x position of a moment in time: the whole run fills the panel's width. */
    private int x(int time) {
        return 1 + (int) Math.round(time * (getWidth() - 3) / (double) result.totalTime());
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (result == null || getWidth() < 20) {
            g.setFont(Ui.font(Font.PLAIN, 14));
            g.setColor(Ui.MUTED);
            g.drawString("The Gantt chart appears here after you run the simulation.", 4, 36);
            g.dispose();
            return;
        }

        // 1. One bar per block; its width is proportional to its length in time.
        for (GanttBlock block : result.getGantt()) {
            int x1 = x(block.start);
            int x2 = x(block.end);
            Rectangle box = new Rectangle(x1, BAR_TOP, Math.max(1, x2 - x1), BAR_HEIGHT);
            String text;
            if (block.isIdle()) {
                g.setColor(new Color(0xF3F4F6));
                g.fill(box);
                Shape oldClip = g.getClip();
                g.clip(box);
                g.setColor(new Color(0xDADDE3));
                g.setStroke(new BasicStroke(1f));
                for (int k = -BAR_HEIGHT; k < box.width; k += 9) {   // diagonal hatching
                    g.drawLine(box.x + k, box.y + BAR_HEIGHT, box.x + k + BAR_HEIGHT, box.y);
                }
                g.setClip(oldClip);
                g.setColor(new Color(0x8B95A3));
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f,
                        new float[] {5f, 4f}, 0f));
                g.draw(box);
                g.setFont(Ui.font(Font.BOLD, 13));
                g.setColor(Ui.MUTED);
                text = "Idle";
            } else {
                Color[] colors = colorsFor(block.pid);
                g.setColor(colors[0]);
                g.fill(box);
                g.setColor(colors[1]);
                g.setStroke(new BasicStroke(1.5f));
                g.draw(box);
                g.setFont(Ui.font(Font.BOLD, 14));
                g.setColor(Ui.TEXT);
                text = block.pid;
            }
            FontMetrics fm = g.getFontMetrics();
            if (fm.stringWidth(text) + 4 > box.width) {    // short block: try a smaller font
                g.setFont(Ui.font(Font.BOLD, 10));
                fm = g.getFontMetrics();
            }
            if (fm.stringWidth(text) + 2 <= box.width) {   // write the name only if it fits
                g.drawString(text, box.x + (box.width - fm.stringWidth(text)) / 2,
                        box.y + (BAR_HEIGHT + fm.getAscent() - fm.getDescent()) / 2);
            }
        }

        // 2. Time ruler: one tick per time unit (every 5, 10, 20... units when space is tight).
        int total = result.totalTime();
        int rulerY = BAR_TOP + BAR_HEIGHT + 4;
        int step = 1;
        while ((getWidth() - 3) / (double) total * step < 6) {
            step = (step == 1) ? 5 : step * 2;
        }
        g.setColor(new Color(0x8B95A3));
        g.setStroke(new BasicStroke(1f));
        for (int t = 0; t <= total; t += step) {
            g.drawLine(x(t), rulerY, x(t), rulerY + 6);
        }
        g.drawLine(x(total), rulerY, x(total), rulerY + 6);

        // 3. Time at every block boundary. The last time is always shown; others are skipped if they would overlap.
        g.setFont(Ui.font(Font.BOLD, 13));
        g.setColor(Ui.TEXT);
        FontMetrics fm = g.getFontMetrics();
        int labelY = rulerY + 8 + fm.getAscent();
        String end = String.valueOf(total);
        int endLeft = x(total) - fm.stringWidth(end);
        g.drawString(end, endLeft, labelY);
        int usedUntil = -100;
        for (GanttBlock block : result.getGantt()) {
            String s = String.valueOf(block.start);
            int w = fm.stringWidth(s);
            int left = (block.start == 0) ? x(0) : x(block.start) - w / 2;
            if (left > usedUntil + 4 && left + w < endLeft - 4) {
                g.drawString(s, left, labelY);
                usedUntil = left + w;
            }
        }
        g.dispose();
    }

    /** Same colour for a process every time it appears: process 1 gets colour 1, and so on. */
    private Color[] colorsFor(String pid) {
        List<ProcessData> processes = result.getProcesses();
        for (int i = 0; i < processes.size(); i++) {
            if (processes.get(i).pid.equals(pid)) {
                return Ui.PROCESS_COLORS[i % Ui.PROCESS_COLORS.length];
            }
        }
        return Ui.PROCESS_COLORS[0];
    }
}
