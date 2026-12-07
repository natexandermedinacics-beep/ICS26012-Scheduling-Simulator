package scheduler.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import scheduler.SampleData;
import scheduler.core.CpuResult;
import scheduler.core.CpuScheduler;
import scheduler.core.GanttBlock;
import scheduler.core.ProcessData;

/**
 * Screen shared by both CPU algorithms (SJF and Preemptive Priority), laid out like the mockups:
 * input on the left; Gantt chart, results table and metric tiles on the right.
 * This class only reads the input and shows the output. The scheduling is done by the CpuScheduler.
 */
public class CpuPanel extends JPanel {
    private static final int MAX_PROCESSES = 20; // the PDF asks for at least 10
    private static final int MAX_VALUE = 999;    // largest arrival time, burst time or priority accepted

    private final CpuScheduler scheduler;
    private final boolean usesPriority;

    // ---- input ----
    private final JTextField countField = Ui.field("5");
    private final DefaultTableModel inputModel;
    private final JTable inputTable;
    private final Set<String> badCells = new HashSet<String>(); // "row:column" of cells with an error
    private final JTextArea errorBox = Ui.errorBox();

    // ---- output ----
    private final GanttChartPanel gantt = new GanttChartPanel();
    private final JLabel timeInfo = Ui.label(" ", Font.PLAIN, 13, Ui.MUTED);
    private final JTextArea orderText = Ui.wrapArea(13, Ui.MUTED);
    private final JTextArea eventText = Ui.wrapArea(13, Ui.TEXT);
    private final DefaultTableModel resultModel;
    private final Ui.ResultRenderer resultRenderer = new Ui.ResultRenderer(true);
    private final JLabel[] tileValue = new JLabel[5];
    private final JLabel[] tileDetail = new JLabel[5];
    private final JLabel status = Ui.statusBar();

