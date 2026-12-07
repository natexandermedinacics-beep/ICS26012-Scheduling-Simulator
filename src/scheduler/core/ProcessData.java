package scheduler.core;

/**
 * One process as typed by the user. Only the input values live here;
 * the results of a run (start, completion, ...) are kept in CpuResult.
 */
public class ProcessData {
    public final String pid;
    public final int arrival;
    public final int burst;
    public final int priority; // used only by Priority scheduling (lower number = higher priority)

    public ProcessData(String pid, int arrival, int burst, int priority) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
    }

    /**
     * Tie-break rule from section 4.3: the earlier arrival goes first, then the lower PID.
     * Returns a negative number when a goes before b.
     */
    public static int compareArrivalThenPid(ProcessData a, ProcessData b) {
        if (a.arrival != b.arrival) {
            return Integer.compare(a.arrival, b.arrival);
        }
        return comparePid(a.pid, b.pid);
    }

    /** Compares PIDs by the number inside them, so P2 comes before P10. */
    public static int comparePid(String a, String b) {
        long numberA = pidNumber(a);
        long numberB = pidNumber(b);
        if (numberA != numberB) {
            return Long.compare(numberA, numberB);
        }
        return a.compareToIgnoreCase(b);
    }

    private static long pidNumber(String pid) {
        String digits = pid.replaceAll("[^0-9]", "");
        if (digits.isEmpty() || digits.length() > 15) {
            return Long.MAX_VALUE; // no number in the PID: it sorts after numbered PIDs, then by text
        }
        return Long.parseLong(digits);
    }
}
