package scheduler.core;

import java.util.List;

/**
 * Shared interface for the CPU scheduling algorithms (section 4.4).
 * Every CPU module takes the same input and returns a CpuResult, so the screen
 * can run any of them without knowing how they work inside.
 */
public interface CpuScheduler {

    /** Name shown on the screen, for example "Shortest Job First (SJF)". */
    String getName();

    /** True when the algorithm needs the Priority column. */
    boolean usesPriority();

    /** Runs the algorithm and returns the Gantt chart and the start/finish time of every process. */
    CpuResult schedule(List<ProcessData> processes);
}
