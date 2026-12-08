import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Storage.java  (Part B component 4: Storage)
 * Holds the collections chosen in Part B and nothing else:
 *   HashMap   - items by ID (fast lookup)
 *   ArrayList - every request ever registered (history, kept in arrival order)
 * Version 2: there is no separate pending queue any more. The pending
 * requests are the history entries whose status is PENDING, so the history
 * is the only copy of the request data and save/load only has to handle one list.
 * Everything stays in memory unless a snapshot is saved.
 */
public class Storage {
    private final Map<String, Item> items = new HashMap<>();
    private final List<Request> history = new ArrayList<>();
    private int nextArrivalNumber = 1;

    public Map<String, Item> getItems()  { return items; }
    public List<Request> getHistory()    { return history; }

    // A new list holding the PENDING requests in arrival order.
    public List<Request> getPendingRequests() {
        List<Request> pending = new ArrayList<>();
        for (Request r : history) {
            if (r.getStatus() == Request.Status.PENDING) {
                pending.add(r);
            }
        }
        return pending;
    }

    // Hands out 1, 2, 3 ... in registration order
    public int takeNextArrivalNumber() {
        return nextArrivalNumber++;
    }

    public int getNextArrivalNumber() {
        return nextArrivalNumber;
    }

    public void setNextArrivalNumber(int next) {
        nextArrivalNumber = next;
    }

    // Used by the snapshot loader, only after the whole file has been checked.
    // The other classes keep pointing at this same Storage object.
    public void replaceWith(Storage other) {
        items.clear();
        items.putAll(other.items);
        history.clear();
        history.addAll(other.history);
        nextArrivalNumber = other.nextArrivalNumber;
    }
}
