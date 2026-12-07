import java.nio.file.Paths;

public class Driver { //Declare instance variable
    public static void main(String[] args) throws Exception {
        String dir = (args.length > 0)
                ? Paths.get(args[0]).toAbsolutePath().normalize().toString()
                : Paths.get(".").toAbsolutePath().normalize().toString();

        try (FileWatcher watcher = new FileWatcher()) {
        watcher.setDirectory(dir); 

        //Create three observers
        Observer o1 = new ConsoleObserver("O1"); 
        Observer o2 = new SummaryObserver();
        Observer o3 = new FilteredObserver("AddsDeletes",
                    ChangeType.ADDED, ChangeType.DELETED);

        //Register the observer
        watcher.addObserver(o1);
        watcher.addObserver(o2);
        watcher.addObserver(o3);

        watcher.start(); //Start watcher
        //Display the events
        System.out.println("Watching directory: " + dir);
        System.out.println("Make changes in the directory to see events:");
        System.out.println("- Add a file");
        System.out.println("- Delete a file");
        System.out.println("- Modify file contents");
        System.out.println("- Change time on file");
        System.out.println("- Rename a file");
        System.out.println("Press ENTER to stop."); 
        System.in.read(); //System reads the enter command
        }
        System.out.println("Watcher has stopped."); //Display when the enter command is used
    }
}