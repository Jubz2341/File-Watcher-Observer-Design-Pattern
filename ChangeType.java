import java.nio.file.Path;
import java.time.Instant;
// Changes the Filewatcher can notify
public enum ChangeType {
    DELETED,
    ADDED,
    SIZE_CHANGED,
    MODIFIED_TIME,
    RENAMED
} 
//Event sent from filewatcher to observers
final class ChangeEvent {
    public final ChangeType type;
    public final Path directory; 
    public final Path oldPath;
//Old/new sizes used
    public final long oldSize;
    public final long newSize;
    public final Instant timestamp; //Event was created

//Full constructor
    public ChangeEvent(ChangeType type, Path directory, Path oldPath, long oldSize, long newSize, Instant timestamp) {
        this.type = type;
        this.directory = directory;
        this.oldPath = oldPath;
        this.oldSize = oldSize;
        this.newSize = newSize;
        this.timestamp = timestamp;
    }

    public static ChangeEvent added(Path p) {
        return new ChangeEvent(ChangeType.ADDED, p, null, -1, -1, Instant.now());
    }
    public static ChangeEvent deleted(Path p) {
        return new ChangeEvent(ChangeType.DELETED, p, null, -1, -1, Instant.now());
    }
    public static ChangeEvent sizeChanged(Path p, long oldSize, long newSize) {
        return new ChangeEvent(ChangeType.SIZE_CHANGED, p, null, oldSize, newSize, Instant.now());
    }
    public static ChangeEvent timeChanged(Path p) {
        return new ChangeEvent(ChangeType.MODIFIED_TIME, p, null, -1, -1, Instant.now());
    }
    public static ChangeEvent renamed(Path oldP, Path newP) {
        return new ChangeEvent(ChangeType.RENAMED, newP, oldP, -1, -1, Instant.now());
    }
    
@Override
    public String toString() {
       switch (type) {
            case ADDED: return "ADDED    : " + directory;
            case DELETED: return "DELETED  : " + directory;
            case SIZE_CHANGED: return "SIZE CHANGE : " + directory + " (" + oldSize + " to " + newSize + ")";
            case MODIFIED_TIME: return "TIME CHANGE: " + directory;
            case RENAMED: return "RENAMED  : " + oldPath + " to " + directory;
            default: return type + ": " + directory;
        }
    }
}

