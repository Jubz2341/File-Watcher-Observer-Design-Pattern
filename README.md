# File Monitoring System

A Java application that watches a directory and notifies registered observers when files change. It demonstrates an event-driven architecture with multiple ways to respond to the same event.

## Features

- Watch a user-selected directory for file creation, deletion and changes.
- Register multiple observers.
- Display events in the console, summarize them, or filter notifications by change type.
- Extend notification behavior without rewriting the watcher.

## Architecture

| Component | Role |
| --- | --- |
| [FileWatcher](FileWatcher.java) | Detects file changes and notifies observers. |
| [Observer](Observer.java) | Defines the notification interface. |
| [ConsoleObserver](ConsoleObserver.java), [SummaryObserver](SummaryObserver.java), [FilteredObserver](FilteredObserver.java) | Provide different responses to detected events. |
| [ChangeType](ChangeType.java) | Represents types of file changes. |
| [Driver](Driver.java) | Registers observers and starts the watcher. |

## Build and run

Requires a Java Development Kit (JDK). From the repository directory:

```bash
javac *.java
java Driver
```

The driver watches the current directory by default. To watch another directory, run:

```bash
java Driver /path/to/directory
```

Create, modify or delete a test file to observe notifications. Press Enter to stop watching.

## Design approach

The Observer pattern separates change detection from the objects handling notifications, making the program easier to extend and maintain.


## Demo screenshot

File watcher reporting file creation, size changes and deletion.

![File Watcher Observer Design Pattern demo output](07-File-Watcher-Observer-Design-Pattern%281%29.png)
