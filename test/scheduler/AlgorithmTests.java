package scheduler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import scheduler.algorithms.CLookScheduler;
import scheduler.algorithms.LookScheduler;
import scheduler.algorithms.PriorityPreemptiveScheduler;
import scheduler.algorithms.SjfScheduler;
import scheduler.core.CpuResult;
import scheduler.core.DiskResult;
import scheduler.core.GanttBlock;
import scheduler.core.ProcessData;

/**
 * Self-check of the four algorithms against hand-solved answers and the edge cases in rubric G2
 * (idle CPU, simultaneous arrivals, ties, a single process, head at a boundary, duplicate requests).
 * Not part of the JAR. Run it after building:  java -cp out scheduler.AlgorithmTests
 */
public class AlgorithmTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        // ---------- SJF (non-preemptive): sample used in the mockups ----------
        CpuResult sjf = new SjfScheduler().schedule(processes(new int[][] {
            {0, 5, 0}, {1, 3, 0}, {2, 1, 0}, {3, 2, 0}, {15, 4, 0}}));
        check("SJF Gantt", gantt(sjf), "P1 0-5, P3 5-6, P4 6-8, P2 8-11, Idle 11-15, P5 15-19");
        check("SJF avg waiting", two(sjf.averageWaiting()), "2.60");
        check("SJF avg turnaround", two(sjf.averageTurnaround()), "5.60");
        check("SJF avg response", two(sjf.averageResponse()), "2.60");
        check("SJF utilization", two(sjf.utilization()), "78.95");
        check("SJF throughput", three(sjf.throughput()), "0.263");

        // SJF edge cases
        check("SJF tie on burst and arrival -> lower PID",
                gantt(new SjfScheduler().schedule(Arrays.asList(p("P2", 0, 3, 0), p("P1", 0, 3, 0)))),
                "P1 0-3, P2 3-6");
        check("SJF tie on burst -> earlier arrival",
                gantt(new SjfScheduler().schedule(Arrays.asList(p("P1", 0, 4, 0), p("P2", 2, 2, 0), p("P3", 1, 2, 0)))),
                "P1 0-4, P3 4-6, P2 6-8");
        check("SJF PID number order (P2 before P10)",
                gantt(new SjfScheduler().schedule(Arrays.asList(p("P10", 0, 2, 0), p("P2", 0, 2, 0)))),
                "P2 0-2, P10 2-4");
        CpuResult single = new SjfScheduler().schedule(Arrays.asList(p("P1", 4, 2, 0)));
        check("SJF single process, CPU idle first", gantt(single), "Idle 0-4, P1 4-6");
        check("SJF single process utilization", two(single.utilization()), "33.33");

        // ---------- Priority (preemptive): sample used in the mockups ----------
        CpuResult pri = new PriorityPreemptiveScheduler().schedule(processes(new int[][] {
            {0, 4, 3}, {1, 3, 1}, {2, 2, 4}, {3, 1, 2}, {12, 2, 1}}));
        check("Priority Gantt", gantt(pri), "P1 0-1, P2 1-4, P4 4-5, P1 5-8, P3 8-10, Idle 10-12, P5 12-14");
        check("Priority avg waiting", two(pri.averageWaiting()), "2.20");
        check("Priority avg turnaround", two(pri.averageTurnaround()), "4.60");
        check("Priority avg response", two(pri.averageResponse()), "1.40");
        check("Priority utilization", two(pri.utilization()), "85.71");
        check("Priority throughput", three(pri.throughput()), "0.357");
        check("Priority preemptions", String.valueOf(pri.getEvents().size()), "1");

        // Priority edge cases
        check("Priority equal priority does not preempt",
                gantt(new PriorityPreemptiveScheduler().schedule(Arrays.asList(p("P1", 0, 3, 2), p("P2", 1, 2, 2)))),
                "P1 0-3, P2 3-5");
        check("Priority simultaneous arrivals, same priority -> lower PID",
                gantt(new PriorityPreemptiveScheduler().schedule(Arrays.asList(p("P3", 0, 2, 1), p("P1", 0, 2, 1)))),
                "P1 0-2, P3 2-4");
        check("Priority higher priority preempts at arrival",
                gantt(new PriorityPreemptiveScheduler().schedule(Arrays.asList(p("P1", 0, 5, 5), p("P2", 2, 1, 0)))),
                "P1 0-2, P2 2-3, P1 3-6");

        // ---------- LOOK and C-LOOK: same queue ----------
        List<Integer> queue = Arrays.asList(98, 183, 37, 122, 14, 124, 65, 67);
        DiskResult look = new LookScheduler().schedule(queue, 53, 200, true);
        check("LOOK order (up)", Arrays.toString(look.order), "[65, 67, 98, 122, 124, 183, 37, 14]");
        check("LOOK total (up)", String.valueOf(look.total), "299");
        check("LOOK average seek (up)", two(look.averageSeek()), "37.38");

        DiskResult clook = new CLookScheduler().schedule(queue, 53, 200, true);
        check("C-LOOK order (up)", Arrays.toString(clook.order), "[65, 67, 98, 122, 124, 183, 14, 37]");
        check("C-LOOK total (up)", String.valueOf(clook.total), "322");
        check("C-LOOK average seek (up)", two(clook.averageSeek()), "40.25");
        check("C-LOOK jump", clook.specialStep + ":" + clook.moves[clook.specialStep], "6:169");

        DiskResult lookDown = new LookScheduler().schedule(queue, 53, 200, false);
        check("LOOK order (down)", Arrays.toString(lookDown.order), "[37, 14, 65, 67, 98, 122, 124, 183]");
        check("LOOK total (down)", String.valueOf(lookDown.total), "208");

        DiskResult clookDown = new CLookScheduler().schedule(queue, 53, 200, false);
        check("C-LOOK order (down)", Arrays.toString(clookDown.order), "[37, 14, 183, 124, 122, 98, 67, 65]");
        check("C-LOOK total (down)", String.valueOf(clookDown.total), "326");

        // Disk edge cases
        DiskResult boundary = new LookScheduler().schedule(Arrays.asList(50, 10, 50, 0), 0, 100, false);
        check("LOOK head at 0, duplicates served back to back",
                Arrays.toString(boundary.order) + " total " + boundary.total, "[0, 10, 50, 50] total 50");
        DiskResult oneSide = new CLookScheduler().schedule(Arrays.asList(20, 10), 53, 200, true);
        check("C-LOOK nothing ahead -> jumps first",
                Arrays.toString(oneSide.order) + " total " + oneSide.total, "[10, 20] total 53");
        DiskResult atHead = new CLookScheduler().schedule(Arrays.asList(199, 53, 0), 53, 200, true);
        check("C-LOOK request at the head served first",
                Arrays.toString(atHead.order) + " total " + atHead.total, "[53, 199, 0] total 345");

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---- helpers ----

    private static ProcessData p(String pid, int arrival, int burst, int priority) {
        return new ProcessData(pid, arrival, burst, priority);
    }

    /** Rows of {arrival, burst, priority}; PIDs become P1, P2, ... */
    private static List<ProcessData> processes(int[][] rows) {
        List<ProcessData> list = new ArrayList<ProcessData>();
        for (int i = 0; i < rows.length; i++) {
            list.add(p("P" + (i + 1), rows[i][0], rows[i][1], rows[i][2]));
        }
        return list;
    }

    private static String gantt(CpuResult result) {
        List<String> parts = new ArrayList<String>();
        for (GanttBlock b : result.getGantt()) {
            parts.add((b.isIdle() ? "Idle" : b.pid) + " " + b.start + "-" + b.end);
        }
        return String.join(", ", parts);
    }

    private static String two(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static String three(double value) {
        return String.format(Locale.US, "%.3f", value);
    }

    private static void check(String name, String actual, String expected) {
        if (actual.equals(expected)) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + "\n      expected: " + expected + "\n      actual:   " + actual);
        }
    }
}
