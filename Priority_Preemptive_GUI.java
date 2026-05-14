import java.awt.*;
import java.util.*;
import javax.swing.*;

class Process {
    int id, at, bt, rt, priority;
    int ct, wt, tat;
}

class GanttBlock {
    int pid, start, end;

    GanttBlock(int pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }
}

class GanttChart extends JPanel {
    java.util.List<GanttBlock> blocks;

    public GanttChart(java.util.List<GanttBlock> blocks) {
        this.blocks = blocks;
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int x = 50, y = 100, height = 50;

        for (GanttBlock b : blocks) {
            int width = (b.end - b.start) * 30;

            if (b.pid == -1) {
                g.setColor(Color.LIGHT_GRAY);
                g.fillRect(x, y, width, height);
                g.setColor(Color.BLACK);
                g.drawString("Idle", x + width / 2 - 15, y + 25);
            } else {
                g.setColor(new Color(200, 150, 255));
                g.fillRect(x, y, width, height);
                g.setColor(Color.BLACK);
                g.drawString("P" + b.pid, x + width / 2 - 10, y + 25);
            }

            g.setColor(Color.BLACK);
            g.drawRect(x, y, width, height);
            g.drawString(String.valueOf(b.start), x, y + 70);

            x += width;
            g.drawString(String.valueOf(b.end), x, y + 70);
        }
    }
}

public class Priority_Preemptive_GUI {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of processes: ");
        int n = sc.nextInt();

        Process[] p = new Process[n];

        for (int i = 0; i < n; i++) {
            p[i] = new Process();
            p[i].id = i + 1;

            System.out.print("Enter AT for P" + (i + 1) + ": ");
            p[i].at = sc.nextInt();

            System.out.print("Enter BT for P" + (i + 1) + ": ");
            p[i].bt = sc.nextInt();
            p[i].rt = p[i].bt;

            System.out.print("Enter Priority for P" + (i + 1) + ": ");
            p[i].priority = sc.nextInt();
        }

        int time = 0, completed = 0;
        java.util.List<GanttBlock> blocks = new ArrayList<>();

        int prevPid = -2, blockStart = 0;

        while (completed < n) {

            int idx = -1;
            int bestPriority = Integer.MAX_VALUE;

            for (int i = 0; i < n; i++) {
                if (p[i].at <= time && p[i].rt > 0) {
                    if (p[i].priority < bestPriority) {
                        bestPriority = p[i].priority;
                        idx = i;
                    }
                }
            }

            int currentPid = (idx == -1) ? -1 : p[idx].id;

            // Create new block if process changes
            if (currentPid != prevPid) {
                if (prevPid != -2) {
                    blocks.add(new GanttBlock(prevPid, blockStart, time));
                }
                blockStart = time;
                prevPid = currentPid;
            }

            if (idx != -1) {
                p[idx].rt--;

                if (p[idx].rt == 0) {
                    p[idx].ct = time + 1;
                    completed++;
                }
            }

            time++;
        }

        blocks.add(new GanttBlock(prevPid, blockStart, time));

        int totalWT = 0, totalCT = 0;

        for (Process pr : p) {
            pr.tat = pr.ct - pr.at;
            pr.wt = pr.tat - pr.bt;

            totalWT += pr.wt;
            totalCT += pr.ct;
        }

        // 🔹 Console Output
        System.out.println("\nPID AT BT PRI CT WT TAT");

        for (Process pr : p) {
            System.out.println("P" + pr.id + "  " + pr.at + "  " + pr.bt +
                               "  " + pr.priority + "  " + pr.ct +
                               "  " + pr.wt + "  " + pr.tat);
        }

        System.out.println("\nTotal CT = " + totalCT);
        System.out.println("Total WT = " + totalWT);
        System.out.println("Average WT = " + (totalWT / (float)n));

        // 🔹 GUI
        JFrame frame = new JFrame("Priority Preemptive Gantt Chart");
        frame.setSize(1100, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(new GanttChart(blocks));
        frame.setVisible(true);
    }
}