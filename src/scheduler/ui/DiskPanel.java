package scheduler.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import scheduler.SampleData;
import scheduler.core.DiskResult;
import scheduler.core.DiskScheduler;

/**
 * Screen shared by both disk algorithms (LOOK and C-LOOK), laid out like the mockups:
 * input on the left; seek sequence, head-path graph, steps table and metric tiles on the right.
 * This class only reads the input and shows the output. The scheduling is done by the DiskScheduler.
 */
public class DiskPanel extends JPanel {
    private static final int MAX_REQUESTS = 50;     // the PDF asks for at least 20
    private static final int MAX_DISK_SIZE = 10000;

    private final DiskScheduler scheduler;
    private final boolean circular; // true for C-LOOK (return jump), false for LOOK (turns back)

    // ---- input ----
    private final JTextField countField = Ui.field("8");   // how many random requests Load Sample Data makes
    private final JTextArea queueArea = new JTextArea(3, 20);
    private final JLabel queueHint = Ui.label(" ", Font.PLAIN, 13, Ui.MUTED);
    private final JTextField headField = Ui.field("");
    private final JTextField sizeField = Ui.field("200");
    private final JLabel rangeHint = Ui.label(" ", Font.PLAIN, 13, Ui.MUTED);
    private final JRadioButton upButton = new JRadioButton("Toward higher cylinders", true);
    private final JRadioButton downButton = new JRadioButton("Toward lower cylinders (toward 0)");
    private final JTextArea errorBox = Ui.errorBox();

    // values read by readInputs()
    private List<Integer> requests;
    private int head;
    private int diskSize;

    // ---- output ----
    private final JTextArea sequenceText = Ui.wrapArea(15, Ui.TEXT);
    private final HeadPathPanel path = new HeadPathPanel();
    private final JLabel pathInfo = Ui.label(" ", Font.PLAIN, 13, Ui.MUTED);
    private final DefaultTableModel stepModel;
    private final Ui.ResultRenderer stepRenderer = new Ui.ResultRenderer(true);
    private final JLabel[] tileValue = new JLabel[4];
    private final JLabel[] tileDetail = new JLabel[4];
    private final JLabel status = Ui.statusBar();

