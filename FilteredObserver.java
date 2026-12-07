import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

public class FilteredObserver implements Observer {
    private final Set<ChangeType> allowed; //event type in the observer that should be displayed
    private final String tag;

    //create filtered observer
    public FilteredObserver(String tag, ChangeType... allowed) {
        this.tag = tag;
        this.allowed = EnumSet.noneOf(ChangeType.class);
        this.allowed.addAll(Arrays.asList(allowed)); //Safe even if 'allowed' is empty;
    }

    @Override
    public synchronized void update(ChangeEvent event) {
        if (event == null || event.type == null) { // Ignore malformed notifications instead of throwing.
            return;
        }
        if (allowed.contains(event.type)) {// If the change is add or delete
            System.out.printf("[Filtered-%s] %s%n", tag, event); //Display
        }
    }
}
