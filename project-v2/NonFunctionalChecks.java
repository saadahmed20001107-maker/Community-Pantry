import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * NonFunctionalChecks.java  (separate main class, used only for testing)
 * Two measurable checks on the largest possible history (Q000 to Q999 = 1000 requests):
 *   1. Sorting 1000 requests: comparisons stay within n * ceil(log2 n) and the time is under 100 ms.
 *   2. Saving and loading 1000 requests: the data comes back identical and takes under 1 second.
 * Uses a fixed random seed so the same data is built every run.
 */
public class NonFunctionalChecks {

    public static void main(String[] args) {
        final int n = 1000;
        Storage storage = new Storage();
        ItemManager items = new ItemManager(storage);
        RequestManager requests = new RequestManager(storage, items);
        items.registerItem("R001", "Rice packs", 1000);

        Random random = new Random(1244);
        for (int i = 0; i < n; i++) {
            String id = String.format("Q%03d", i);
            requests.registerRequest(id, "R001", 1 + random.nextInt(5), 1 + random.nextInt(3));
        }

        // ---- Check 1: merge sort ----
        List<Request> pending = storage.getPendingRequests();
        MergeSorter sorter = new MergeSorter();
        long start = System.nanoTime();
        List<Request> sorted = sorter.sort(pending, MergeSorter.PRIORITY_THEN_ARRIVAL);
        double ms = (System.nanoTime() - start) / 1_000_000.0;
        long limit = (long) n * (long) Math.ceil(Math.log(n) / Math.log(2));
        boolean inOrder = true;
        for (int i = 1; i < sorted.size(); i++) {
            if (MergeSorter.PRIORITY_THEN_ARRIVAL.compare(sorted.get(i - 1), sorted.get(i)) > 0) {
                inOrder = false;
            }
        }
        boolean check1 = inOrder && sorted.size() == n && sorter.getComparisons() <= limit && ms < 100;
        System.out.println("Check 1: merge sort of " + n + " requests");
        System.out.println("  in correct order: " + inOrder);
        System.out.println("  comparisons: " + sorter.getComparisons() + " (limit n*ceil(log2 n) = " + limit + ")");
        System.out.printf("  time: %.2f ms (limit 100 ms)%n", ms);
        System.out.println("  " + (check1 ? "PASS" : "FAIL"));

        // Process half in PRIORITY mode so the snapshot holds a mix of statuses.
        Processor processor = new Processor(storage, items);
        processor.processPendingRequests(Processor.Mode.PRIORITY);

        // ---- Check 2: save and load ----
        String path = "nfc_snapshot.tsv";
        long start2 = System.nanoTime();
        SnapshotManager.save(storage, path);
        Storage copy = new Storage();
        SnapshotManager.load(path, copy);
        double ms2 = (System.nanoTime() - start2) / 1_000_000.0;
        boolean same = copy.getHistory().size() == storage.getHistory().size()
                && copy.getItems().get("R001").getStock() == storage.getItems().get("R001").getStock()
                && copy.getNextArrivalNumber() == storage.getNextArrivalNumber();
        for (int i = 0; i < storage.getHistory().size() && same; i++) {
            Request a = storage.getHistory().get(i);
            Request b = copy.getHistory().get(i);
            same = a.getId().equals(b.getId()) && a.getItemId().equals(b.getItemId())
                    && a.getQuantity() == b.getQuantity() && a.getArrivalNumber() == b.getArrivalNumber()
                    && a.getPriority() == b.getPriority() && a.getStatus() == b.getStatus();
        }
        boolean check2 = same && ms2 < 1000;
        System.out.println("Check 2: save and load of " + n + " requests");
        System.out.println("  data identical after load: " + same);
        System.out.println("  file size: " + new File(path).length() + " bytes");
        System.out.printf("  time to save and load: %.2f ms (limit 1000 ms)%n", ms2);
        System.out.println("  " + (check2 ? "PASS" : "FAIL"));
    }
}
