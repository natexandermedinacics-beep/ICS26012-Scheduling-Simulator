/*
 * ============================================================================
 *  LOOK Disk Scheduling
 *  Owner : Cabigao, Christian Miguel C. (Documentation Lead)
 *  ICS26012 Operating Systems - CPU and Disk Scheduling Simulator
 * ----------------------------------------------------------------------------
 *  How it works
 *   1. Split the requests into two groups: the ones in the starting direction
 *      (including any request exactly at the head) and the ones behind the head.
 *   2. Serve the first group in the direction of travel, nearest first.
 *   3. Turn around at the LAST request in that direction. LOOK does not travel
 *      to the physical end of the disk (that would be SCAN).
 *   4. Serve the other group on the way back, nearest first.
 *   5. After sorting, duplicate requests sit next to each other, so they are
 *      served one after another with zero movement (section 4.3).
 * ============================================================================
 */
package scheduler.algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import scheduler.core.DiskResult;
import scheduler.core.DiskScheduler;

public class LookScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "LOOK";
    }

    @Override
    public DiskResult schedule(List<Integer> requests, int head, int diskSize, boolean towardHigher) {
        // Step 1: split the requests into the side we move toward first and the side behind us.
        List<Integer> firstSweep = new ArrayList<Integer>();
        List<Integer> secondSweep = new ArrayList<Integer>();
        for (int cylinder : requests) {
            boolean ahead = towardHigher ? cylinder >= head : cylinder <= head;
            if (ahead) {
                firstSweep.add(cylinder);
            } else {
                secondSweep.add(cylinder);
            }
        }

        // Step 2: sort each side in the order the head will meet it (nearest first).
        Collections.sort(firstSweep);
        Collections.sort(secondSweep);
        if (towardHigher) {
            Collections.reverse(secondSweep);   // going up: low to high, then back down: high to low
        } else {
            Collections.reverse(firstSweep);    // going down: high to low, then back up: low to high
        }

        // Step 3: sweep the first side, turn around at its last request, then sweep the other side.
        List<Integer> order = new ArrayList<Integer>(firstSweep);
        order.addAll(secondSweep);

        // The step where the head turns back (-1 when every request was on one side).
        int turnStep = (firstSweep.isEmpty() || secondSweep.isEmpty()) ? -1 : firstSweep.size();
        return new DiskResult(head, diskSize, towardHigher, order, turnStep, false);
    }
}