    public CpuPanel(CpuScheduler scheduler, String badge, String owner, Runnable backToMenu) {
        super(new BorderLayout());
        this.scheduler = scheduler;
        this.usesPriority = scheduler.usesPriority();

        String[] inputColumns = usesPriority
                ? new String[] {"PID", "Arrival", "Burst", "Priority"}
                : new String[] {"PID", "Arrival time", "Burst time"};
        inputModel = new DefaultTableModel(inputColumns, 0);
        inputTable = new JTable(inputModel);

        String[] resultColumns = usesPriority
                ? new String[] {"PID", "Arrival", "Burst", "Priority", "First CPU", "Completion", "Turnaround", "Waiting", "Response"}
                : new String[] {"PID", "Arrival", "Burst", "First CPU", "Completion", "Turnaround", "Waiting", "Response"};
        resultModel = new DefaultTableModel(resultColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        add(Ui.moduleHeader(backToMenu, "CPU Scheduling", scheduler.getName(), badge,
                Ui.BLUE_TINT, Ui.BLUE_DARK, owner), BorderLayout.NORTH);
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

        // Number of processes + Set button (Enter in the field does the same).
        JButton setButton = Ui.button("Set");
        setButton.addActionListener(e -> applyCount());
        countField.addActionListener(e -> applyCount());
        JPanel setHolder = new JPanel(new BorderLayout());
        setHolder.setOpaque(false);
        setHolder.add(setButton, BorderLayout.SOUTH);
        JPanel countRow = new JPanel(new BorderLayout(10, 0));
        countRow.setOpaque(false);
        countRow.add(Ui.labeled("Number of processes (1" + Ui.DASH + MAX_PROCESSES + ")", countField, null), BorderLayout.CENTER);
        countRow.add(setHolder, BorderLayout.EAST);
        Ui.addRow(card, countRow, 14);

        // Process table. Every cell is typed as text, so bad input is reported instead of crashing.
        Ui.styleTable(inputTable, false);
        inputTable.setRowHeight(34);
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        DefaultCellEditor editor = new DefaultCellEditor(Ui.field(""));
        editor.setClickCountToStart(1);
        inputTable.setDefaultEditor(Object.class, editor);
        inputTable.setDefaultRenderer(Object.class, new InputRenderer());
        Ui.addRow(card, Ui.tableBox(inputTable), 10);
        Ui.addRow(card, errorBox, 10);

        JButton run = Ui.primaryButton("Run Simulation");
        run.addActionListener(e -> runSimulation());
        Ui.addRow(card, run, 10);

        JButton load = Ui.button("Load Sample Data");
        load.addActionListener(e -> loadSample());
        JButton clear = Ui.button("Reset / Clear");
        clear.addActionListener(e -> reset());
        JPanel pair = new JPanel(new GridLayout(1, 2, 10, 0));
        pair.setOpaque(false);
        pair.add(load);
        pair.add(clear);
        Ui.addRow(card, pair, 14);

        Ui.addRow(card, Ui.note(usesPriority
                ? "Lower number = higher priority. A new arrival preempts only if its priority is strictly higher. "
                  + "Ties go to the earlier arrival, then the lower PID. No aging."
                : "Shortest burst runs next. Ties go to the earlier arrival, then the lower PID. "
                  + "Once a process starts, it runs to completion."), 0);
        return card;
    }

    private JPanel buildOutput() {
        JPanel column = new JPanel(new GridBagLayout());
        column.setOpaque(false);

        // Gantt chart card (+ preemption log for Priority)
        JPanel chartCard = Ui.card();
        Ui.addRow(chartCard, Ui.titleRow("Gantt chart", timeInfo), 12);
        Ui.addRow(chartCard, gantt, 10);
        Ui.addRow(chartCard, orderText, usesPriority ? 14 : 0);
        if (usesPriority) {
            Ui.addRow(chartCard, Ui.label("Preemption log", Font.BOLD, 14, Ui.TEXT), 6);
            Ui.addRow(chartCard, eventText, 0);
        }
        Ui.addRow(column, chartCard, 16);

        // Results per process
        JTable resultTable = new JTable(resultModel);
        Ui.styleTable(resultTable, true);
        resultTable.setDefaultRenderer(Object.class, resultRenderer);
        resultTable.setRowSelectionAllowed(false);
        for (int i = 0; i < resultModel.getColumnCount(); i++) {
            String name = resultModel.getColumnName(i);
            int width = name.equals("PID") ? 85 : name.equals("Burst") ? 60
                    : name.equals("Completion") || name.equals("Turnaround") ? 105 : 80;
            resultTable.getColumnModel().getColumn(i).setPreferredWidth(width); // room for the long headers
        }
        JPanel tableCard = Ui.card();
        Ui.addRow(tableCard, Ui.label("Results per process", Font.BOLD, 16, Ui.TEXT), 12);
        Ui.addRow(tableCard, Ui.tableBox(resultTable), 0);
        Ui.addRow(column, tableCard, 16);

        // Metric tiles
        String[] titles = {"Avg waiting time", "Avg turnaround time", "Avg response time", "CPU utilization", "Throughput"};
        JPanel tiles = new JPanel(new GridLayout(1, titles.length, 12, 0));
        tiles.setOpaque(false);
        for (int i = 0; i < titles.length; i++) {
            tileValue[i] = new JLabel();
            tileDetail[i] = new JLabel();
            tiles.add(Ui.tile(titles[i], tileValue[i], tileDetail[i]));
        }
        Ui.addRow(column, tiles, 0);
        return column;
    }

    // =====================================================================
    // Buttons
    // =====================================================================

    /** Run Simulation: check the input, run the algorithm, show the result. */
    public void runSimulation() {
        List<ProcessData> processes = readInputs();
        if (processes == null) {
            return; // errors were shown; nothing runs
        }
        showResult(scheduler.schedule(processes));
    }

    /** Load Sample Data: new random processes for the number typed in "Number of processes". */
    public void loadSample() {
        stopEditing();
        String error = Ui.checkWhole(countField.getText(), "Number of processes", 1, MAX_PROCESSES);
        Ui.markField(countField, error != null);
        if (error != null) {
            Ui.showErrors(this, Collections.singletonList(error));
            return;
        }
        int count = Integer.parseInt(countField.getText().trim());

        inputModel.setRowCount(0);
        for (String[] row : SampleData.processes(count)) {
            Object[] copy = new Object[inputModel.getColumnCount()];
            for (int c = 0; c < copy.length; c++) {
                copy[c] = row[c];   // SJF has 3 columns, so it simply skips the priority value
            }
            inputModel.addRow(copy);
        }
        clearMarks();
        clearOutput();
        status.setText("Random data loaded for " + count + (count == 1 ? " process" : " processes")
                + ". Press Run Simulation.");
    }

    /** Reset / Clear: back to an empty table of 5 processes and no output. */
    public void reset() {
        stopEditing();
        countField.setText("5");
        Ui.markField(countField, false);
        inputModel.setRowCount(0);
        setRowCount(5);
        clearMarks();
        clearOutput();
        status.setText("Enter the processes, then press Run Simulation.");
    }

    /** Set: change the number of rows, keeping what is already typed. */
    private void applyCount() {
        String error = Ui.checkWhole(countField.getText(), "Number of processes", 1, MAX_PROCESSES);
        Ui.markField(countField, error != null);
        if (error != null) {
            Ui.showErrors(this, Collections.singletonList(error));
            return;
        }
        setRowCount(Integer.parseInt(countField.getText().trim()));
        clearMarks();
    }

    private void setRowCount(int count) {
        stopEditing();
        while (inputModel.getRowCount() > count) {
            inputModel.removeRow(inputModel.getRowCount() - 1);
        }
        while (inputModel.getRowCount() < count) {
            Object[] row = new Object[inputModel.getColumnCount()];
            Arrays.fill(row, "");
            row[0] = "P" + (inputModel.getRowCount() + 1);
            inputModel.addRow(row);
        }
    }

    // =====================================================================
    // Input validation
    // =====================================================================

    /** Reads every row. Returns the processes, or null after showing every problem found. */
    private List<ProcessData> readInputs() {
        stopEditing();
        badCells.clear();
        List<String> errors = new ArrayList<String>();
        List<ProcessData> processes = new ArrayList<ProcessData>();
        Set<String> usedPids = new HashSet<String>();

        for (int row = 0; row < inputModel.getRowCount(); row++) {
            String pid = cell(row, 0);
            String who = pid.isEmpty() ? "Row " + (row + 1) : pid;
            if (pid.isEmpty()) {
                errors.add(who + ": PID is required.");
                badCells.add(row + ":0");
            } else if (!usedPids.add(pid.toUpperCase())) {
                errors.add("Row " + (row + 1) + ": PID " + pid + " is already used.");
                badCells.add(row + ":0");
            }
            int arrival = readWhole(row, 1, who, "Arrival time", 0, errors);
            int burst = readWhole(row, 2, who, "Burst time", 1, errors);
            int priority = usesPriority ? readWhole(row, 3, who, "Priority", 0, errors) : 0;
            processes.add(new ProcessData(pid, arrival, burst, priority));
        }

        inputTable.repaint();
        if (!errors.isEmpty()) {
            errorBox.setText("Fix " + errors.size() + (errors.size() == 1 ? " field" : " fields")
                    + " before running. Bad fields are outlined in red.");
            errorBox.setVisible(true);
            Ui.showErrors(this, errors);
            return null;
        }
        errorBox.setVisible(false);
        return processes;
    }

    /** Reads one whole-number cell; on a problem it records the message and marks the cell red. */
    private int readWhole(int row, int column, String who, String what, int min, List<String> errors) {
        String error = Ui.checkWhole(cell(row, column), what, min, MAX_VALUE);
        if (error != null) {
            errors.add(who + ": " + error);
            badCells.add(row + ":" + column);
            return 0;
        }
        return Integer.parseInt(cell(row, column));
    }

    private String cell(int row, int column) {
        Object value = inputModel.getValueAt(row, column);
        return value == null ? "" : value.toString().trim();
    }

    private void stopEditing() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }

