package scheduler.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import scheduler.core.DiskResult;

/**
 * Draws the graph of the head's path: cylinder numbers across the top, one row per step
 * going down. The C-LOOK return jump is drawn as a dashed line.
 */
public class HeadPathPanel extends JPanel {
    private static final int LEFT = 56;
    private static final int RIGHT = 64;
    private static final int TOP = 30;

    private DiskResult result;

    public HeadPathPanel() {
        setOpaque(false);
    }

    public void setResult(DiskResult result) {
        this.result = result;
        revalidate();
        repaint();
    }

    /** Fewer steps get more room; many steps are packed closer together. */
    private int rowHeight() {
        int steps = result.order.length;
        return steps <= 12 ? 32 : steps <= 25 ? 24 : 18;
    }

    @Override
    public Dimension getPreferredSize() {
        if (result == null) {
            return new Dimension(300, 110);
        }
        return new Dimension(300, y(result.order.length) + 26);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize(); // never squeeze the graph
    }

    /** Round cylinder numbers for the scale (0, 50, 100, 150 ... for a 200-cylinder disk) plus the last cylinder. */
    private int[] scaleTicks(int last) {
        double raw = last / 4.0;
        double magnitude = Math.pow(10, Math.floor(Math.log10(Math.max(1, raw))));
        int step = (int) magnitude;
        for (double factor : new double[] {1, 2, 2.5, 5, 10}) {
            if (factor * magnitude >= raw) {
                step = Math.max(1, (int) Math.round(factor * magnitude));
                break;
            }
        }
        List<Integer> ticks = new ArrayList<Integer>();
        for (int t = 0; t < last; t += step) {
            if (last - t >= step * 0.4) {
                ticks.add(t); // skip a round tick that would crowd the last one
            }
        }
        ticks.add(last);
        int[] result = new int[ticks.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = ticks.get(i);
        }
        return result;
    }

    /** x position of a cylinder: cylinder 0 on the left, the last cylinder on the right. */
    private int x(int cylinder) {
        int last = Math.max(1, result.diskSize - 1);
        return LEFT + (int) Math.round(cylinder * (getWidth() - LEFT - RIGHT) / (double) last);
    }

    /** y position of a point: the start is on top, each step one row lower. */
    private int y(int point) {
        return TOP + 18 + point * rowHeight();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (result == null || getWidth() < LEFT + RIGHT + 20) {
            g.setFont(Ui.font(Font.PLAIN, 14));
            g.setColor(Ui.MUTED);
            g.drawString("The head path appears here after you run the simulation.", 4, 50);
            g.dispose();
            return;
        }

        int steps = result.order.length;
        int last = Math.max(1, result.diskSize - 1);
        int bottom = y(steps) + 8;
        Color axis = new Color(0x5B6676);

        // 1. Cylinder scale across the top, with light grid lines.
        g.setFont(Ui.font(Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();
        for (int t : scaleTicks(last)) {
            g.setColor(new Color(0xE3E6EB));
            g.drawLine(x(t), TOP, x(t), bottom);
            g.setColor(axis);
            g.drawLine(x(t), TOP - 5, x(t), TOP + 5);
            String s = String.valueOf(t);
            g.drawString(s, x(t) - fm.stringWidth(s) / 2, TOP - 10);
        }
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(x(0), TOP, x(last), TOP);

        // 2. Step numbers down the left side.
        g.setFont(Ui.font(Font.PLAIN, 11));
        fm = g.getFontMetrics();
        for (int i = 0; i <= steps; i++) {
            String s = (i == 0) ? "start" : String.valueOf(i);
            g.drawString(s, LEFT - 16 - fm.stringWidth(s), y(i) + 4);
        }

        // 3. The path. Point 0 is the starting head position; point i is the i-th request served.
        int[] px = new int[steps + 1];
        int[] py = new int[steps + 1];
        px[0] = x(result.head);
        py[0] = y(0);
        for (int i = 0; i < steps; i++) {
            px[i + 1] = x(result.order[i]);
            py[i + 1] = y(i + 1);
        }
        Stroke solid = new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke dashed = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f,
                new float[] {7f, 5f}, 0f);
        g.setColor(Ui.ORANGE);
        for (int i = 0; i < steps; i++) {
            g.setStroke(result.jump && i == result.specialStep ? dashed : solid);
            g.drawLine(px[i], py[i], px[i + 1], py[i + 1]);
        }

        // 4. Points with their cylinder numbers.
        g.setFont(Ui.font(Font.BOLD, 12));
        fm = g.getFontMetrics();
        for (int i = 0; i <= steps; i++) {
            if (i == 0) {
                g.setColor(new Color(0x1F2733));
                g.fillOval(px[i] - 6, py[i] - 6, 12, 12);
            } else {
                g.setColor(Color.WHITE);
                g.fillOval(px[i] - 5, py[i] - 5, 10, 10);
                g.setColor(Ui.ORANGE);
                g.setStroke(new BasicStroke(2f));
                g.drawOval(px[i] - 5, py[i] - 5, 10, 10);
            }

            // Write the number on the side away from the line coming in.
            String text = String.valueOf(i == 0 ? result.head : result.order[i - 1]);
            int w = fm.stringWidth(text);
            boolean onLeft = i > 0 && px[i - 1] > px[i];
            int textX = onLeft ? px[i] - 10 - w : px[i] + 10;
            if (textX + w > getWidth() - 2) {
                textX = px[i] - 10 - w;
            }
            if (textX < 2) {
                textX = px[i] + 10;
            }
            g.setColor(Ui.TEXT);
            g.drawString(text, textX, py[i] + 4);

            // Mark where LOOK turns back or where C-LOOK jumps.
            if (i == result.specialStep) {
                String note = result.jump ? "jumps to " + result.order[i] : "turns back";
                g.setFont(Ui.font(Font.PLAIN, 11));
                g.setColor(Ui.ORANGE_DARK);
                int noteW = g.getFontMetrics().stringWidth(note);
                int noteX = Math.min(Math.max(2, textX), getWidth() - noteW - 2);
                g.drawString(note, noteX, py[i] + 18);
                g.setFont(Ui.font(Font.BOLD, 12));
            }
        }
        g.dispose();
    }
}
