import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * MergeSorter.java  (new in Version 2: ordering component)
 * My own recursive merge sort for requests. It does not use Collections.sort
 * or List.sort. The comparison counter is used for the efficiency evaluation.
 */
public class MergeSorter {

    // Increasing priority (1 HIGH first), then increasing arrival number.
    public static final Comparator<Request> PRIORITY_THEN_ARRIVAL = (a, b) -> {
        if (a.getPriority() != b.getPriority()) {
            return Integer.compare(a.getPriority(), b.getPriority());
        }
        return Integer.compare(a.getArrivalNumber(), b.getArrivalNumber());
    };

    // Increasing arrival number only (used to put a loaded snapshot in order).
    public static final Comparator<Request> ARRIVAL =
            (a, b) -> Integer.compare(a.getArrivalNumber(), b.getArrivalNumber());

    private long comparisons;

    public long getComparisons() {
        return comparisons;
    }

    // Returns a new sorted list. The list that was passed in is not changed.
    public List<Request> sort(List<Request> input, Comparator<Request> order) {
        comparisons = 0;
        return mergeSort(new ArrayList<>(input), order);
    }

    private List<Request> mergeSort(List<Request> list, Comparator<Request> order) {
        // Base case: an empty list or a single request is already sorted.
        if (list.size() <= 1) {
            return list;
        }
        // Division: split in the middle.
        int middle = list.size() / 2;
        List<Request> left = new ArrayList<>(list.subList(0, middle));
        List<Request> right = new ArrayList<>(list.subList(middle, list.size()));

        // Recursion: sort each half, then merge the two sorted halves.
        left = mergeSort(left, order);
        right = mergeSort(right, order);
        return merge(left, right, order);
    }

    private List<Request> merge(List<Request> left, List<Request> right,
                                Comparator<Request> order) {
        List<Request> merged = new ArrayList<>();
        int i = 0;
        int j = 0;
        while (i < left.size() && j < right.size()) {
            comparisons++;
            if (order.compare(left.get(i), right.get(j)) <= 0) {
                merged.add(left.get(i));
                i++;
            } else {
                merged.add(right.get(j));
                j++;
            }
        }
        while (i < left.size()) {
            merged.add(left.get(i));
            i++;
        }
        while (j < right.size()) {
            merged.add(right.get(j));
            j++;
        }
        return merged;
    }
}
