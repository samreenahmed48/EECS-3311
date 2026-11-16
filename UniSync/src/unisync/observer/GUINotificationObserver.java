package unisync.observer;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class GUINotificationObserver implements StudentDataObserver {

    private final JLabel notificationLabel;

    public GUINotificationObserver(JLabel notificationLabel) {
        this.notificationLabel = notificationLabel;
    }

    @Override
    public void onDataChanged(String message) {
        SwingUtilities.invokeLater(() -> {
            notificationLabel.setText("UniSync Notification: " + message);
        });
    }
}