import static java.nio.file.StandardWatchEventKinds.*;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class FileWatcher implements Subject, AutoCloseable, Runnable {
    // Thread list so observers can be added/removed while events are firing.
    private final List<Observer> observers = new CopyOnWriteArrayList<>();

    // The directory being watched
    private Path directory;
    private WatchService watchService;
    private Thread watchThread;
    
    private static final class FileMeta {
        long size;
        long mtime;
        FileMeta(long size, long mtime) { this.size = size; this.mtime = mtime; }
    }
    private final Map<Path, FileMeta> baseline = new ConcurrentHashMap<>();
    private static final class RecentDelete {
        final Path path; final long size; final long whenMs;
        RecentDelete(Path path, long size, long whenMs) {
            this.path = path; this.size = size; this.whenMs = whenMs;
        }
    }
    private final Deque<RecentDelete> recentDeletes = new ArrayDeque<>();
    private long renameWindowMillis = 2000;
    @Override
    public void addObserver(Observer o) { observers.add(Objects.requireNonNull(o)); }

    @Override
    public void removeObserver(Observer o) { observers.remove(o); }

    @Override
    public void notifyObservers(ChangeEvent event) {
        for (Observer o : observers) {
            try {
                o.update(event);
            } catch (Throwable t) {
                System.err.println("[Observer error] " + t.getMessage());
            }
        }
    }

    public FileWatcher() {}
    public FileWatcher(Path dir) throws IOException { setDirectory(dir); }
    public FileWatcher(String dir) throws IOException { setDirectory(dir); }
    public void setDirectory(String dir) throws IOException {
        setDirectory(Paths.get(dir));
    }
    public void setDirectory(Path dir) throws IOException {
        Objects.requireNonNull(dir, "directory cannot be null");
        if (!Files.isDirectory(dir)) {
            throw new IllegalArgumentException("Not a directory: " + dir);
        }
        this.directory = dir.toAbsolutePath().normalize();
        rebuildBaseline();
    }

    public void start() throws IOException {
        if (directory == null) throw new IllegalStateException("Call setDirectory() first.");
        if (watchThread != null && watchThread.isAlive()) return; // already running

        watchService = FileSystems.getDefault().newWatchService();
        directory.register(watchService, ENTRY_CREATE, ENTRY_DELETE, ENTRY_MODIFY);

        watchThread = new Thread(this, "FileWatcherThread");
        watchThread.setDaemon(true);
        watchThread.start();
    }

    public void stop() {
        if (watchThread != null) {
            watchThread.interrupt();
            try { watchThread.join(500); } catch (InterruptedException ignored) {}
            watchThread = null;
        }
        if (watchService != null) {
            try { watchService.close(); } catch (IOException ignored) {}
            watchService = null;
        }
    }

    @Override
    public void close() { stop(); }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                WatchKey key = watchService.take(); // blocks
                for (WatchEvent<?> evt : key.pollEvents()) {
                    if (evt.kind() == OVERFLOW) continue;

                    @SuppressWarnings("unchecked")
                    WatchEvent<Path> pe = (WatchEvent<Path>) evt;
                    Path absPath = directory.resolve(pe.context());
                    handleEvent(evt.kind(), absPath);
                }
                if (!key.reset()) break;
                trimRecentDeletes();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ClosedWatchServiceException ignored) {
            // stopping
        } catch (Throwable t) {
            System.err.println("[Watcher error] " + t);
        }
    }

    private void rebuildBaseline() throws IOException {
        baseline.clear();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(directory)) {
            for (Path p : ds) {
                if (Files.isRegularFile(p)) {
                    BasicFileAttributes a = Files.readAttributes(p, BasicFileAttributes.class);
                    baseline.put(p.getFileName(),
                            new FileMeta(a.size(), a.lastModifiedTime().toMillis()));
                }
            }
        }
    }
    private void trimRecentDeletes() {
        long now = System.currentTimeMillis();
        while (!recentDeletes.isEmpty() &&
                (now - recentDeletes.peekFirst().whenMs) > renameWindowMillis) {
            recentDeletes.removeFirst();
        }
    }

    private void handleEvent(WatchEvent.Kind<?> kind, Path absPath) {
        try {
            if (kind == ENTRY_CREATE) {
                if (Files.isDirectory(absPath)) return;
                long size = safeSize(absPath);
                long mtime = safeMtime(absPath);

                Path oldPath = matchRecentDelete(size, absPath.getParent());
                if (oldPath != null) {
                    baseline.remove(oldPath.getFileName());
                    baseline.put(absPath.getFileName(), new FileMeta(size, mtime));
                    notifyObservers(ChangeEvent.renamed(oldPath, absPath));
                } else {
                    baseline.put(absPath.getFileName(), new FileMeta(size, mtime));
                    notifyObservers(ChangeEvent.added(absPath));
                }
            } else if (kind == ENTRY_DELETE) {
                Path key = absPath.getFileName();
                FileMeta old = baseline.remove(key);
                long size = (old == null ? -1 : old.size);
                recentDeletes.addLast(new RecentDelete(absPath, size, System.currentTimeMillis()));
                notifyObservers(ChangeEvent.deleted(absPath));
            } else if (kind == ENTRY_MODIFY) {
                if (!Files.exists(absPath) || Files.isDirectory(absPath)) return;

                long newSize = safeSize(absPath);
                long newMtime = safeMtime(absPath);

                FileMeta old = baseline.get(absPath.getFileName());
                if (old == null) {
                    baseline.put(absPath.getFileName(), new FileMeta(newSize, newMtime));
                    notifyObservers(ChangeEvent.added(absPath));
                    return;
                }
                boolean sizeChanged = (newSize != old.size);
                boolean timeChanged = (newMtime != old.mtime);
                if (sizeChanged) {
                    notifyObservers(ChangeEvent.sizeChanged(absPath, old.size, newSize));
                } else if (timeChanged) {
                    notifyObservers(ChangeEvent.timeChanged(absPath));
                }
                old.size = newSize;
                old.mtime = newMtime;
            }
        } catch (IOException ioe) {
            System.err.println("[Handle event IO error] " + ioe.getMessage());
        }
    }
    private long safeSize(Path p) throws IOException { return Files.size(p); }
    private long safeMtime(Path p) throws IOException { return Files.getLastModifiedTime(p).toMillis(); }
    private Path matchRecentDelete(long size, Path parentDir) {
        if (size < 0) return null;
        long now = System.currentTimeMillis();
        Iterator<RecentDelete> it = recentDeletes.descendingIterator();
        while (it.hasNext()) {
            RecentDelete rd = it.next();
            if ((now - rd.whenMs) > renameWindowMillis) break;
            if (rd.size == size && Objects.equals(rd.path.getParent(), parentDir)) {
                it.remove();
                return rd.path;
            }
        }
        return null;
    }
}
