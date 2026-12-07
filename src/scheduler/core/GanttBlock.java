package scheduler.core;

/** One bar of the Gantt chart: a process (or the idle CPU) from start to end. */
public class GanttBlock {
    public final String pid; // null means the CPU is idle
    public final int start;
    public int end;          // CpuResult makes a block longer when the same process keeps running

    public GanttBlock(String pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public boolean isIdle() {
        return pid == null;
    }
}
