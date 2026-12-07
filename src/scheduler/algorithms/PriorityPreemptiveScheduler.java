/*
 * ============================================================================
 *  Priority Scheduling - Preemptive
 *  Owner : Tuano, Carl Marco G. (Testing Lead)
 *  ICS26012 Operating Systems - CPU and Disk Scheduling Simulator
 * ----------------------------------------------------------------------------
 *  How it works
 *   1. The simulation moves forward one time unit at a time, so a newly
 *      arrived process can take the CPU at the exact moment it arrives.
 *   2. At each time unit, look at the processes that have arrived and are not
 *      finished. The best one has the LOWEST priority number
 *      (lower number = higher priority). Ties: earlier arrival first, then the
 *      lower PID (section 4.3). There is no aging.
 *   3. Preemption: the running process loses the CPU only if the best waiting
 *      process has a STRICTLY higher priority (a smaller number). An equal
 *      priority never preempts.
 *   4. The chosen process runs for one time unit. When its remaining time
 *      reaches 0, it is finished.
 *   5. If no process is ready, the CPU is idle for that time unit.
 * ============================================================================
 */
package scheduler.algorithms;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import scheduler.core.CpuResult;
import scheduler.core.CpuScheduler;
import scheduler.core.ProcessData;

public class PriorityPreemptiveScheduler implements CpuScheduler {

    @Override
    public String getName() {
        return "Priority Scheduling";
    }

    @Override
    public boolean usesPriority() {
        return true;
    }

    @Override
    public CpuResult schedule(List<ProcessData> processes) {
        CpuResult result = new CpuResult(processes);

        // Remaining burst time of every process.
        Map<ProcessData, Integer> remaining = new HashMap<ProcessData, Integer>();
        for (ProcessData p : processes) {
            remaining.put(p, p.burst);
        }

        int time = 0;              // time starts at 0 (section 4.3)
        int finished = 0;
        ProcessData running = null; // process that used the CPU in the previous time unit

        while (finished < processes.size()) {
            // Step 1: find the highest-priority process that has arrived and is not finished.
            ProcessData best = null;
            for (ProcessData p : processes) {
                if (p.arrival <= time && remaining.get(p) > 0 && (best == null || comesBefore(p, best))) {
                    best = p;
                }
            }

            // Step 2: nothing is ready, so the CPU is idle for this time unit.
            if (best == null) {
                result.addIdle(time, time + 1);
                time++;
                running = null;
                continue;
            }

            // Step 3: preemption rule. Switch only if the new process has a STRICTLY
            // higher priority (smaller number); otherwise the running process keeps the CPU.
            if (running != null && best != running) {
                if (best.priority < running.priority) {
                    int left = remaining.get(running);
                    result.addEvent("t = " + time + ": " + best.pid + " (priority " + best.priority
                            + ") preempts " + running.pid + " (priority " + running.priority + "). "
                            + running.pid + " has " + left + (left == 1 ? " unit" : " units") + " left.");
                } else {
                    best = running;
                }
            }

            // Step 4: run the chosen process for one time unit.
            result.recordStart(best, time);
            result.addRun(best, time, time + 1);
            remaining.put(best, remaining.get(best) - 1);
            time++;

            if (remaining.get(best) == 0) {
                result.recordFinish(best, time);
                finished++;
                running = null;
            } else {
                running = best;
            }
        }
        return result;
    }

    /** True when a is preferred over b: lower priority number, then earlier arrival, then lower PID. */
    private boolean comesBefore(ProcessData a, ProcessData b) {
        if (a.priority != b.priority) {
            return a.priority < b.priority;
        }
        return ProcessData.compareArrivalThenPid(a, b) < 0;
    }
}