    public DiskPanel(DiskScheduler scheduler, boolean circular, String badge, String owner, Runnable backToMenu) {
        super(new BorderLayout());
        this.scheduler = scheduler;
        this.circular = circular;
        stepModel = new DefaultTableModel(new String[] {"Step", "From", "To", "Movement"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        add(Ui.moduleHeader(backToMenu, "Disk Scheduling", scheduler.getName(), badge,
                Ui.ORANGE_TINT, Ui.ORANGE_DARK, owner), BorderLayout.NORTH);
        add(Ui.modulePage(buildInput(), buildOutput()), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        reset();
    }

    // =====================================================================
    // Layout
    // =====================================================================

    private JPanel buildInput() {
        JPanel card = Ui.card();
        Ui.addRow(card, Ui.label("Input", Font.BOLD, 16, Ui.TEXT), 14);

        // How many random requests "Load Sample Data" makes (like "Number of processes" on the CPU screens)
        Ui.addRow(card, Ui.labeled("Number of requests (1" + Ui.DASH + MAX_REQUESTS + ")", countField,
                Ui.label("Used by Load Sample Data", Font.PLAIN, 13, Ui.MUTED)), 14);

        queueArea.setFont(Ui.font(Font.PLAIN, 14));
        queueArea.setLineWrap(true);
        queueArea.setWrapStyleWord(true);
        Ui.markField(queueArea, false);
        Ui.addRow(card, Ui.labeled("Request queue (cylinder numbers)", queueArea, queueHint), 14);

        JPanel pair = new JPanel(new GridLayout(1, 2, 12, 0));
        pair.setOpaque(false);
        pair.add(Ui.labeled("Initial head position", headField, Ui.label(" ", Font.PLAIN, 13, Ui.MUTED)));
        pair.add(Ui.labeled("Disk size (cylinders)", sizeField, rangeHint));
        Ui.addRow(card, pair, 12);

        // Initial direction
        ButtonGroup group = new ButtonGroup();
        JPanel direction = new JPanel(new GridLayout(0, 1, 0, 2));
        direction.setOpaque(false);
        TitledBorder title = BorderFactory.createTitledBorder(new LineBorder(Ui.BORDER, 1, true), "Initial direction",
                TitledBorder.LEFT, TitledBorder.TOP, Ui.font(Font.BOLD, 13), Ui.TEXT);
        direction.setBorder(BorderFactory.createCompoundBorder(title, new EmptyBorder(0, 8, 6, 8)));
        for (JRadioButton button : new JRadioButton[] {upButton, downButton}) {
            button.setOpaque(false);
            button.setFont(Ui.font(Font.PLAIN, 14));
            button.setForeground(Ui.TEXT);
            group.add(button);
            direction.add(button);
        }
        Ui.addRow(card, direction, 14);
        Ui.addRow(card, errorBox, 10);

        JButton run = Ui.primaryButton("Run Simulation");
        run.addActionListener(e -> runSimulation());
        Ui.addRow(card, run, 10);

        JButton load = Ui.button("Load Sample Data");
        load.addActionListener(e -> loadSample());
        JButton clear = Ui.button("Reset / Clear");
        clear.addActionListener(e -> reset());
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(load);
        buttons.add(clear);
        Ui.addRow(card, buttons, 14);

        Ui.addRow(card, Ui.note(circular
                ? "C-LOOK serves requests in one direction only. After the last request it jumps back to the "
                  + "farthest pending request on the other side and keeps going the same way. The jump counts in "
                  + "total head movement."
                : "LOOK serves requests in the current direction and turns around at the last pending request, "
                  + "not at the disk edge. Duplicate requests are served back to back (0 movement)."), 0);

        // Live hints under the fields
        Ui.onChange(queueArea, this::updateHints);
        Ui.onChange(sizeField, this::updateHints);
        return card;
    }

    private JPanel buildOutput() {
        JPanel column = new JPanel(new GridBagLayout());
        column.setOpaque(false);

        // Seek sequence
        JPanel sequenceCard = Ui.card();
        Ui.addRow(sequenceCard, Ui.label("Order of service (seek sequence)", Font.BOLD, 16, Ui.TEXT), 10);
        Ui.addRow(sequenceCard, sequenceText, 0);
        Ui.addRow(column, sequenceCard, 16);

        // Head path graph
        JPanel pathCard = Ui.card();
        Ui.addRow(pathCard, Ui.titleRow("Head path", pathInfo), 8);
        Ui.addRow(pathCard, path, 0);
        Ui.addRow(column, pathCard, 16);

        // Steps table (left) and metric tiles (right)
        JTable stepTable = new JTable(stepModel);
        Ui.styleTable(stepTable, true);
        stepTable.setDefaultRenderer(Object.class, stepRenderer);
        stepTable.setRowSelectionAllowed(false);
        int[] widths = {80, 60, 60, 100}; // give "Movement" enough room for its header
        for (int i = 0; i < widths.length; i++) {
            stepTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JPanel tableCard = Ui.card();
        Ui.addRow(tableCard, Ui.label("Head movement per step", Font.BOLD, 16, Ui.TEXT), 12);
        Ui.addRow(tableCard, Ui.tableBox(stepTable), 0);

        String[] titles = {"Total head movement", "Average seek distance",
            circular ? "Return jump" : "Turnaround point", "Requests served"};
        JPanel tiles = new JPanel(new GridLayout(2, 2, 12, 12));
        tiles.setOpaque(false);
        for (int i = 0; i < titles.length; i++) {
            tileValue[i] = new JLabel();
            tileDetail[i] = new JLabel();
            tiles.add(Ui.tile(titles[i], tileValue[i], tileDetail[i]));
        }

        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.NORTH;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.weightx = 0.6;
        c.insets = new Insets(0, 0, 0, 16);
        bottom.add(tableCard, c);
        c.gridx = 1;
        c.weightx = 0.4;
        c.insets = new Insets(0, 0, 0, 0);
        bottom.add(tiles, c);
        Ui.addRow(column, bottom, 0);
        return column;
    }

    // =====================================================================
    // Buttons
    // =====================================================================

    /** Run Simulation: check the input, run the algorithm, show the result. */
    public void runSimulation() {
        if (!readInputs()) {
            return; // errors were shown; nothing runs
        }
        showResult(scheduler.schedule(requests, head, diskSize, upButton.isSelected()));
    }

    /**
     * Load Sample Data: a new random request queue with the number typed in "Number of requests",
     * plus a random head position, both inside the disk size. The direction stays as chosen.
     */
    public void loadSample() {
        List<String> errors = new ArrayList<String>();
        String countError = Ui.checkWhole(countField.getText(), "Number of requests", 1, MAX_REQUESTS);
        String sizeError = Ui.checkWhole(sizeField.getText(), "Disk size", 1, MAX_DISK_SIZE);
        if (countError != null) {
            errors.add(countError);
        }
        if (sizeError != null) {
            errors.add(sizeError);
        }
        if (!errors.isEmpty()) {
            Ui.markField(countField, countError != null);
            Ui.markField(sizeField, sizeError != null);
            Ui.showErrors(this, errors);
            return;
        }
        int count = Integer.parseInt(countField.getText().trim());
        int size = Integer.parseInt(sizeField.getText().trim());

        queueArea.setText(SampleData.requests(count, size));
        headField.setText(String.valueOf(SampleData.head(size)));
        clearMarks();
        clearOutput();
        status.setText("Random data loaded: " + count + (count == 1 ? " request" : " requests") + " on a "
                + size + "-cylinder disk. Press Run Simulation.");
    }

    /** Reset / Clear: empty inputs (8 requests, disk size 200) and no output. */
    public void reset() {
        countField.setText("8");
        queueArea.setText("");
        headField.setText("");
        sizeField.setText("200");
        upButton.setSelected(true);
        clearMarks();
        clearOutput();
        status.setText("Enter the request queue, head position and disk size, then press Run Simulation.");
    }

    /** Splits the queue text at commas and spaces, ignoring empty pieces. */
    private List<String> tokens() {
        List<String> list = new ArrayList<String>();
        for (String piece : queueArea.getText().split("[,\\s]+")) {
            if (!piece.isEmpty()) {
                list.add(piece);
            }
        }
        return list;
    }

    private void updateHints() {
        int count = tokens().size();
        queueHint.setText(count + (count == 1 ? " request" : " requests") + " (max " + MAX_REQUESTS
                + ")" + Ui.DOT + "commas or spaces");
        try {
            int size = Integer.parseInt(sizeField.getText().trim());
            rangeHint.setText(size >= 1 ? "Range 0" + Ui.DASH + (size - 1) : " ");
        } catch (NumberFormatException e) {
            rangeHint.setText(" ");
        }
    }

    // =====================================================================
    // Input validation
    // =====================================================================

    /** Reads every field. Returns false after showing every problem found. */
    private boolean readInputs() {
        List<String> errors = new ArrayList<String>();
        boolean badQueue = false;

        // Disk size first, because it decides which cylinder numbers are valid.
        String sizeError = Ui.checkWhole(sizeField.getText(), "Disk size", 1, MAX_DISK_SIZE);
        if (sizeError != null) {
            errors.add(sizeError);
        }
        int lastCylinder = (sizeError == null) ? Integer.parseInt(sizeField.getText().trim()) - 1 : MAX_DISK_SIZE - 1;

        // Initial head position: 0 to the last cylinder.
        String headError = Ui.checkWhole(headField.getText(), "Initial head position", 0, lastCylinder);
        if (headError != null) {
            errors.add(headError);
        }

        // Request queue: whole numbers inside the disk, at most MAX_REQUESTS of them.
        List<Integer> list = new ArrayList<Integer>();
        List<String> tokens = tokens();
        if (tokens.isEmpty()) {
            errors.add("Enter at least one cylinder request.");
            badQueue = true;
        } else if (tokens.size() > MAX_REQUESTS) {
            errors.add("Enter at most " + MAX_REQUESTS + " requests (you entered " + tokens.size() + ").");
            badQueue = true;
        } else {
            for (String token : tokens) {
                try {
                    int cylinder = Integer.parseInt(token);
                    if (cylinder < 0 || cylinder > lastCylinder) {
                        errors.add("Request " + cylinder + " is outside the disk range 0" + Ui.DASH + lastCylinder + ".");
                        badQueue = true;
                    } else {
                        list.add(cylinder);
                    }
                } catch (NumberFormatException e) {
                    errors.add("\"" + token + "\" is not a valid cylinder number.");
                    badQueue = true;
                }
            }
        }

        Ui.markField(sizeField, sizeError != null);
        Ui.markField(headField, headError != null);
        Ui.markField(queueArea, badQueue);
        if (!errors.isEmpty()) {
            errorBox.setText("Fix " + errors.size() + (errors.size() == 1 ? " problem" : " problems")
                    + " before running. Bad fields are outlined in red.");
            errorBox.setVisible(true);
            Ui.showErrors(this, errors);
            return false;
        }
        errorBox.setVisible(false);
        requests = list;
        head = Integer.parseInt(headField.getText().trim());
        diskSize = lastCylinder + 1;
        return true;
    }

    private void clearMarks() {
        Ui.markField(countField, false);
        Ui.markField(queueArea, false);
        Ui.markField(headField, false);
        Ui.markField(sizeField, false);
        errorBox.setVisible(false);
        updateHints();
    }

    // =====================================================================
    // Output
    // =====================================================================

    private void showResult(DiskResult r) {
        int n = r.order.length;
        int special = r.specialStep;

        // Seek sequence, with the turn or the jump written in
        StringBuilder sequence = new StringBuilder(r.head + " (start)");
        for (int i = 0; i < n; i++) {
            if (i == special) {
                sequence.append(r.jump ? "  " + Ui.ARROW + " (jump) " + Ui.ARROW + "  "
                                       : "  " + Ui.ARROW + " (turns back) " + Ui.ARROW + "  ");
            } else {
                sequence.append("  " + Ui.ARROW + "  ");
            }
            sequence.append(r.order[i]);
        }
        sequenceText.setText(sequence.toString());

        // Head path graph
        path.setResult(r);
        String range = "cylinder 0" + Ui.DASH + (r.diskSize - 1) + " across";
        pathInfo.setText(circular ? "Dashed line = return jump (counted)" + Ui.DOT + range
                                  : range + Ui.DOT + "service order down");

        // Steps table + total row
        stepModel.setRowCount(0);
        for (int i = 0; i < n; i++) {
            String step = String.valueOf(i + 1);
            if (i == special) {
                step += r.jump ? " (jump)" : " (turn)";
            }
            stepModel.addRow(new Object[] {step, r.from(i), r.order[i], r.moves[i]});
        }
        stepModel.addRow(new Object[] {"Total", "", "", r.total});
        stepRenderer.highlightRow = special;
        stepRenderer.summaryRow = n;

        // Metric tiles
        boolean up = r.towardHigher;
        setTile(0, String.valueOf(r.total), r.jump ? "cylinders, jump included" : "cylinders");
        setTile(1, Ui.fmt(r.averageSeek(), 2),
                r.total + " " + Ui.DIVIDE + " " + n + (n == 1 ? " request" : " requests"));
        if (circular) {
            if (r.jump) {
                setTile(2, String.valueOf(r.moves[special]), r.from(special) + " " + Ui.ARROW + " " + r.order[special]);
            } else {
                setTile(2, Ui.NONE, "no jump needed");
            }
            setTile(3, String.valueOf(n), "all served moving " + (up ? "upward" : "downward"));
        } else {
            if (special > 0) {
                setTile(2, String.valueOf(r.order[special - 1]), "last request before turning back");
                setTile(3, String.valueOf(n), special + (up ? " going up, " : " going down, ")
                        + (n - special) + (up ? " coming down" : " coming up"));
            } else {
                setTile(2, Ui.NONE, "no turn needed");
                setTile(3, String.valueOf(n), "served in one sweep");
            }
        }

        status.setText("Simulation complete" + Ui.DOT + n + (n == 1 ? " request" : " requests")
                + Ui.DOT + "head started at " + r.head + " moving toward " + (up ? "higher" : "lower") + " cylinders"
                + (r.jump ? Ui.DOT + "1 return jump" : ""));
        revalidate();
        repaint();
    }

    private void clearOutput() {
        sequenceText.setText("Run the simulation to see the order of service.");
        path.setResult(null);
        pathInfo.setText(" ");
        stepModel.setRowCount(0);
        stepRenderer.highlightRow = -1;
        stepRenderer.summaryRow = -1;
        for (int i = 0; i < tileValue.length; i++) {
            setTile(i, Ui.NONE, " ");
        }
        revalidate();
        repaint();
    }

    private void setTile(int index, String value, String detail) {
        tileValue[index].setText(value);
        tileDetail[index].setText(detail);
    }
}
