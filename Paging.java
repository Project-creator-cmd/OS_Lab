import java.util.*;

public class Paging {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.print("Enter page (frame) size: ");
        int pageSize = sc.nextInt();

        System.out.print("Enter process size: ");
        int processSize = sc.nextInt();

        System.out.print("Enter main memory size: ");
        int memorySize = sc.nextInt();

        // ===== CALCULATIONS =====
        int pages = (int) Math.ceil((double) processSize / pageSize);
        int frames = memorySize / pageSize;

        System.out.println("\nNumber of pages: " + pages);
        System.out.println("Number of frames: " + frames);

        if (pages > frames) {
            System.out.println("Not enough memory!");
            return;
        }

        // ===== PAGE TABLE =====
        int[] pageTable = new int[pages];
        Random rand = new Random();

        ArrayList<Integer> usedFrames = new ArrayList<>();

        System.out.println("\nPage Table (Random Allocation):");

        for (int i = 0; i < pages; i++) {

            int frame;
            do {
                frame = rand.nextInt(frames);
            } while (usedFrames.contains(frame));

            usedFrames.add(frame);
            pageTable[i] = frame;

            System.out.println("Page " + i + " -> Frame " + frame);
        }

        // ===== ADDRESS TRANSLATION =====
        System.out.println("\nByte -> (Page, Offset) -> Frame -> Physical Address:\n");

        for (int byteAddr = 0; byteAddr < processSize; byteAddr++) {

            int page = byteAddr / pageSize;
            int offset = byteAddr % pageSize;

            int frame = pageTable[page];

            int physicalAddress = frame * pageSize + offset;

            // Binary formatting
            String byteBin = String.format("%4s", Integer.toBinaryString(byteAddr)).replace(' ', '0');
            String pageBin = String.format("%2s", Integer.toBinaryString(page)).replace(' ', '0');
            String offsetBin = String.format("%2s", Integer.toBinaryString(offset)).replace(' ', '0');
            String frameBin = String.format("%5s", Integer.toBinaryString(frame)).replace(' ', '0');
            String physBin = String.format("%7s", Integer.toBinaryString(physicalAddress)).replace(' ', '0');

            System.out.println(
                "Byte " + byteAddr + " (" + byteBin + ") -> " +
                "(Page " + page + " (" + pageBin + "), Offset " + offset + " (" + offsetBin + ")) -> " +
                "Frame " + frame + " (" + frameBin + ") -> " +
                "Physical Address " + physicalAddress + " (" + physBin + ")"
            );
        }
    }
}