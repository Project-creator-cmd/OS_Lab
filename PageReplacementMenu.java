import java.util.*;

public class PageReplacementMenu {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Input reference string
        System.out.print("Enter number of pages in reference string: ");
        int n = sc.nextInt();
        int[] pages = new int[n];
        System.out.println("Enter the reference string:");
        for (int i = 0; i < n; i++) {
            pages[i] = sc.nextInt();
        }

        // Input number of frames
        System.out.print("Enter number of frames: ");
        int frames = sc.nextInt();

        while (true) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. FIFO");
            System.out.println("2. LRU");
            System.out.println("3. Optimal");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1: fifo(pages, frames); break;
                case 2: lru(pages, frames); break;
                case 3: optimal(pages, frames); break;
                case 4: System.out.println("Exiting..."); sc.close(); return;
                default: System.out.println("Invalid choice! Try again.");
            }
        }
    }

    // FIFO Implementation
    static void fifo(int[] pages, int frames) {
        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> set = new HashSet<>();
        int pageFaults = 0;

        System.out.println("\nFIFO Simulation:");
        System.out.println("Step\tFrame Contents\tStatus");
        for (int page : pages) {
            String status;
            if (!set.contains(page)) {
                if (queue.size() == frames) {
                    int removed = queue.poll();
                    set.remove(removed);
                }
                queue.add(page);
                set.add(page);
                pageFaults++;
                status = "MISS";
            } else {
                status = "HIT";
            }
            System.out.println(page + "\t" + queue + "\t" + status);
        }
        System.out.println("Total Page Faults (FIFO): " + pageFaults);
    }

    // LRU Implementation
    static void lru(int[] pages, int frames) {
        Set<Integer> set = new HashSet<>();
        Map<Integer, Integer> recent = new HashMap<>();
        int pageFaults = 0;

        System.out.println("\nLRU Simulation:");
        System.out.println("Step\tFrame Contents\tStatus");
        
        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            String status;
            if (!set.contains(page)) {
                
                if (set.size() == frames) {
                    int lru = Integer.MAX_VALUE, val = -1;
                    for (int p : set) {
                        if (recent.get(p) < lru) {
                            lru = recent.get(p);
                            val = p;
                        }
                    }
                    set.remove(val);
                }
                set.add(page);
                pageFaults++;
                status = "MISS";
            } else {
                status = "HIT";
            }
            recent.put(page, i);
            System.out.println(page + "\t" + set + "\t" + status);
        }
        System.out.println("Total Page Faults (LRU): " + pageFaults);
    }

    // Optimal Implementation
    static void optimal(int[] pages, int frames) {
        Set<Integer> set = new HashSet<>();
        int pageFaults = 0;

        System.out.println("\nOptimal Simulation:");
        System.out.println("Step\tFrame Contents\tStatus");
        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            String status;
            if (!set.contains(page)) {
                if (set.size() == frames) {
                    int farthest = -1, val = -1;
                    for (int p : set) {
                        int j;
                        for (j = i + 1; j < pages.length; j++) {
                            if (pages[j] == p) break;
                        }
                        if (j == pages.length) {
                            val = p;
                            break;
                        } else if (j > farthest) {
                            farthest = j;
                            val = p;
                        }
                    }
                    set.remove(val);
                }
                set.add(page);
                pageFaults++;
                status = "MISS";
            } else {
                status = "HIT";
            }
            System.out.println(page + "\t" + set + "\t" + status);
        }
        System.out.println("Total Page Faults (Optimal): " + pageFaults);
    }
}
