//Observer in the observer pattern
public interface Observer {
    void update(ChangeEvent event); //Call whenever an update occurs
}
interface Subject { //If something changes
    void addObserver(Observer o); //Add an observer 
    void removeObserver(Observer o); //Remove a previously added observer
    void notifyObservers(ChangeEvent event); // Notify observers about change
}

