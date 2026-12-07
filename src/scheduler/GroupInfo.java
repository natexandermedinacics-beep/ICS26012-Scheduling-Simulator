package scheduler;

/**
 * Group details shown on the main menu, the About screen and each module's header.
 * EDIT THIS FILE to put in the repository link.
 */
public final class GroupInfo {
    private GroupInfo() { }

    public static final String SECTION = "3ITG";
    public static final String COURSE = "ICS26012 \u2013 Operating Systems";
    public static final String TERM = "1st Sem, AY 2026\u20132027";
    public static final String REPOSITORY = "[GitHub link]";

    /** One row per member, in alphabetical order by surname: name, coordination role, assigned algorithm. */
    public static final String[][] MEMBERS = {
        {"Balite, Joaquin Andrei P.", "Video Lead", "Shortest Job First (Non-preemptive)"},
        {"Cabigao, Christian Miguel C.", "Documentation Lead", "LOOK"},
        {"Medina, Nate Xander L.", "Leader", "C-LOOK"},
        {"Tuano, Carl Marco G.", "Testing Lead", "Priority (Preemptive)"},
    };

    public static final int SJF = 0;
    public static final int PRIORITY = 1;
    public static final int LOOK = 2;
    public static final int CLOOK = 3;

    /** Row in MEMBERS of each algorithm's owner, in the order SJF, PRIORITY, LOOK, CLOOK. */
    private static final int[] OWNER_ROW = {0, 3, 1, 2};

    /** Name of the member who owns the given algorithm (use the constants above). */
    public static String ownerOf(int algorithm) {
        return MEMBERS[OWNER_ROW[algorithm]][0];
    }
}
