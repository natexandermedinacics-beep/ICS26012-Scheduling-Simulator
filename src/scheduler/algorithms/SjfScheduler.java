/*
 * ============================================================================
 *  Shortest Job First (SJF) - Non-preemptive
 *  Owner : Balite, Joaquin Andrei P. (Video Lead)
 *  ICS26012 Operating Systems - CPU and Disk Scheduling Simulator
 * ----------------------------------------------------------------------------
 *  How it works
 *   1. At the current time, look only at processes that have already arrived.
 *   2. Pick the one with the SHORTEST burst time.
 *      Ties: earlier arrival first, then the lower PID (section 4.3).
 *   3. Non-preemptive: the chosen process runs its whole burst without stopping,
 *      even if a shorter process arrives in the meantime.
 *   4. If no process has arrived yet, the CPU is idle until the next arrival.
 *      The idle time is shown in the Gantt chart.
 *   5. Repeat until every process is finished.
 * ============================================================================
 */
package scheduler.algorithms;

import java.util.ArrayList;
import java.util.List;
import scheduler.core.CpuResult;
import scheduler.core.CpuScheduler;
import scheduler.core.ProcessData;

public class SjfScheduler implements CpuScheduler {

    @Override
    public String getName() {
        return "Shortest Job First (SJF)";
    }

    @Override
    public boolean usesPriority() {
        return false;
    }

    @Override
    public CpuResult schedule(List<ProcessData> processes) {
        CpuResult result = new CpuResult(processes);
        List<ProcessData> notDone = new ArrayList<ProcessData>(processes);
        int time = 0; // time starts at 0 (section 4.3)

        while (!notDone.isEmpty()) {
            // Step 1: among the processes that have arrived, find the shortest burst.
            ProcessData next = null;
            for (ProcessData p : notDone) {
                if (p.arrival <= time && (next == null || comesBefore(p, next))) {
                    next = p;
                }
            }

            // Step 2: nothing has arrived yet, so the CPU stays idle until the next arrival.
            if (next == null) {
                int nextArrival = Integer.MAX_VALUE;
                for (ProcessData p : notDone) {
                    nextArrival = Math.min(nextArrival, p.arrival);
                }
                result.addIdle(time, nextArrival);
                time = nextArrival;
                continue;
            }

            // Step 3: non-preemptive, so the chosen process runs its whole burst.
            result.recordStart(next, time);
            result.addRun(next, time, time + next.burst);
            time += next.burst;
            result.recordFinish(next, time);
            notDone.remove(next);
        }
        return result;
    }

    /** True when a should run before b: shorter burst, then earlier arrival, then lower PID. */
    private boolean comesBefore(ProcessData a, ProcessData b) {
        if (a.burst != b.burst) {
            return a.burst < b.burst;
        }
        return ProcessData.compareArrivalThenPid(a, b) < 0;
    }
}
