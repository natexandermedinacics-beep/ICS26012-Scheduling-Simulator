/*
 * ============================================================================
 *  C-LOOK (Circular LOOK) Disk Scheduling
 *  Owner : Medina, Nate Xander L. (Leader)
 *  ICS26012 Operating Systems - CPU and Disk Scheduling Simulator
 * ----------------------------------------------------------------------------
 *  How it works
 *   1. Split the requests the same way as LOOK: the ones in the starting
 *      direction (including any request exactly at the head) and the rest.
 *   2. Serve the first group in the direction of travel, nearest first.
 *   3. After the last request in that direction, JUMP to the farthest request
 *      on the other side (the lowest one when moving up, the highest one when
 *      moving down). No request is served during the jump.
 *   4. Keep moving in the SAME direction and serve the remaining requests.
 *   5. The jump distance is counted in the total head movement and is drawn
 *      as a dashed line in the head path (section 4.3).
 * ============================================================================
 */
package scheduler.algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import scheduler.core.DiskResult;
import scheduler.core.DiskScheduler;

public class CLookScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "C-LOOK";
    }

    @Override
    public DiskResult schedule(List<Integer> requests, int head, int diskSize, boolean towardHigher) {
        // Step 1: split the requests into the side we move toward first and the side behind us.
        List<Integer> firstSweep = new ArrayList<Integer>();
        List<Integer> afterJump = new ArrayList<Integer>();
        for (int cylinder : requests) {
            boolean ahead = towardHigher ? cylinder >= head : cylinder <= head;
            if (ahead) {
                firstSweep.add(cylinder);
            } else {
                afterJump.add(cylinder);
            }
        }

        // Step 2: both groups are served in the SAME direction of travel.
        Collections.sort(firstSweep);
        Collections.sort(afterJump);
        if (!towardHigher) {
            Collections.reverse(firstSweep);   // moving down: high to low
            Collections.reverse(afterJump);    // jump to the highest request, keep moving down
        }

        // Step 3: sweep the first side, jump to the far end of the other side, sweep it the same way.
        List<Integer> order = new ArrayList<Integer>(firstSweep);
        order.addAll(afterJump);

        // The step that is the return jump (-1 when no jump is needed).
        int jumpStep = afterJump.isEmpty() ? -1 : firstSweep.size();
        return new DiskResult(head, diskSize, towardHigher, order, jumpStep, jumpStep >= 0);
    }
}
