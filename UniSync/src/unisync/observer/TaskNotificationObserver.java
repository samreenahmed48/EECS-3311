package unisync.observer;

public class TaskNotificationObserver implements StudentDataObserver {

    @Override
    public void onDataChanged(String message) {
        System.out.println("[UniSync Notification] " + message);
    }
}