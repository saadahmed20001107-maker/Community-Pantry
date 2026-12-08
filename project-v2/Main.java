import java.util.List;
import java.util.Scanner;

/**
 * Main.java
 * Console menu for the Community Pantry Management System (Version 2).
 * It only reads input and prints; the real work is done by the components.
 * Options 1 to 8 keep their Version 1 numbers so the earlier test steps still work.
 */
public class Main {

    private static final Storage storage = new Storage();
    private static final ItemManager itemManager = new ItemManager(storage);
    private static final RequestManager requestManager = new RequestManager(storage, itemManager);
    private static final Processor processor = new Processor(storage, itemManager);
    private static final Reporter reporter = new Reporter(storage);

    private static final String DEFAULT_SNAPSHOT_FILE = "pantry_snapshot.tsv";

    private static Scanner in;

    public static void main(String[] args) {
        in = new Scanner(System.in);
        System.out.println("=== Community Pantry Management System (Version 2) ===");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = ask("Choose an option: ");
            if (choice == null) {          // input ended (e.g. piped file)
                break;
            }
            try {
                switch (choice.trim()) {
                    case "1":  registerItem();       break;
                    case "2":  findItem();           break;
                    case "3":  registerRequest();    break;
                    case "4":  processRequests();    break;
                    case "5":  reporter.displayHistory(); break;
                    case "6":  lowStock();           break;
                    case "7":  running = false;      break;
                    case "8":  loadAssignmentData(); break;
                    case "9":  loadProjectData();    break;
                    case "10": reporter.displaySummary(); break;
                    case "11": saveSnapshot();       break;
                    case "12": loadSnapshot();       break;
                    default:
                        System.out.println("Please enter a number from 1 to 12.");
                }
            } catch (IllegalArgumentException e) {
                // Validation failed: nothing was saved, so just show why.
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
        in.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Register item");
        System.out.println("2. Find item");
        System.out.println("3. Register request");
        System.out.println("4. Process pending requests (FIFO or PRIORITY)");
        System.out.println("5. Display all request statuses / history");
        System.out.println("6. List low-stock items");
        System.out.println("7. Exit");
        System.out.println("8. Load assignment sample data");
        System.out.println("9. Load project sample data (with priorities)");
        System.out.println("10. Show request summary");
        System.out.println("11. Save snapshot to file");
        System.out.println("12. Load snapshot from file");
    }

    // Prints the prompt and returns the typed line, or null if there is no more input.
    private static String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            return null;
        }
        return in.nextLine();
    }

    private static String askRequired(String prompt) {
        String text = ask(prompt);
        return (text == null) ? "" : text;
    }

    private static void registerItem() {
        String id = askRequired("Item ID (e.g. R001): ");
        String name = askRequired("Item name (1-" + Validator.MAX_NAME_LENGTH + " characters): ");
        int stock = Validator.parseWholeNumber(askRequired("Initial stock (" + Validator.MIN_STOCK + "-" + Validator.MAX_STOCK + "): "), "Initial stock");
        Item item = itemManager.registerItem(id, name, stock);
        System.out.println("Item registered: " + item);
    }

    private static void findItem() {
        String id = askRequired("Item ID to find: ");
        Item item = itemManager.findItem(id);
        if (item == null) {
            System.out.println("Item not found.");
        } else {
            System.out.println("Found: " + item);
        }
    }

    private static void registerRequest() {
        String reqId = askRequired("Request ID (e.g. Q001): ");
        String itemId = askRequired("Item ID: ");
        int qty = Validator.parseWholeNumber(askRequired("Quantity (" + Validator.MIN_QUANTITY + "-" + Validator.MAX_QUANTITY + "): "), "Quantity");
        String p = askRequired("Priority (1 HIGH, 2 NORMAL, 3 LOW; press Enter for 2): ").trim();
        int priority = p.isEmpty() ? Request.DEFAULT_PRIORITY
                                   : Validator.parseWholeNumber(p, "Priority");
        Request r = requestManager.registerRequest(reqId, itemId, qty, priority);
        System.out.println("Request registered: " + r);
    }

    private static void processRequests() {
        String m = askRequired("Processing mode (1 = FIFO, 2 = PRIORITY): ").trim();
        Processor.Mode mode;
        if (m.equals("1")) {
            mode = Processor.Mode.FIFO;
        } else if (m.equals("2")) {
            mode = Processor.Mode.PRIORITY;
        } else {
            throw new IllegalArgumentException("Mode must be 1 (FIFO) or 2 (PRIORITY).");
        }

        // Show the stock as it is before the batch is processed.
        if (!storage.getPendingRequests().isEmpty()) {
            System.out.println();
            System.out.println("Stock before processing:");
            reporter.displayItems();
        }

        List<ProcessResult> results = processor.processPendingRequests(mode);
        if (results.isEmpty()) {
            System.out.println("No pending requests. Stock unchanged.");
            reporter.displayItems();
            return;
        }
        System.out.println();
        System.out.println("Mode: " + mode);
        StringBuilder order = new StringBuilder();
        for (ProcessResult p : results) {
            if (order.length() > 0) {
                order.append(", ");
            }
            order.append(p.getRequest().getId());
        }
        System.out.println("Processing order: " + order);
        System.out.println();
        System.out.printf("%-5s %-8s %-11s %-8s %-4s %-9s %-7s %-10s %s%n",
                "Step", "Arrival", "Request ID", "Item ID", "Qty", "Priority",
                "Before", "Status", "Stock after");
        int step = 1;
        for (ProcessResult p : results) {
            Request r = p.getRequest();
            System.out.printf("%-5d %-8d %-11s %-8s %-4d %-9s %-7d %-10s %d%n",
                    step, r.getArrivalNumber(), r.getId(), r.getItemId(), r.getQuantity(),
                    r.getPriority() + " " + r.getPriorityName(),
                    p.getStockBefore(), r.getStatus(), p.getStockAfter());
            step++;
        }
        System.out.println();
        System.out.println("Stock checks: " + processor.getLastStockChecks());
        if (mode == Processor.Mode.PRIORITY) {
            System.out.println("Merge sort comparisons: " + processor.getLastComparisons());
        }
        System.out.println();
        System.out.println("Stock after processing (final stock):");
        reporter.displayItems();
    }

    private static void lowStock() {
        int threshold = Validator.parseWholeNumber(
                askRequired("Low-stock threshold (0 or more): "), "Threshold");
        reporter.generateLowStockReport(threshold);
    }

    // The Version 1 dataset from the assignment brief (all requests NORMAL priority).
    private static void loadAssignmentData() {
        loadSample(
            new String[][] { {"R001", "Rice packs", "10"}, {"O001", "Oil bottles", "4"} },
            new String[][] { {"Q001", "R001", "3", "2"}, {"Q002", "O001", "5", "2"},
                             {"Q003", "R001", "7", "2"} });
    }

    // The project dataset: the same two items, four requests with priorities.
    private static void loadProjectData() {
        loadSample(
            new String[][] { {"R001", "Rice packs", "10"}, {"O001", "Oil bottles", "4"} },
            new String[][] { {"Q001", "R001", "3", "2"}, {"Q002", "O001", "5", "1"},
                             {"Q003", "R001", "8", "1"}, {"Q004", "R001", "2", "3"} });
    }

    // Each row: item = {id, name, stock}; request = {id, itemId, quantity, priority}.
    private static void loadSample(String[][] items, String[][] requests) {
        // Check every ID first, so a clash changes nothing (no half-loaded data).
        for (String[] it : items) {
            if (itemManager.findItem(it[0]) != null) {
                System.out.println("Sample data could not be loaded: item " + it[0]
                        + " already exists. Nothing was changed.");
                return;
            }
        }
        for (String[] rq : requests) {
            for (Request used : storage.getHistory()) {
                if (used.getId().equals(rq[0])) {
                    System.out.println("Sample data could not be loaded: request " + rq[0]
                            + " already exists. Nothing was changed.");
                    return;
                }
            }
        }
        try {
            for (String[] it : items) {
                itemManager.registerItem(it[0], it[1], Integer.parseInt(it[2]));
            }
            for (String[] rq : requests) {
                requestManager.registerRequest(rq[0], rq[1],
                        Integer.parseInt(rq[2]), Integer.parseInt(rq[3]));
            }
            System.out.println("Sample data loaded: " + items.length + " items, "
                    + requests.length + " pending requests.");
        } catch (IllegalArgumentException e) {
            System.out.println("Sample data could not be loaded: " + e.getMessage());
        }
    }

    private static void saveSnapshot() {
        String path = askRequired("Snapshot file name (Enter for " + DEFAULT_SNAPSHOT_FILE + "): ").trim();
        if (path.isEmpty()) {
            path = DEFAULT_SNAPSHOT_FILE;
        }
        SnapshotManager.save(storage, path);
        System.out.println("Snapshot saved to " + path + ": " + storage.getItems().size()
                + " items, " + storage.getHistory().size() + " requests.");
    }

    private static void loadSnapshot() {
        String path = askRequired("Snapshot file name (Enter for " + DEFAULT_SNAPSHOT_FILE + "): ").trim();
        if (path.isEmpty()) {
            path = DEFAULT_SNAPSHOT_FILE;
        }
        try {
            SnapshotManager.load(path, storage);
            System.out.println("Snapshot loaded from " + path + ": " + storage.getItems().size()
                    + " items, " + storage.getHistory().size() + " requests. Next arrival number: "
                    + storage.getNextArrivalNumber() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println("Current data was not changed.");
        }
    }
}
