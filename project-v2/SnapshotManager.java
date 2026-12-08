import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * SnapshotManager.java  (new in Version 2: persistence component)
 * Saves and loads the pantry as a tab-separated text file.
 *
 * File format (one record per line, fields separated by a TAB):
 *   PANTRY_SNAPSHOT  2
 *   ITEM     itemId      name        stock
 *   REQUEST  requestId   itemId      quantity   arrival   priority   status
 *
 * Loading is all-or-nothing. The whole file is read and checked into a
 * brand-new Storage first. Only if every line is valid is the current data
 * replaced, so a bad file changes nothing.
 */
public class SnapshotManager {

    private static final String HEADER = "PANTRY_SNAPSHOT";
    private static final String VERSION = "2";

    public static void save(Storage storage, String path) {
        List<Item> items = new ArrayList<>(storage.getItems().values());
        items.sort((a, b) -> a.getId().compareTo(b.getId()));

        try (BufferedWriter out = Files.newBufferedWriter(Paths.get(path), StandardCharsets.UTF_8)) {
            out.write(HEADER + "\t" + VERSION);
            out.newLine();
            for (Item i : items) {
                out.write("ITEM\t" + i.getId() + "\t" + i.getName() + "\t" + i.getStock());
                out.newLine();
            }
            // History is already in arrival order.
            for (Request r : storage.getHistory()) {
                out.write("REQUEST\t" + r.getId() + "\t" + r.getItemId() + "\t" + r.getQuantity()
                        + "\t" + r.getArrivalNumber() + "\t" + r.getPriority() + "\t" + r.getStatus());
                out.newLine();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not save the snapshot: " + e.getMessage());
        }
    }

    // Reads and checks the whole file first, then replaces the current data.
    public static void load(String path, Storage target) {
        Storage loaded = readAndCheck(path);   // throws before anything is replaced
        target.replaceWith(loaded);
    }

    private static Storage readAndCheck(String path) {
        Storage fresh = new Storage();
        Set<String> requestIds = new HashSet<>();
        Set<Integer> arrivalNumbers = new HashSet<>();
        List<Request> loadedRequests = new ArrayList<>();

        try (BufferedReader in = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
            String line = in.readLine();
            if (line == null || !line.equals(HEADER + "\t" + VERSION)) {
                throw new IllegalArgumentException(
                    "Line 1: this is not a pantry snapshot (expected the header "
                    + HEADER + " and version " + VERSION + ").");
            }
            int lineNumber = 1;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] f = line.split("\t", -1);
                    if (f[0].equals("ITEM")) {
                        readItem(f, fresh);
                    } else if (f[0].equals("REQUEST")) {
                        loadedRequests.add(readRequest(f, requestIds, arrivalNumbers));
                    } else {
                        throw new IllegalArgumentException("Unknown record type '" + f[0] + "'.");
                    }
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not read the file: " + e.getMessage());
        }

        // Every request must point at an item that is in the file.
        for (Request r : loadedRequests) {
            if (!fresh.getItems().containsKey(r.getItemId())) {
                throw new IllegalArgumentException(
                    "Request " + r.getId() + " refers to unknown item " + r.getItemId() + ".");
            }
        }

        // Put the history in arrival order, using my own merge sort.
        MergeSorter sorter = new MergeSorter();
        List<Request> ordered = sorter.sort(loadedRequests, MergeSorter.ARRIVAL);
        fresh.getHistory().addAll(ordered);

        // The next arrival number is one more than the largest stored one.
        int largest = 0;
        for (Request r : ordered) {
            largest = Math.max(largest, r.getArrivalNumber());
        }
        fresh.setNextArrivalNumber(largest + 1);
        return fresh;
    }

    private static void readItem(String[] f, Storage fresh) {
        if (f.length != 4) {
            throw new IllegalArgumentException("An ITEM line needs 4 fields but has " + f.length + ".");
        }
        String id = Validator.checkItemId(f[1]);
        if (!id.equals(f[1])) {
            throw new IllegalArgumentException("Item ID '" + f[1] + "' must be uppercase with no spaces.");
        }
        String name = Validator.checkName(f[2]);
        int stock = Validator.checkStock(Validator.parseWholeNumber(f[3], "Stock"));
        if (fresh.getItems().containsKey(id)) {
            throw new IllegalArgumentException("Duplicate item ID " + id + ".");
        }
        fresh.getItems().put(id, new Item(id, name, stock));
    }

    private static Request readRequest(String[] f, Set<String> requestIds, Set<Integer> arrivalNumbers) {
        if (f.length != 7) {
            throw new IllegalArgumentException("A REQUEST line needs 7 fields but has " + f.length + ".");
        }
        String id = Validator.checkRequestId(f[1]);
        if (!id.equals(f[1])) {
            throw new IllegalArgumentException("Request ID '" + f[1] + "' must be uppercase with no spaces.");
        }
        String itemId = Validator.checkItemId(f[2]);
        int quantity = Validator.checkQuantity(Validator.parseWholeNumber(f[3], "Quantity"));
        int arrival = Validator.parseWholeNumber(f[4], "Arrival number");
        if (arrival < 1) {
            throw new IllegalArgumentException("Arrival number must be a positive whole number.");
        }
        int priority = Validator.checkPriority(Validator.parseWholeNumber(f[5], "Priority"));
        Request.Status status;
        try {
            status = Request.Status.valueOf(f[6]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Status '" + f[6] + "' must be PENDING, FULFILLED or REJECTED.");
        }
        if (!requestIds.add(id)) {
            throw new IllegalArgumentException("Duplicate request ID " + id + ".");
        }
        if (!arrivalNumbers.add(arrival)) {
            throw new IllegalArgumentException("Duplicate arrival number " + arrival + ".");
        }
        return new Request(id, itemId, quantity, arrival, priority, status);
    }
}
