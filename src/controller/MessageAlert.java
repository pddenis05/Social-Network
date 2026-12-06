package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Utility class for displaying standardized JavaFX alert dialogs.
 */
public class MessageAlert {
    /**
     * Displays a modal alert dialog of the specified type.
     *
     * @param owner  the owner stage of the dialog
     * @param type   the {@link Alert.AlertType} of the dialog
     * @param header the header text displayed in the dialog
     * @param text   the main content message
     */
    public static void showMessage(Stage owner, Alert.AlertType type, String header, String text) {
        Alert message = new Alert(type);
        message.setHeaderText(header);
        message.setContentText(text);
        message.initOwner(owner);
        message.showAndWait();
    }

    /**
     * Displays a modal error alert dialog.
     *
     * @param owner the owner stage of the dialog
     * @param text  the error message to display
     */
    public static void showErrorMessage(Stage owner, String text) {
        Alert message = new Alert(Alert.AlertType.ERROR);
        message.initOwner(owner);
        message.setTitle("Error");
        message.setContentText(text);
        message.showAndWait();
    }

    /**
     * Displays a modal confirmation dialog and returns whether the user confirmed the action.
     *
     * @param owner  the owner stage of the dialog
     * @param header the header text displayed in the dialog
     * @param text   the confirmation question to display
     * @return {@code true} if the user clicked OK, {@code false} otherwise
     */
    public static boolean showConfirmationMessage(Stage owner, String header, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(owner);
        alert.setTitle("Confirmation");
        alert.setHeaderText(header);
        alert.setContentText(text);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}