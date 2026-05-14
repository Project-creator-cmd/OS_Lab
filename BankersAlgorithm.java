import java.util.*;

public class BankersAlgorithm {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of processes: ");
        int n = sc.nextInt();

        System.out.print("Enter number of resource types: ");
        int m = sc.nextInt();

        int[][] allocation = new int[n][m];
        int[][] max = new int[n][m];
        int[][] need = new int[n][m];

        int[] total = new int[m];
        int[] available = new int[m];

        // Allocation matrix input
        System.out.println("\nEnter Allocation Matrix:");
        for (int i = 0; i < n; i++) {
            System.out.println("Process P" + i + ":");
            for (int j = 0; j < m; j++) {
                allocation[i][j] = sc.nextInt();
            }
        }

        // Max matrix input
        System.out.println("\nEnter Max Matrix:");
        for (int i = 0; i < n; i++) {
            System.out.println("Process P" + i + ":");
            for (int j = 0; j < m; j++) {
                max[i][j] = sc.nextInt();
            }
        }

        // Total resources input
        System.out.println("\nEnter Total Instances of each Resource:");
        for (int j = 0; j < m; j++) {
            System.out.print("Resource R" + j + ": ");
            total[j] = sc.nextInt();
        }

        // Calculate Available = Total - Allocated
        
        for (int j = 0; j < m; j++) {
            int sum = 0;
            for (int i = 0; i < n; i++) {
                sum += allocation[i][j];
            }
            available[j] = total[j] - sum;
        }

        // Display Available
        System.out.println("\nAvailable Resources:");
        for (int j = 0; j < m; j++) {
            System.out.print(available[j] + " ");
        }
        System.out.println();

        // Calculate Need = Max - Allocation
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                need[i][j] = max[i][j] - allocation[i][j];
            }
        }

        // Display Need matrix
        System.out.println("\nNeed Matrix:");
        for (int i = 0; i < n; i++) {
            System.out.print("P" + i + ": ");
            for (int j = 0; j < m; j++) {
                System.out.print(need[i][j] + " ");
            }
            System.out.println();
        }

        // Safety Algorithm
        boolean[] finish = new boolean[n];
        int[] safeSequence = new int[n];
        int[] work = Arrays.copyOf(available, m);

        int count = 0;

        while (count < n) {
            boolean found = false;

            for (int i = 0; i < n; i++) {
                if (!finish[i]) {

                    int j;
                    for (j = 0; j < m; j++) {
                        if (need[i][j] > work[j]) {
                            break;
                        }
                    }

                    if (j == m) {
                        // Process can execute
                        for (int k = 0; k < m; k++) {
                            work[k] += allocation[i][k];
                        }

                        safeSequence[count++] = i;
                        finish[i] = true;
                        found = true;
                    }
                }
            }

            if (!found) {
                System.out.println("\nSystem is NOT in a safe state (Deadlock possible).");
                return;
            }
        }

        // Safe state
        System.out.println("\nSystem is in a SAFE state.");
        System.out.print("Safe Sequence: ");
        for (int i = 0; i < n; i++) {
            System.out.print("P" + safeSequence[i]);
            if (i != n - 1) System.out.print(" -> ");
        }
        System.out.println();
    }
}