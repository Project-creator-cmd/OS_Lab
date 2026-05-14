import java.awt.*;
import java.util.*;
import javax.swing.*;

public class FrameAllocationGUI {
    static int totalFrames;
    static int numProcesses;
    static int[] processSizes;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Input
        System.out.print("Enter total available frames: ");
        totalFrames = sc.nextInt();

        System.out.print("Enter number of processes: ");    
        numProcesses = sc.nextInt();

        processSizes = new int[numProcesses];
        System.out.println("Enter sizes of processes:");
        for (int i = 0; i < numProcesses; i++) {
            System.out.print("P" + (i+1) + ": ");
            processSizes[i] = sc.nextInt();
        }

        while (true) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Minimum Allocation");
            System.out.println("2. Equal Allocation");
            System.out.println("3. Proportional Allocation");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            int[] allocation = new int[numProcesses];

            switch (choice) {
                case 1: // Minimum Allocation (assume min=3 frames per process)
                    int min = 3;
                    for (int i = 0; i < numProcesses; i++) allocation[i] = min;
                    break;

                case 2: // Equal Allocation
                    int equal = totalFrames / numProcesses;
                    for (int i = 0; i < numProcesses; i++) allocation[i] = equal;
                    break;

                case 3: // Proportional Allocation
                    int sumSizes = Arrays.stream(processSizes).sum();
                    for (int i = 0; i < numProcesses; i++) {
                        allocation[i] = (processSizes[i] * totalFrames) / sumSizes;
                    }
                    break;

                case 4:
                    System.out.println("Exiting...");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
                    continue;
            }

            // Print results on console
            System.out.println("\nAllocation Results:");
            System.out.println("Process\tSize\tFrames Allocated");
            for (int i = 0; i < numProcesses; i++) {
                System.out.println("P" + (i+1) + "\t" + processSizes[i] + "\t" + allocation[i]);
            }

            // Show GUI Gantt Chart
            showGanttChart(allocation);
        }
    }

    // GUI Gantt Chart
    static void showGanttChart(int[] allocation) {
        JFrame frame = new JFrame("Frame Allocation Gantt Chart");
        frame.setSize(800, 300);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int x = 50, y = 100, height = 40;
                for (int i = 0; i < numProcesses; i++) {
                    int width = allocation[i] * 20; // scale factor
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(x, y, width, height);
                    g.setColor(Color.BLACK);
                    g.drawRect(x, y, width, height);
                    g.drawString("P" + (i+1) + " - " + allocation[i] + " frames",
                                 x + 5, y + 25);
                    x += width; // move immediately to the right, no gap
                }

                
            }
        };

        frame.add(panel);
        frame.setVisible(true);
    }
}
