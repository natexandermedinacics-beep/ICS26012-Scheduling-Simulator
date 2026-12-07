package scheduler.core;

import java.util.List;

/**
 * Everything a disk scheduling run produces.
 * The algorithm only decides the ORDER of service. This class works out the head movement
 * of every step with the same rule for both disk algorithms (section 4.3):
 * movement = |next position - current position|, starting from the initial head position.
 */
public class DiskResult {
    public final int head;
    public final int diskSize;
    public final boolean towardHigher;
    public final int[] order;       // cylinders in the order they are served
    public final int[] moves;       // head movement of each step
    public final int total;         // total head movement
    public final int specialStep;   // step where LOOK turns back or C-LOOK jumps (-1 = none)
    public final boolean jump;      // true when specialStep is a C-LOOK return jump

    public DiskResult(int head, int diskSize, boolean towardHigher, List<Integer> served,
                      int specialStep, boolean jump) {
        this.head = head;
        this.diskSize = diskSize;
        this.towardHigher = towardHigher;
        this.specialStep = specialStep;
        this.jump = jump;
        this.order = new int[served.size()];
        this.moves = new int[served.size()];

        int position = head;
        int sum = 0;
        for (int i = 0; i < order.length; i++) {
            order[i] = served.get(i);
            moves[i] = Math.abs(order[i] - position);
            sum += moves[i];
            position = order[i];
        }
        this.total = sum;
    }

    /** Where the head was before step i (step 0 starts at the initial head position). */
    public int from(int step) {
        return step == 0 ? head : order[step - 1];
    }

    /** Average seek distance = total head movement / number of requests */
    public double averageSeek() {
        return total / (double) order.length;
    }
}
