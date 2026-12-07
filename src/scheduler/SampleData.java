package scheduler;

import java.util.Arrays;
import java.util.Random;

/**
 * Random values for the "Load Sample Data" button.
 * Every click makes a NEW problem with the number of processes (CPU) or requests (disk)
 * typed on the screen. Change the ranges below for bigger or smaller numbers.
 * The program only uses these values as input; every result is still computed by the algorithms.
 */
public final class SampleData {
    private SampleData() { }

    private static final Random RANDOM = new Random();

    public static final int MAX_BURST = 10;     // burst times are 1 to 10
    public static final int MAX_PRIORITY = 5;   // priorities are 1 to 5 (lower number = higher priority)

    /**
     * Random processes P1..Pn, each row {PID, arrival time, burst time, priority}.
     * Arrival times fall between 0 and 2n and are sorted so P1 arrives first, like a textbook
     * problem. The spread lets both idle time and simultaneous arrivals happen.
     * (SJF simply ignores the priority column.)
     */
    public static String[][] processes(int count) {
        int[] arrivals = new int[count];
        for (int i = 0; i < count; i++) {
            arrivals[i] = RANDOM.nextInt(2 * count + 1);
        }
        Arrays.sort(arrivals);

        String[][] rows = new String[count][];
        for (int i = 0; i < count; i++) {
            rows[i] = new String[] {
                "P" + (i + 1),
                String.valueOf(arrivals[i]),
                String.valueOf(1 + RANDOM.nextInt(MAX_BURST)),
                String.valueOf(1 + RANDOM.nextInt(MAX_PRIORITY)),
            };
        }
        return rows;
    }

    /** Random cylinder requests from 0 to diskSize - 1, written as "98, 183, 37, ...". */
    public static String requests(int count, int diskSize) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(RANDOM.nextInt(diskSize));
        }
        return text.toString();
    }

    /** Random starting head position from 0 to diskSize - 1. */
    public static int head(int diskSize) {
        return RANDOM.nextInt(diskSize);
    }
}
