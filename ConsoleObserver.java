//Observer that prints a message for each event change
public class ConsoleObserver implements Observer {
    private final String name;
    public ConsoleObserver(String name) {
        this.name = name;
    }

    @Override
    public void update(ChangeEvent event) {
         if (event == null || event.type == null || event.directory == null) {
            //Ignore malformed notifications instead of throwing.
            return;
        }
        String msg;
        //Message displayed based on the kind of change
        switch (event.type) {
            case ADDED:
                msg = String.format("%s - File %s is added", name, event.directory.getFileName());
                break;
            case DELETED:
                msg = String.format("%s - File %s is deleted", name, event.directory.getFileName());
                break;
            case SIZE_CHANGED:
                msg = String.format("%s - File %s size changed from %d to %d", name, event.directory.getFileName(), event.oldSize, event.newSize);
                break;
            case MODIFIED_TIME:
                msg = String.format("%s - File %s mtime changed", name, event.directory.getFileName());
                break;
            case RENAMED:
                msg = String.format("%s - File renamed from %s to %s", name, event.oldPath == null ? "?" : event.oldPath.getFileName(), event.directory.getFileName());
                break;
            default:
                msg = String.format("%s - %s: %s", name, event.type, event.directory.getFileName());
        }
        System.out.println(msg);
    }
}
