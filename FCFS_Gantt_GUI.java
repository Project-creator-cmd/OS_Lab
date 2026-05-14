import java.awt.*;
import java.util.*;
import javax.swing.*;

class ProcessInfo {
    int id, at, bt, ct, wt, tat, start, finish;
}

class GanttChart extends JPanel {
    ProcessInfo[] p;

    public GanttChart(ProcessInfo[] p) {
        this.p = p;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int x = 50, y = 100, height = 50;

        for (int i = 0; i < p.length; i++) {

            if (i > 0 && p[i].start > p[i - 1].finish) {
                int idleWidth = (p[i].start - p[i - 1].finish) * 40;

                g.setColor(Color.LIGHT_GRAY);
                g.fillRect(x, y, idleWidth, height);

                g.setColor(Color.BLACK);
                g.drawRect(x, y, idleWidth, height);
                
                g.drawString("Idle", x + idleWidth / 2 - 15, y + 25);
                g.drawString(String.valueOf(p[i - 1].finish), x, y + 70);

                x += idleWidth;
            }

            int width = p[i].bt * 40;

            // 🔵 Process Block
            g.setColor(new Color(100, 200, 255));
            g.fillRect(x, y, width, height);

            g.setColor(Color.BLACK);
            g.drawRect(x, y, width, height);

            g.drawString("P" + p[i].id, x + width / 2 - 10, y + 25);
            g.drawString(String.valueOf(p[i].start), x, y + 70);

            x += width;

            g.drawString(String.valueOf(p[i].finish), x, y + 70);
        }
    }
}

public class FCFS_Gantt_GUI {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of processes: ");
        int n = sc.nextInt();

        ProcessInfo[] p = new ProcessInfo[n];

        for (int i = 0; i < n; i++) {
            p[i] = new ProcessInfo();
            p[i].id = i + 1;

            System.out.print("Enter AT for P" + (i + 1) + ": ");
            p[i].at = sc.nextInt();

            System.out.print("Enter BT for P" + (i + 1) + ": ");
            p[i].bt = sc.nextInt();
        }

        // 🔹 Sort by Arrival Time (IMPORTANT)
        Arrays.sort(p, Comparator.comparingInt(a -> a.at));

        int time = 0;
        int totalWT = 0, totalCT = 0;

        for (int i = 0; i < n; i++) {

            if (time < p[i].at)
                time = p[i].at; // idle

            p[i].start = time;

            time += p[i].bt;

            p[i].finish = time;
            p[i].ct = time;
            p[i].tat = p[i].ct - p[i].at;
            p[i].wt = p[i].start - p[i].at;

            totalWT += p[i].wt;
            totalCT += p[i].ct;
        }

        // 🔹 Console Output
        System.out.println("\nPID  AT  BT  CT  WT  TAT");

        for (ProcessInfo pr : p) {
            System.out.println("P" + pr.id + "  " + pr.at + "  " + pr.bt +
                               "  " + pr.ct + "    " + pr.wt + "    " + pr.tat);
        }

        System.out.println("\nTotal CT = " + totalCT);
        System.out.println("Total WT = " + totalWT);
        System.out.println("Average WT = " + (totalWT / (float)n));


        // 🔹 GUI Window
        JFrame frame = new JFrame("FCFS Gantt Chart");
        frame.setSize(1000, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(new GanttChart(p));
        frame.setVisible(true);
    }
}