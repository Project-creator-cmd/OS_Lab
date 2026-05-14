import java.awt.*;
import java.util.*;
import javax.swing.*;

public class MemoryAllocationGUI {

    static int n, m;

    // ---------- FIRST FIT ----------
    static int[] firstFit(int[] blocks, int[] process) {

        int[] b = Arrays.copyOf(blocks, n);
        int[] alloc = new int[m];
        Arrays.fill(alloc, -1);

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (b[j] >= process[i]) {
                    alloc[i] = j;
                    b[j] -= process[i];
                    break;
                }
            }
        }
        return alloc;
    }

    // ---------- BEST FIT ----------
    static int[] bestFit(int[] blocks, int[] process) {
        int[] b = Arrays.copyOf(blocks, n);
        int[] alloc = new int[m];
        Arrays.fill(alloc, -1);

        for (int i = 0; i < m; i++) {
            int best = -1;
            for (int j = 0; j < n; j++) {
                if (b[j] >= process[i]) {
                    if (best == -1 || b[j] < b[best]) {
                        best = j;
                    }
                }
            }
            if (best != -1) {
                alloc[i] = best;
                b[best] -= process[i];
            }
        }
        return alloc;
    }

    // ---------- WORST FIT ----------
    static int[] worstFit(int[] blocks, int[] process) {
        
        int[] b = Arrays.copyOf(blocks, n);
        int[] alloc = new int[m];
        Arrays.fill(alloc, -1);

        for (int i = 0; i < m; i++) {
            int worst = -1;
            for (int j = 0; j < n; j++) {
                if (b[j] >= process[i]) {
                    if (worst == -1 || b[j] > b[worst]) {
                        worst = j;
                    }
                }
            }
            if (worst != -1) {
                alloc[i] = worst;
                b[worst] -= process[i];
            }
        }
        return alloc;
    }

    // ---------- DISPLAY ----------
    static void display(String name, int[] alloc, int[] process) {
        System.out.println("\n" + name);
        System.out.println("Process\tSize\tBlock");

        for (int i = 0; i < m; i++) {
            if (alloc[i] != -1)
                System.out.println("P" + (i + 1) + "\t" + process[i] + "\t" + (alloc[i] + 1));
            else
                System.out.println("P" + (i + 1) + "\t" + process[i] + "\tNot Allocated");
        }
    }

    // ---------- GANTT PANEL (FIXED BLOCK VIEW) ----------
    static class GanttPanel extends JPanel {

        int[] blocks;
        int[] process;
        int[] alloc;

        GanttPanel(int[] blocks, int[] process, int[] alloc) {
            this.blocks = blocks;
            this.process = process;
            this.alloc = alloc;
            setPreferredSize(new Dimension(900, 250));
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int x = 50, y = 80;
            int width = 120;   // fixed width
            int height = 60;

            for (int i = 0; i < blocks.length; i++) {

                // Draw block
                g.drawRect(x, y, width, height);

                // Block label
                g.drawString("B" + (i + 1), x + 40, y - 10);

                int textY = y + 25;
                boolean hasProcess = false;

                // Print processes in this block
                for (int p = 0; p < process.length; p++) {
                    if (alloc[p] == i) {
                        hasProcess = true;
                        g.drawString("P" + (p + 1), x + 10, textY);
                        textY += 15;
                    }
                }

                // If block empty
                if (!hasProcess) {
                    g.drawString("Free", x + 30, y + 30);
                }

                x += width ;
            }
        }
    }

    // ---------- SHOW GUI ----------
    static void showGantt(String title, int[] blocks, int[] process, int[] alloc) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.add(new GanttPanel(blocks, process, alloc));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of memory blocks: ");
        n = sc.nextInt();

        int[] blocks = new int[n];
        System.out.println("Enter block sizes:");
        for (int i = 0; i < n; i++) {
            blocks[i] = sc.nextInt();
        }

        System.out.print("Enter number of processes: ");
        m = sc.nextInt();

        int[] process = new int[m];
        System.out.println("Enter process sizes:");
        for (int i = 0; i < m; i++) {
            process[i] = sc.nextInt();
        }

        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. First Fit");
            System.out.println("2. Best Fit");
            System.out.println("3. Worst Fit");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();

            int[] result = null;
            String title = "";

            switch (choice) {
                case 1:
                    result = firstFit(blocks, process);
                    title = "First Fit";
                    break;
                case 2:
                    result = bestFit(blocks, process);
                    title = "Best Fit";
                    break;
                case 3:
                    result = worstFit(blocks, process);
                    title = "Worst Fit";
                    break;
                case 4:
                    System.exit(0);
                default:
                    System.out.println("Invalid choice!");
                    continue;
            }

            display(title, result, process);
            showGantt(title + " Memory Allocation", blocks, process, result);
        }
    }
}