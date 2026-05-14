import java.awt.*;
import java.util.*;
import javax.swing.*;

class Process {
    int id, at, bt, priority;
    int ct, wt, tat, start, finish;
    boolean done = false;
}

class GanttChart extends JPanel {
    java.util.List<Process> order;

    public GanttChart(java.util.List<Process> order) {
        this.order = order;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int x = 50, y = 100, height = 50;

        for (int i = 0; i < order.size(); i++) {
            Process p = order.get(i);

            // Idle handling
            if (i > 0) {
                Process prev = order.get(i - 1);
                if (p.start > prev.finish) {
                    int idleWidth = (p.start - prev.finish) * 40;

                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(x, y, idleWidth, height);
                    g.setColor(Color.BLACK);
                    g.drawRect(x, y, idleWidth, height);

                    g.drawString("Idle", x + idleWidth / 2 - 15, y + 25);
                    g.drawString(String.valueOf(prev.finish), x, y + 70);

                    x += idleWidth;
                }
            }

            int width = p.bt * 40;

            g.setColor(new Color(255, 180, 120));
            g.fillRect(x, y, width, height);

            g.setColor(Color.BLACK);
            g.drawRect(x, y, width, height);

            g.drawString("P" + p.id, x + width / 2 - 10, y + 25);
            g.drawString(String.valueOf(p.start), x, y + 70);

            x += width;

            g.drawString(String.valueOf(p.finish), x, y + 70);
        }
    }
}

public class Priority_NP_GUI {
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

            System.out.print("Enter Priority for P" + (i + 1) + ": ");
            p[i].priority = sc.nextInt();
        }

        int time = 0, completed = 0;
        int totalWT = 0, totalCT = 0;

        java.util.List<Process> order = new ArrayList<>();

        while (completed < n) {

            int idx = -1;
            int bestPriority = Integer.MAX_VALUE;

            for (int i = 0; i < n; i++) {
                if (!p[i].done && p[i].at <= time) {
                    if (p[i].priority < bestPriority) {
                        bestPriority = p[i].priority;
                        idx = i;
                    }
                }
            }

            if (idx != -1) {
                p[idx].start = time;

                time += p[idx].bt;

                p[idx].finish = time;
                p[idx].ct = time;
                p[idx].tat = p[idx].ct - p[idx].at;
                p[idx].wt = p[idx].start - p[idx].at;

                p[idx].done = true;
                completed++;
                order.add(p[idx]);

                totalWT += p[idx].wt;
                totalCT += p[idx].ct;

            } else {
                time++; // idle
            }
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
        JFrame frame = new JFrame("Priority Scheduling Gantt Chart");
        frame.setSize(1000, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(new GanttChart(order));
        frame.setVisible(true);
    }
}