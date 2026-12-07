# CPU & Disk Scheduling Simulator

ICS26012 – Operating Systems · Alternative Assessment · Section 3ITG

A Java Swing program that simulates four scheduling algorithms and shows every result so it can be checked against a hand solution:

| Member | Coordination Role | Assigned Algorithm |
| --- | --- | --- |
| Balite, Joaquin Andrei P. | Video Lead | Shortest Job First (Non-preemptive) |
| Cabigao, Christian Miguel C. | Documentation Lead | LOOK |
| Medina, Nate Xander L. | Leader | C-LOOK |
| Tuano, Carl Marco G. | Testing Lead | Priority (Preemptive) |

Repository: [GitHub link]

## Requirements

- Java 8 or newer (JDK or JRE). Nothing else to install. No database or internet connection is needed.
- The included JAR was compiled for Java 8 (class file version 52), so it runs on Java 8, 11, 17, 21 and later.
- Uses only the Java standard library (Swing for the interface).

## How to run

- Double-click `SchedulingSimulator.jar`, or
- open a terminal in this folder and run: `java -jar SchedulingSimulator.jar`

## How to build from source

You need a JDK (the `javac` and `jar` commands).

- **Windows:** double-click `build.bat` (or run it in Command Prompt).
- **macOS / Linux:** run `sh build.sh`.

Both scripts compile everything in `src` into the `out` folder and create `SchedulingSimulator.jar` with `scheduler.Main` as the main class.

**VS Code:** install Microsoft's *Extension Pack for Java*, open this folder, then open `src/scheduler/Main.java` and click **Run**. The `.vscode/settings.json` file already points VS Code at the `src` and `test` folders.

## Project structure

```
src/scheduler/
  Main.java                  program entry point
  GroupInfo.java             section, members, roles, repository link (EDIT: repository link)
  SampleData.java            random data for "Load Sample Data" (change the ranges here if needed)
  core/                      shared interfaces and data classes agreed by the group
    CpuScheduler.java        interface every CPU algorithm implements
    DiskScheduler.java       interface every disk algorithm implements
    ProcessData.java         one process (PID, arrival, burst, priority) + tie-break rule
    GanttBlock.java          one bar of the Gantt chart
    CpuResult.java           Gantt chart + all CPU formulas (same for both CPU algorithms)
    DiskResult.java          order of service + head movement (same for both disk algorithms)
  algorithms/                one class per algorithm, each with its owner in the header comment
    SjfScheduler.java
    PriorityPreemptiveScheduler.java
    LookScheduler.java
    CLookScheduler.java
  ui/                        the screens (no scheduling logic here)
    MainFrame.java           the window; plugs the four modules into the menu
    MenuPanel.java           main menu (About, Exit)
    AboutPanel.java          section, course, term and members
    CpuPanel.java            screen shared by SJF and Priority
    DiskPanel.java           screen shared by LOOK and C-LOOK
    GanttChartPanel.java     draws the Gantt chart on a time scale
    HeadPathPanel.java       draws the graph of the head's path
    Ui.java                  colours, fonts, buttons, tables, input check helper
test/scheduler/
  AlgorithmTests.java        self-check against hand-solved answers (not part of the JAR)
```

The algorithm classes never touch the screen, so each module can be tested on its own (section 4.4).

## Before you submit

1. Put your repository link in `GroupInfo.java` (section, member names and roles are already filled in).
2. Check each algorithm against the facilitator's practice problem sets by typing them in and comparing with the answer keys (Appendix C).
3. Put the repository link in `GroupInfo.java` and at the top of this README.
4. Rebuild the JAR with `build.bat` / `build.sh` and test it on a lab computer.

## Self-check

After building, run the algorithm tests (they cover the samples plus idle CPU, ties, simultaneous arrivals, a single process, a head at the boundary and duplicate requests):

