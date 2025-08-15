package de.uniks.stp25.util;

import javafx.application.Platform;
import org.controlsfx.control.Notifications;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class NotificationHelper {

    @Inject
    public NotificationHelper() {
    }

    public void showError(String message) {
        Platform.runLater(() ->
                Notifications.create()
                        .title("Error")
                        .text(message)
                        .showError()
        );
    }

    public void showInfo(String message) {
        Platform.runLater(() ->
                Notifications.create()
                        .title("Info")
                        .text(message)
                        .showInformation()
        );
    }

    public void showCustomInfo(String title, String message) {
        Platform.runLater(() ->
                Notifications.create()
                        .title(title)
                        .text(message)
                        .showInformation()
        );
    }

}