    private void clearMarks() {
        badCells.clear();
        errorBox.setVisible(false);
        inputTable.repaint();
    }

    // =====================================================================
    // Output
    // =====================================================================

    private void showResult(CpuResult r) {
        List<ProcessData> processes = r.getProcesses();
        int n = processes.size();

        // Gantt chart and execution order
        gantt.setResult(r);
        timeInfo.setText("Time units 0" + Ui.DASH + r.totalTime() + Ui.DOT + "context switch = 0");
        List<String> order = new ArrayList<String>();
        List<String> idle = new ArrayList<String>();
        for (GanttBlock b : r.getGantt()) {
            if (b.isIdle()) {
                order.add("idle (" + b.start + Ui.DASH + b.end + ")");
                idle.add(b.start + Ui.DASH + b.end);
            } else {
                order.add(b.pid);
            }
        }
        orderText.setText("Execution order: " + String.join(" " + Ui.ARROW + " ", order));

        if (usesPriority) {
            StringBuilder log = new StringBuilder();
            for (String event : r.getEvents()) {
                log.append("\u2022 ").append(event).append('\n');
            }
            eventText.setText(log.length() == 0
                    ? "No preemptions: no process arrived with a strictly higher priority while another was running."
                    : log.toString().trim());
        }

        // Results table: one row per process (in input order) + the averages
        resultModel.setRowCount(0);
        for (ProcessData p : processes) {
            List<Object> row = new ArrayList<Object>();
            row.add(p.pid);
            row.add(p.arrival);
            row.add(p.burst);
            if (usesPriority) {
                row.add(p.priority);
            }
            row.add(r.firstRun(p));
            row.add(r.completion(p));
            row.add(r.turnaround(p));
            row.add(r.waiting(p));
            row.add(r.response(p));
            resultModel.addRow(row.toArray());
        }
        Object[] averages = new Object[resultModel.getColumnCount()];
        Arrays.fill(averages, "");
        averages[0] = "Average";
        averages[averages.length - 3] = Ui.fmt(r.averageTurnaround(), 2);
        averages[averages.length - 2] = Ui.fmt(r.averageWaiting(), 2);
        averages[averages.length - 1] = Ui.fmt(r.averageResponse(), 2);
        resultModel.addRow(averages);
        resultRenderer.summaryRow = resultModel.getRowCount() - 1;

        // Metric tiles, each with the numbers it came from
        setTile(0, Ui.fmt(r.averageWaiting(), 2), r.totalWaiting() + " " + Ui.DIVIDE + " " + n);
        setTile(1, Ui.fmt(r.averageTurnaround(), 2), r.totalTurnaround() + " " + Ui.DIVIDE + " " + n);
        setTile(2, Ui.fmt(r.averageResponse(), 2), r.totalResponse() + " " + Ui.DIVIDE + " " + n);
        setTile(3, Ui.fmt(r.utilization(), 2) + "%",
                r.busyTime() + " " + Ui.DIVIDE + " " + r.totalTime() + " " + Ui.TIMES + " 100");
        setTile(4, Ui.fmt(r.throughput(), 3),
                n + " " + Ui.DIVIDE + " " + r.totalTime() + " time units");

        String text = "Simulation complete" + Ui.DOT + n + (n == 1 ? " process" : " processes")
                + Ui.DOT + "total time " + r.totalTime() + Ui.DOT
                + (idle.isEmpty() ? "no idle time" : "CPU idle " + String.join(", ", idle));
        if (usesPriority) {
            int count = r.getEvents().size();
            text += Ui.DOT + count + (count == 1 ? " preemption" : " preemptions");
        }
        status.setText(text);
        revalidate();
        repaint();
    }

    private void clearOutput() {
        gantt.setResult(null);
        timeInfo.setText(" ");
        orderText.setText("Run the simulation to see the order of execution.");
        eventText.setText(" ");
        resultModel.setRowCount(0);
        resultRenderer.summaryRow = -1;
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

    /** Draws input cells normally, or red when the cell has an error. */
    private class InputRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            boolean bad = badCells.contains(row + ":" + column);
            setFont(Ui.font(column == 0 ? Font.BOLD : Font.PLAIN, 14));
            setForeground(Ui.TEXT);
            setBackground(bad ? Ui.ERROR_TINT : Color.WHITE);
            setBorder(bad
                    ? BorderFactory.createCompoundBorder(new LineBorder(Ui.ERROR, 2), new EmptyBorder(0, 6, 0, 6))
                    : new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }
}