```
javac -d out -cp out test/scheduler/AlgorithmTests.java
java -cp out scheduler.AlgorithmTests
```

## Conventions followed (section 4.3)

- Time starts at 0 in whole time units. When no process is ready, the CPU is idle and the idle interval is shown in the Gantt chart. Context-switch time is 0.
- CPU ties (burst time or priority) go to the earlier arrival, then the lower PID (P2 before P10).
- Priority: a lower number means a higher priority. No aging. Preemptive Priority preempts only if the new priority is strictly higher.
- Turnaround = Completion − Arrival. Waiting = Turnaround − Burst. Response = First CPU time − Arrival. Utilization = busy time ÷ total time × 100. Throughput = processes ÷ total time.
- Cylinders run from 0 to N−1 (default N = 200). Head movement is the sum of the absolute differences between successive head positions, starting from the initial head position.
- Duplicate requests are served one after another (zero movement). A request exactly at the head is served first.
- LOOK turns around at the last pending request; C-LOOK jumps at the last pending request. The C-LOOK return jump is counted in total head movement and drawn dashed in the head path.
- Averages are shown with 2 decimals, throughput with 3.

## Load Sample Data

Every click makes a new random problem:

- **CPU screens:** as many processes as the *Number of processes* field says (1–20). PIDs are P1, P2, ...; arrival times are 0 to 2 × the number of processes (sorted so P1 arrives first); burst times are 1–10; priorities are 1–5.
- **Disk screens:** as many requests as the *Number of requests* field says (1–50), each between 0 and disk size − 1, plus a random initial head position. The chosen direction is kept.

Press **Run Simulation** after loading. The ranges are set at the top of `SampleData.java`.

## Input limits and validation messages

| Module | Limit / problem | Message shown |
| --- | --- | --- |
| CPU | Number of processes empty, not a whole number, or outside 1–20 | Number of processes is required. / must be a whole number. / must be from 1 to 20. |
| CPU | PID empty or used twice | Row 3: PID is required. / Row 3: PID P2 is already used. |
| CPU | Arrival time empty, not a whole number, or outside 0–999 | P4: Arrival time is required. / must be a whole number. / must be from 0 to 999. |
| CPU | Burst time empty, not a whole number, or outside 1–999 | P2: Burst time is required. / must be a whole number. / must be from 1 to 999. |
| Priority | Priority empty, not a whole number, or outside 0–999 | P1: Priority is required. / must be a whole number. / must be from 0 to 999. |
| Disk | Number of requests (for Load Sample Data) empty, not a whole number, or outside 1–50 | Number of requests is required. / must be a whole number. / must be from 1 to 50. |
| Disk | Disk size empty, not a whole number, or outside 1–10000 | Disk size is required. / must be a whole number. / must be from 1 to 10000. |
| Disk | Head position empty, not a whole number, or outside the disk | Initial head position is required. / must be a whole number. / must be from 0 to 199. |
| Disk | Queue empty | Enter at least one cylinder request. |
| Disk | More than 50 requests | Enter at most 50 requests (you entered 51). |
| Disk | A request is not a number | "1O5" is not a valid cylinder number. |
| Disk | A request is outside the disk | Request 215 is outside the disk range 0–199. |

All problems are listed together in one dialog, and the bad fields are outlined in red. Nothing runs until every field is valid.

## Troubleshooting

- **Double-clicking the JAR does nothing:** run `java -version` to check that Java is installed, then run `java -jar SchedulingSimulator.jar` in a terminal to see any message.
- **`javac` is not recognized:** install a JDK (not only a JRE) and add its `bin` folder to the PATH.
- **The window is too big for the screen:** it opens at up to 1280 × 880 and every screen scrolls.
- **`UnsupportedClassVersionError` on a lab PC:** the JAR was built with a newer JDK than the lab has. If you rebuild with JDK 9 or newer for a Java 8 lab, add `--release 8` to the `javac` line in the build script.
