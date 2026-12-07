package scheduler.core;

import java.util.List;

/**
 * Shared interface for the disk scheduling algorithms (section 4.4).
 * Every disk module takes the same input and returns a DiskResult.
 */
public interface DiskScheduler {

    /** Name shown on the screen, for example "LOOK". */
    String getName();

    /**
     * Decides the order in which the requests are served.
     *
     * @param requests     cylinder numbers in the order they were typed
     * @param head         initial head position
     * @param diskSize     number of cylinders (they run from 0 to diskSize - 1)
     * @param towardHigher true when the head starts moving toward higher cylinder numbers
     */
    DiskResult schedule(List<Integer> requests, int head, int diskSize, boolean towardHigher);
}
