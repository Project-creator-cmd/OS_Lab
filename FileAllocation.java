import java.util.*;

public class FileAllocation {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.print("Enter number of disk blocks: ");
        int n = sc.nextInt();

        int[] disk = new int[n];

        System.out.println("\nDisk Status (0 = Free, 1 = Occupied):");
        for (int i = 0; i < n; i++) {
            disk[i] = sc.nextInt();
        }

        // -------- FILE INPUT --------
        System.out.print("\nEnter number of files: ");
        int f = sc.nextInt();

        int[] files = new int[f];

        System.out.println("\nGenerated Files (size in blocks):");
        for (int i = 0; i < f; i++) {
            System.out.print("F" + (i + 1) + ": ");
            files[i] = sc.nextInt();
        }

        // -------- MENU --------
        System.out.println("\nSelect Allocation Method:");
        System.out.println("1. Sequential");
        System.out.println("2. Linked");
        System.out.println("3. Indexed");

        System.out.print("Enter choice: ");
        int choice = sc.nextInt();

        switch (choice) {
            case 1:
                System.out.println("\n--- Sequential Allocation ---");
                sequential(disk, files);
                break;
            case 2:
                System.out.println("\n--- Linked Allocation ---");
                linked(disk, files);
                break;
            case 3:
                System.out.println("\n--- Indexed Allocation ---");
                indexed(disk, files);
                break;
            default:
                System.out.println("Invalid choice");
        }

        // -------- FINAL DISK --------
        System.out.println("\nDisk Status (0 = Free, 1 = Occupied):");
        for (int i = 0; i < disk.length; i++) {
            System.out.print(disk[i] + " ");
        }
    }

    // ================= SEQUENTIAL =================
    static void sequential(int[] disk, int[] files) {

        for (int i = 0; i < files.length; i++) {

            int size = files[i];
            boolean allocated = false;

            for (int j = 0; j <= disk.length - size; j++) {

                boolean free = true;

                for (int k = j; k < j + size; k++) {
                    if (disk[k] == 1) {
                        free = false;
                        break;
                    }
                }

                if (free) {
                    System.out.println("F" + (i + 1) +
                            " allocated: Blocks " + j + " to " + (j + size - 1));

                    for (int k = j; k < j + size; k++) {
                        disk[k] = 1;
                    }

                    allocated = true;
                    break;
                }
            }

            if (!allocated) {
                System.out.println("F" + (i + 1) +
                        " allocation FAILED (no contiguous space)");
            }
        }
    }

    // ================= LINKED =================
    static void linked(int[] disk, int[] files) {

        for (int i = 0; i < files.length; i++) {

            int size = files[i];
            List<Integer> free = new ArrayList<>();

            for (int j = 0; j < disk.length; j++) {
                if (disk[j] == 0) {
                    free.add(j);
                }
            }

            if (free.size() < size) {
                System.out.println("F" + (i + 1) +
                        " allocation FAILED (not enough space)");
                continue;
            }

            System.out.print("F" + (i + 1) + " allocated: ");

            for (int j = 0; j < size; j++) {
                int block = free.get(j);
                disk[block] = 1;
                System.out.print(block);

                if (j != size - 1) System.out.print(" -> ");
            }
            System.out.println(" -> NULL");
        }
    }

    // ================= INDEXED =================
    static void indexed(int[] disk, int[] files) {

        for (int i = 0; i < files.length; i++) {

            int size = files[i];
            List<Integer> free = new ArrayList<>();

            for (int j = 0; j < disk.length; j++) {
                if (disk[j] == 0) {
                    free.add(j);
                }
            }

            // Need 1 extra block for index
            if (free.size() < size + 1) {
                System.out.println("F" + (i + 1) +
                        " allocation FAILED (not enough space)");
                continue;
            }

            int indexBlock = free.get(0);
            disk[indexBlock] = 1;

            System.out.print("F" + (i + 1) +
                    " allocated: Index " + indexBlock + " -> ");

            for (int j = 1; j <= size; j++) {
                int block = free.get(j);
                disk[block] = 1;
                System.out.print(block + " ");
            }

            System.out.println();
        }
    }
}