# File-Watcher-Observer-Design-Pattern
Project Overview
This project demonstrates the implementation of the Observer Design Pattern in Java to develop a file monitoring system. The application monitors changes within a specified directory and automatically notifies registered observers whenever changes are detected.
Features
- Monitors a user-specified directory.
- Detects newly created files.
- Detects deleted files.
- Detects changes in file size.
- Supports multiple registered observers.
- Automatically notifies observers of detected changes.
- Displays file change notifications in the console.
- Supports extensibility for additional file monitoring events.
Project Structure
Class/Interface	Description
FileWatcher	Acts as the subject and monitors directory changes.
Subject	Defines observer registration and notification operations.
Observer	Defines the update interface for receiving notifications.
Concrete Observers	Receive and display file change notifications.
Driver Class	Demonstrates file monitoring and observer registration.


Design Pattern
Observer Design Pattern
The Observer Design Pattern establishes a one-to-many relationship between objects. When the subject detects a change, all registered observers are automatically notified. This approach promotes loose coupling, flexibility, and maintainability.
Technologies and Concepts
- Java
- Object-Oriented Programming (OOP)
- Observer Design Pattern
- File System Monitoring
- Event-Driven Programming
- Interfaces and Abstraction
- Polymorphism
- Loose Coupling
- Code Reusability
