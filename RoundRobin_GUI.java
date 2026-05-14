import java.awt.*;
import java.util.*;
import javax.swing.*;

class Process {
    int id, at, bt, rt, ct, wt, tat;

    Process(int id, int at, int bt) {
        this.id = id;
        this.at = at;
        this.bt = bt;
        this.rt = bt;
    }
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

        int totalTime = blocks.get(blocks.size() - 1).end;
        int panelWidth = getWidth() - 100;
        double scale = (double) panelWidth / totalTime;

        for (GanttBlock b : blocks) {
            int width = (int)((b.end - b.start) * scale);

            if (b.pid == -1) {
                g.setColor(Color.LIGHT_GRAY);
                g.fillRect(x, y, width, height);
                g.setColor(Color.BLACK);
                g.drawString("Idle", x + width / 2 - 15, y + 25);
            } else {
                g.setColor(new Color(100, 255, 150));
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

public class RoundRobin_GUI {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of processes: ");
        int n = sc.nextInt();

        Process[] p = new Process[n];

        for (int i = 0; i < n; i++) {
            System.out.print("Enter AT for P" + (i + 1) + ": ");
            int at = sc.nextInt();

            System.out.print("Enter BT for P" + (i + 1) + ": ");
            int bt = sc.nextInt();

            p[i] = new Process(i + 1, at, bt);
        }

        System.out.print("Enter Time Quantum: ");
        int tq = sc.nextInt();

        Arrays.sort(p, Comparator.comparingInt(a -> a.at));

        Queue<Process> q = new LinkedList<>();
        java.util.List<GanttBlock> blocks = new ArrayList<>();

        int time = 0;
        int completed = 0;
        int i = 0;

        while (completed < n) {
            if (q.isEmpty()) {
                if (i < n && time < p[i].at) {
                    blocks.add(new GanttBlock(-1, time, p[i].at));
                    time = p[i].at;
                }
                q.add(p[i]);
                i++;
                continue;
            }

            Process cur = q.poll();

            int start = time;
            int exec = Math.min(tq, cur.rt);

            time += exec;
            cur.rt -= exec;

            // Always add a new block (no merging)
            blocks.add(new GanttBlock(cur.id, start, time));

            // Add newly arrived processes
            while (i < n && p[i].at <= time) {
                q.add(p[i]);
                i++;
            }

            if (cur.rt > 0) {
                q.add(cur);
            } else {
                cur.ct = time;
                completed++;
            }
        }

        int totalWT = 0, totalTAT = 0;

        System.out.println("\nPID AT BT CT WT TAT");

        for (Process pr : p) {
            pr.tat = pr.ct - pr.at;
            pr.wt = pr.tat - pr.bt;

            totalWT += pr.wt;
            totalTAT += pr.tat;

            System.out.println("P" + pr.id + "  " + pr.at + "  " + pr.bt +
                    "  " + pr.ct + "  " + pr.wt + "  " + pr.tat);
        }

        System.out.println("\nAverage WT = " + (totalWT / (float) n));
        System.out.println("Average TAT = " + (totalTAT / (float) n));

        JFrame frame = new JFrame("Round Robin Gantt Chart");
        frame.setSize(1000, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(new GanttChart(blocks));
        frame.setVisible(true);
    }
}
