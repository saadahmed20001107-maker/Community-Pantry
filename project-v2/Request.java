/**
 * Request.java
 * One request for an item. The program gives it an arrival number when it
 * is registered, and the status starts as PENDING.
 * Version 2 adds a priority: 1 HIGH, 2 NORMAL, 3 LOW.
 */
public class Request {

    public enum Status { PENDING, FULFILLED, REJECTED }

    // Assignment (Version 1) requests had no priority, so they get NORMAL.
    public static final int DEFAULT_PRIORITY = 2;

    private final String id;
    private final String itemId;
    private final int quantity;
    private final int arrivalNumber;
    private final int priority;
    private Status status;

    // Version 1 constructor, kept so earlier code and tests still work.
    public Request(String id, String itemId, int quantity, int arrivalNumber) {
        this(id, itemId, quantity, arrivalNumber, DEFAULT_PRIORITY);
    }

    public Request(String id, String itemId, int quantity, int arrivalNumber, int priority) {
        this(id, itemId, quantity, arrivalNumber, priority, Status.PENDING);
    }

    // Used when loading a snapshot, because loaded requests keep their saved status.
    public Request(String id, String itemId, int quantity, int arrivalNumber,
                   int priority, Status status) {
        this.id = id;
        this.itemId = itemId;
        this.quantity = quantity;
        this.arrivalNumber = arrivalNumber;
        this.priority = priority;
        this.status = status;
    }

    public String getId()          { return id; }
    public String getItemId()      { return itemId; }
    public int getQuantity()       { return quantity; }
    public int getArrivalNumber()  { return arrivalNumber; }
    public int getPriority()       { return priority; }
    public Status getStatus()      { return status; }

    public String getPriorityName() {
        switch (priority) {
            case 1:  return "HIGH";
            case 2:  return "NORMAL";
            default: return "LOW";
        }
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "#" + arrivalNumber + " " + id + " | item " + itemId
                + " | qty " + quantity + " | priority " + priority + " " + getPriorityName()
                + " | " + status;
    }
}
