import java.awt.*;
import java.util.*;
import javax.swing.*;

public class DiskSchedulingAdvanced {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.print("Enter disk size (max range): ");
        int diskSize = sc.nextInt();

        System.out.print("Enter number of requests: ");
        int n = sc.nextInt();

        int[] req = new int[n];

        System.out.println("Enter request queue:");
        for (int i = 0; i < n; i++) {
            req[i] = sc.nextInt();
        }

        System.out.print("Enter initial head position: ");
        int head = sc.nextInt();

        System.out.println("\nChoose Algorithm:");
        System.out.println("1. C-SCAN");
        System.out.println("2. LOOK");
        System.out.println("3. C-LOOK");

        int choice = sc.nextInt();

        ArrayList<Integer> seq = new ArrayList<>();
        int movement = 0;

        switch (choice) {
            case 1:
                System.out.print("Enter direction (0=left, 1=right): ");
                int dir1 = sc.nextInt();
                movement = cscan(req, head, diskSize, dir1, seq);
                break;

            case 2:
                System.out.print("Enter direction (0=left, 1=right): ");
                int dir2 = sc.nextInt();
                movement = look(req, head, dir2, seq);
                break;

            case 3:
                System.out.print("Enter direction (0=left, 1=right): ");
                int dir3 = sc.nextInt();
                movement = clook(req, head, dir3, seq);
                break;

            default:
                System.out.println("Invalid choice");
                return;
        }

        System.out.println("\nSeek Sequence:");
        for (int x : seq) {
            System.out.print(x + " ");
        }

        System.out.println("\nTotal Head Movement: " + movement);

        new Graph(seq);
    }

    // ================= C-SCAN =================
    static int cscan(int[] req, int head, int diskSize, int dir, ArrayList<Integer> seq) {

        int movement = 0;

        ArrayList<Integer> left = new ArrayList<>();
        ArrayList<Integer> right = new ArrayList<>();

        for (int r : req) {
            if (r < head) left.add(r);
            else right.add(r);
        }

        Collections.sort(left);
        Collections.sort(right);

        seq.add(head);

        if (dir == 1) {
            // RIGHT
            for (int r : right) {
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

            // go to end
            movement += Math.abs(head - (diskSize - 1));
            head = diskSize - 1;
            seq.add(head);

            // jump to start
            movement += Math.abs(head - 0);
            head = 0;
            seq.add(head);

            for (int r : left) {
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

        } else {
            // LEFT
            for (int i = left.size() - 1; i >= 0; i--) {
                int r = left.get(i);
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

            movement += Math.abs(head - 0);
            head = 0;
            seq.add(head);

            movement += Math.abs(head - (diskSize - 1));
            head = diskSize - 1;
            seq.add(head);

            for (int i = right.size() - 1; i >= 0; i--) {
                int r = right.get(i);
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }
        }

        return movement;
    }

    // ================= LOOK =================
    static int look(int[] req, int head, int dir, ArrayList<Integer> seq) {

        int movement = 0;

        ArrayList<Integer> left = new ArrayList<>();
        ArrayList<Integer> right = new ArrayList<>();

        for (int r : req) {
            if (r < head) left.add(r);
            else right.add(r);
        }

        Collections.sort(left);
        Collections.sort(right);

        seq.add(head);

        if (dir == 1) {
            // RIGHT
            for (int r : right) {
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

            for (int i = left.size() - 1; i >= 0; i--) {
                int r = left.get(i);
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

        } else {
            // LEFT
            for (int i = left.size() - 1; i >= 0; i--) {
                int r = left.get(i);
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

            for (int r : right) {
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }
        }

        return movement;
    }

    // ================= C-LOOK =================
    static int clook(int[] req, int head, int dir, ArrayList<Integer> seq) {

        int movement = 0;

        ArrayList<Integer> left = new ArrayList<>();
        ArrayList<Integer> right = new ArrayList<>();

        for (int r : req) {
            if (r < head) left.add(r);
            else right.add(r);
        }

        Collections.sort(left);
        Collections.sort(right);

        seq.add(head);

        if (dir == 1) {
            // RIGHT
            for (int r : right) {
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

            // jump to smallest
            if (!left.isEmpty()) {
                movement += Math.abs(head - left.get(0));
                head = left.get(0);
                seq.add(head);
            }

            for (int r : left) {
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

        } else {
            // LEFT
            for (int i = left.size() - 1; i >= 0; i--) {
                int r = left.get(i);
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }

            if (!right.isEmpty()) {
                movement += Math.abs(head - right.get(right.size() - 1));
                head = right.get(right.size() - 1);
                seq.add(head);
            }

            for (int i = right.size() - 1; i >= 0; i--) {
                int r = right.get(i);
                movement += Math.abs(head - r);
                head = r;
                seq.add(r);
            }
        }

        return movement;
    }
}

// ===== SAME GRAPH CLASS (reuse your previous one) =====
class Graph extends JFrame {

    ArrayList<Integer> seq;

    Graph(ArrayList<Integer> seq) {
        this.seq = seq;
        setTitle("Disk Scheduling Graph");
        setSize(900, 500);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

     public void paint(Graphics g) {
    super.paint(g);

    int L = 80, B = 400, W = 700, H = 300;
    int n = seq.size(), max = 200;
//max= Collections.max(seq);
    // Axes
    g.drawLine(L, B, L + W, B);
    g.drawLine(L, B, L, B - H);

 g.drawString("Service Order", L + W / 2 - 40, B + 40);
    g.drawString("Track No", L - 60, B - H - 10);

for (int i = 0; i <= 10; i++) {
    int val = i * max / 10;
    int y = B - i * H / 10;
    g.drawString(val + "", L - 40, y);
}

    int px = L, py = B - seq.get(0) * H / max;
    g.fillOval(px - 4, py - 4, 8, 8);
    g.drawString(seq.get(0) + "", px - 10, py - 10);

    for (int i = 1; i < n; i++) {
        int x = L + i * W / (n - 1);   // proper spacing
        int y = B - seq.get(i) * H / max;

        g.drawLine(px, py, x, y);
        g.fillOval(x - 4, y - 4, 8, 8);
        g.drawString(seq.get(i) + "", x - 10, y - 10);

        px = x;
        py = y;
    }
}
}