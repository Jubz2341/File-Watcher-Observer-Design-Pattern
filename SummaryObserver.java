import java.util.EnumMap;

public class SummaryObserver implements Observer {
    //Run counts per change type
    private final EnumMap<ChangeType, Integer> counts = new EnumMap<>(ChangeType.class);
    // Initialize counters to zero
    public SummaryObserver() {
        for (ChangeType c : ChangeType.values()) {
            counts.put(c, 0);
    }
    }
    @Override
    //Increment the counter for the event's type
    public synchronized void update(ChangeEvent event) {
        if (event == null || event.type == null) { // Ignore malformed notifications instead of throwing.
            return;
        }

        // Get current count
        int current = counts.get(event.type);

        // Increment and store back.
        counts.put(event.type, current + 1);

        // Print summary
        System.out.println("Summary: " + counts);
    }
}
