package scheduler.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything a CPU scheduling run produces.
 * The algorithm fills in the Gantt chart and when each process first ran and finished.
 * This class then works out every metric with the SAME formulas for both CPU algorithms
 * (section 4.3), so the two modules can never compute an average differently.
 */
public class CpuResult {
    private final List<ProcessData> processes;
    private final List<GanttBlock> gantt = new ArrayList<GanttBlock>();
    private final List<String> events = new ArrayList<String>();
    private final Map<ProcessData, Integer> firstRun = new HashMap<ProcessData, Integer>();
    private final Map<ProcessData, Integer> finish = new HashMap<ProcessData, Integer>();

    public CpuResult(List<ProcessData> processes) {
        this.processes = new ArrayList<ProcessData>(processes);
    }

    // ------------------------------------------------------------------
    // Called by the algorithms while they simulate
    // ------------------------------------------------------------------

    /** Adds CPU time for a process to the Gantt chart. */
    public void addRun(ProcessData p, int start, int end) {
        addBlock(p.pid, start, end);
    }

    /** Adds an idle period (no process ready) to the Gantt chart. */
    public void addIdle(int start, int end) {
        addBlock(null, start, end);
    }

    /** Joins the new time to the previous bar when it is the same process (or idle) with no gap. */
    private void addBlock(String pid, int start, int end) {
        if (!gantt.isEmpty()) {
            GanttBlock last = gantt.get(gantt.size() - 1);
            boolean samePid = (last.pid == null) ? pid == null : last.pid.equals(pid);
            if (last.end == start && samePid) {
                last.end = end;
                return;
            }
        }
        gantt.add(new GanttBlock(pid, start, end));
    }

    /** Remembers the first time a process gets the CPU (needed for response time). */
    public void recordStart(ProcessData p, int time) {
        if (!firstRun.containsKey(p)) {
            firstRun.put(p, time);
        }
    }

    /** Remembers when a process finishes (its completion time). */
    public void recordFinish(ProcessData p, int time) {
        finish.put(p, time);
    }

    /** A note for the screen, for example a preemption. */
    public void addEvent(String text) {
        events.add(text);
    }

    // ------------------------------------------------------------------
    // Read by the screen
    // ------------------------------------------------------------------

    public List<ProcessData> getProcesses() { return processes; }
    public List<GanttBlock> getGantt() { return gantt; }
    public List<String> getEvents() { return events; }

    public int firstRun(ProcessData p) { return firstRun.get(p); }
    public int completion(ProcessData p) { return finish.get(p); }

    /** Turnaround = Completion - Arrival */
    public int turnaround(ProcessData p) { return completion(p) - p.arrival; }

    /** Waiting = Turnaround - Burst */
    public int waiting(ProcessData p) { return turnaround(p) - p.burst; }

    /** Response = First CPU time - Arrival */
    public int response(ProcessData p) { return firstRun(p) - p.arrival; }

    public int totalTurnaround() {
        int sum = 0;
        for (ProcessData p : processes) sum += turnaround(p);
        return sum;
    }

    public int totalWaiting() {
        int sum = 0;
        for (ProcessData p : processes) sum += waiting(p);
        return sum;
    }

    public int totalResponse() {
        int sum = 0;
        for (ProcessData p : processes) sum += response(p);
        return sum;
    }

    public double averageTurnaround() { return totalTurnaround() / (double) processes.size(); }
    public double averageWaiting() { return totalWaiting() / (double) processes.size(); }
    public double averageResponse() { return totalResponse() / (double) processes.size(); }

    /** Time starts at 0, so the total time is where the last bar of the Gantt chart ends. */
    public int totalTime() {
        return gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).end;
    }

    /** Time the CPU was busy = sum of all burst times. */
    public int busyTime() {
        int sum = 0;
        for (ProcessData p : processes) sum += p.burst;
        return sum;
    }

    /** Utilization = busy time / total time x 100 */
    public double utilization() { return busyTime() * 100.0 / totalTime(); }

    /** Throughput = processes / total time */
    public double throughput() { return processes.size() / (double) totalTime(); }
}
