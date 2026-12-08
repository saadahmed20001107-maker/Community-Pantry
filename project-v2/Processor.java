import java.util.ArrayList;
import java.util.List;

/**
 * Processor.java  (Part B component 5: Processing)
 * Processes the PENDING requests as one batch, in FIFO or PRIORITY order.
 * The stock decision is the same in both modes. It is the only class that
 * changes stock or a request's status.
 */
public class Processor {

    public enum Mode { FIFO, PRIORITY }

    private final Storage storage;
    private final ItemManager itemManager;
    private int lastStockChecks;
    private long lastComparisons;

    public Processor(Storage storage, ItemManager itemManager) {
        this.storage = storage;
        this.itemManager = itemManager;
    }

    // Version 1 call: FIFO.
    public List<ProcessResult> processPendingRequests() {
        return processPendingRequests(Mode.FIFO);
    }

    public List<ProcessResult> processPendingRequests(Mode mode) {
        List<ProcessResult> results = new ArrayList<>();
        lastStockChecks = 0;
        lastComparisons = 0;

        // Only PENDING requests, already in arrival order (FIFO order).
        List<Request> batch = storage.getPendingRequests();

        if (mode == Mode.PRIORITY) {
            MergeSorter sorter = new MergeSorter();
            batch = sorter.sort(batch, MergeSorter.PRIORITY_THEN_ARRIVAL);
            lastComparisons = sorter.getComparisons();
        }

        for (Request request : batch) {
            Item item = itemManager.findItem(request.getItemId());
            int before = item.getStock();
            lastStockChecks++;

            // The status only changes after the decision, so a request can
            // never be left half-processed.
            if (before >= request.getQuantity()) {
                updateStock(item.getId(), request.getQuantity());
                request.setStatus(Request.Status.FULFILLED);
            } else {
                request.setStatus(Request.Status.REJECTED);
            }
            results.add(new ProcessResult(request, before, item.getStock()));
        }
        return results;
    }

    public int getLastStockChecks()    { return lastStockChecks; }
    public long getLastComparisons()   { return lastComparisons; }

    // Safety net: refuses to take more than is in stock, so stock can never go below 0.
    public void updateStock(String itemId, int quantity) {
        Item item = itemManager.findItem(itemId);
        if (quantity > item.getStock()) {
            throw new IllegalArgumentException(
                "Not enough stock of " + item.getId() + "; stock left unchanged.");
        }
        item.reduceStock(quantity);
    }
}
